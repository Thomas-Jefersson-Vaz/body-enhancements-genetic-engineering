package com.mikrolabs.geneticengineering;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.mikrolabs.geneticengineering.core.Ability;
import com.mikrolabs.geneticengineering.core.Balance;
import com.mikrolabs.geneticengineering.core.Promoter;
import com.mikrolabs.geneticengineering.data.Genome;
import com.mikrolabs.geneticengineering.data.Protein;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Expresses genomes. Everything here runs on the server, once per second except for the magnet. */
public final class GenomeEvents {
    /** Per-player runtime cache; rebuilt within a second, so it is never saved. */
    private static final class State {
        final Map<Identifier, Holder<Attribute>> applied = new HashMap<>();
        final Map<Ability, Integer> abilities = new HashMap<>();
        long lastCombat = Long.MIN_VALUE / 2;
        long nextTeleport;
        int stage;
        boolean sneaking;
        Vec3 ground;
        ServerLevel groundLevel;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    private static final int EFFECT_TICKS = 260;

    private GenomeEvents() {}

    private static State state(Player player) { return STATES.computeIfAbsent(player.getUUID(), k -> new State()); }

    /** Level of an ability at work right now, 0 without it. Server only. */
    static int level(Player player, Ability ability) { return state(player).abilities.getOrDefault(ability, 0); }

    static boolean rejecting(Player player) { return state(player).stage > 0; }

    /** Last solid place where the player stood in this dimension, or null. */
    static Vec3 ground(ServerPlayer player) { return state(player).groundLevel == player.level() ? state(player).ground : null; }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) return;
        State state = state(player);
        if (player.tickCount % 5 == 0 && state.abilities.containsKey(Ability.MAGNET) && !player.isShiftKeyDown()) magnet(player, state);

        Genome genome = player.getData(ModRegistry.GENOME);
        boolean turned = state.sneaking != player.isShiftKeyDown();
        state.sneaking = player.isShiftKeyDown();
        if (player.tickCount % 20 == 0) {
            if (player.onGround() && !player.isPassenger() && !player.level().noCollision(player, player.getBoundingBox().move(0, -0.1, 0))) {
                state.ground = player.position();
                state.groundLevel = player.level();
            }
            Genome aged = genome.age();
            if (aged != genome) player.setData(ModRegistry.GENOME, aged);
            int stage = Balance.rejectionStage(express(player, aged, state), aged.capacity());
            rejection(player, player.level(), state, stage); // first, so Panacein knows whether the genome is still overloaded
            passives(player, player.level(), state);
        } else if (turned && state.abilities.size() + state.applied.size() > 0 || player.tickCount % 5 == 0 && genome.entries().stream().anyMatch(e -> e.data().promoter() != Promoter.CONSTITUTIVE)) {
            // Conditional genes react within a quarter of a second, or a fall would be over before they express.
            express(player, genome, state);
        }
    }

    /** Applies attributes, effects and abilities; returns the genome load. */
    private static int express(ServerPlayer player, Genome genome, State state) {
        var access = player.level().registryAccess();
        Map<Identifier, Holder<Attribute>> wanted = new HashMap<>();
        state.abilities.clear();

        for (Genome.Entry entry : genome.entries()) {
            var data = entry.data();
            var protein = data.resolve(access);
            if (protein == null) continue;
            if (!expressed(player, data.promoter(), state)) continue;

            int i = 0;
            for (Protein.Modifier m : protein.attributes()) {
                Identifier id = GeneticEngineering.id("genome/" + data.key() + "/" + i++);
                AttributeInstance attribute = player.getAttribute(m.attribute());
                if (attribute == null) continue;
                AttributeModifier now = attribute.getModifier(id);
                double amount = m.at(data.potency());
                if (m.attribute().is(Attributes.SCALE) && amount > 0 && !roomToGrow(player, now == null ? 1 + amount : 1)) continue;
                wanted.put(id, m.attribute());
                if (now == null || now.amount() != amount) {
                    attribute.removeModifier(id);
                    attribute.addTransientModifier(new AttributeModifier(id, amount, m.operation()));
                }
            }
            for (Protein.Effect e : protein.effects())
                give(player, e.effect(), EFFECT_TICKS, e.amplifier() + (e.amplifier() > 0 ? data.potency() - 1 : 0));
            for (Ability a : protein.abilities()) state.abilities.merge(a, data.potency(), Math::max);
        }

        for (var old : state.applied.entrySet()) {
            if (wanted.containsKey(old.getKey())) continue;
            AttributeInstance attribute = player.getAttribute(old.getValue());
            if (attribute != null) attribute.removeModifier(old.getKey());
        }
        state.applied.clear();
        state.applied.putAll(wanted);
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
        return genome.load(access);
    }

    /** Titanin: sneaking shrinks the player back, and a low ceiling never crushes them. */
    private static boolean roomToGrow(ServerPlayer player, double factor) {
        return !player.isShiftKeyDown() && player.level().noCollision(player, player.getDimensions(Pose.STANDING).scale((float) factor).makeBoundingBox(player.position()).deflate(1.0E-7));
    }

    private static boolean expressed(ServerPlayer player, Promoter promoter, State state) {
        return switch (promoter) {
            case CONSTITUTIVE -> true;
            case LOW_HEALTH -> player.getHealth() < player.getMaxHealth() * 0.35F;
            case FALLING -> !player.onGround() && player.getDeltaMovement().y < -0.5;
            case BURNING -> player.isOnFire() || player.isInLava();
            case COMBAT -> player.level().getGameTime() - state.lastCombat < 200;
            case SNEAKING -> player.isShiftKeyDown();
            case NIGHT -> !player.level().isBrightOutside();
            case UNDERWATER -> player.isUnderWater();
        };
    }

    private static void passives(ServerPlayer player, ServerLevel level, State state) {
        Map<Ability, Integer> has = state.abilities;
        if (has.containsKey(Ability.REGENERATION)) player.heal(0.5F * has.get(Ability.REGENERATION));
        if (has.containsKey(Ability.FIRE_HEALING) && (player.isOnFire() || player.isInLava())) player.heal(has.get(Ability.FIRE_HEALING));
        if (has.containsKey(Ability.WATER_HEALING) && player.isInWater()) player.heal(has.get(Ability.WATER_HEALING));
        int sight = has.getOrDefault(Ability.CLEAR_SIGHT, 0);
        if (sight >= 2) {
            player.removeEffect(MobEffects.BLINDNESS);
            player.removeEffect(MobEffects.DARKNESS);
        }
        if (sight >= 3) {
            for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(12)))
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false, false));
        }
        if (has.containsKey(Ability.PHOTOSYNTHESIS) && player.tickCount % 100 == 0 && level.isBrightOutside() && level.canSeeSky(player.blockPosition()))
            player.getFoodData().eat(has.get(Ability.PHOTOSYNTHESIS), 0.5F);
        if (has.containsKey(Ability.SONAR)) {
            for (Monster mob : level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(12 + 6 * has.get(Ability.SONAR))))
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false, false));
        }
        if (has.containsKey(Ability.CLEANSING)) {
            player.removeEffect(MobEffects.WITHER);
            player.removeEffect(MobEffects.POISON);
            player.removeEffect(MobEffects.DARKNESS);
        }
        ProteinEvents.second(player, level);
        if (has.getOrDefault(Ability.HYDROPHOBIC, 0) == 1 && player.isInWater()) player.hurtServer(level, player.damageSources().drown(), 1.0F);
    }

    private static void rejection(ServerPlayer player, ServerLevel level, State state, int stage) {
        if (stage > state.stage) {
            player.sendSystemMessage(Component.translatable("message.geneticengineering.rejection." + stage), true);
            level.playSound(null, player.blockPosition(), ModRegistry.SOUND_REJECT.get(), SoundSource.PLAYERS, 0.7F, 1.0F);
        }
        state.stage = stage;
        if (stage == 0 || !Config.REJECTION.get() || player.isCreative()) return;
        give(player, MobEffects.HUNGER, 60, stage - 1);
        if (stage >= 2) {
            give(player, MobEffects.WEAKNESS, 60, 0);
            if (player.tickCount % 400 == 0) give(player, MobEffects.NAUSEA, 120, 0);
        }
        if (stage >= 3 && player.tickCount % 40 == 0) player.hurtServer(level, player.damageSources().magic(), 1.0F);
    }

    private static void give(ServerPlayer player, Holder<MobEffect> effect, int ticks, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, ticks, amplifier, true, false, true));
    }

    private static void magnet(ServerPlayer player, State state) {
        double radius = 4 + 2 * state.abilities.get(Ability.MAGNET);
        for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(radius))) {
            // Shared convention: machines set this tag to keep magnets away from their items.
            if (item.hasPickUpDelay() || item.getPersistentData().getBooleanOr("PreventRemoteMovement", false)) continue;
            item.setPos(player.getX(), player.getY(), player.getZ());
        }
    }

    /** Enderin: blink towards the crosshair, stopping before walls. */
    static void activate(ServerPlayer player) {
        State state = state(player);
        Integer potency = state.abilities.get(Ability.TELEPORT);
        ServerLevel level = player.level();
        if (potency == null || level.getGameTime() < state.nextTeleport || player.isPassenger()) return;

        double range = Config.TELEPORT_RANGE.get() * Balance.strength(potency);
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
        double reach = level.clip(new ClipContext(eye, eye.add(look.scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player))
                .getLocation().distanceTo(eye);
        for (double d = reach; d >= 1.5; d -= 0.5) {
            Vec3 move = look.scale(d);
            if (!level.noCollision(player, player.getBoundingBox().move(move))) continue;
            Vec3 to = player.position().add(move);
            level.playSound(null, player.blockPosition(), ModRegistry.SOUND_BLINK.get(), SoundSource.PLAYERS, 0.7F, 1.0F);
            player.teleportTo(to.x, to.y, to.z);
            player.resetFallDistance();
            player.causeFoodExhaustion(2.0F);
            level.playSound(null, player.blockPosition(), ModRegistry.SOUND_BLINK.get(), SoundSource.PLAYERS, 0.7F, 1.2F);
            state.nextTeleport = level.getGameTime() + 60 / potency;
            return;
        }
    }

    @SubscribeEvent
    public static void fall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && state(player).abilities.containsKey(Ability.NO_FALL)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void combat(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getSource().getEntity() != null) state(p).lastCombat = p.level().getGameTime();
        if (event.getSource().getEntity() instanceof ServerPlayer p && event.getEntity() != p) {
            state(p).lastCombat = p.level().getGameTime();
            if (event.getSource().getDirectEntity() == p && state(p).abilities.getOrDefault(Ability.IGNITION, 0) >= 3) event.getEntity().igniteForSeconds(4);
        }
    }

    /** Fires on death and when returning from the End. Chaperones always survive; temporary proteins do not survive death. */
    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        Genome old = event.getOriginal().getData(ModRegistry.GENOME);
        Genome next = !event.isWasDeath() ? old : Config.KEEP_GRAFTS.get() ? old.graftsOnly() : old.purged();
        event.getEntity().setData(ModRegistry.GENOME, next);
        STATES.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { STATES.remove(event.getEntity().getUUID()); }

}

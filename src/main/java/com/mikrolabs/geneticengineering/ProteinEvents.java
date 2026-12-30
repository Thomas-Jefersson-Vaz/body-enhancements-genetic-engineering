package com.mikrolabs.geneticengineering;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mikrolabs.geneticengineering.core.Ability;
import com.mikrolabs.geneticengineering.core.Balance;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent.LivingVisibilityEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/** Proteins of tiers 4 to 6 that attributes cannot express. Server only. */
public final class ProteinEvents {
    /** Minutes of recharge, by level. */
    private static final int[] DEATH_SAVE = {0, 15, 10, 5}, VOID_RETURN = {0, 10, 5, 2};
    private static final List<Holder<MobEffect>> BLOCKED = List.of(MobEffects.POISON, MobEffects.WITHER, MobEffects.DARKNESS,
            MobEffects.WEAKNESS, MobEffects.SLOWNESS, MobEffects.MINING_FATIGUE);
    private static final Set<Holder<MobEffect>> REJECTION = Set.of(MobEffects.HUNGER, MobEffects.WEAKNESS, MobEffects.NAUSEA);

    private ProteinEvents() {}

    /** Once per second. */
    static void second(ServerPlayer player, ServerLevel level) {
        int immunity = GenomeEvents.level(player, Ability.IMMUNITY);
        if (immunity > 0) {
            player.heal((float) (2 * Balance.strength(immunity)));
            for (var effect : List.copyOf(player.getActiveEffects())) if (blocks(player, immunity, effect.getEffect())) player.removeEffect(effect.getEffect());
        }
        int growth = GenomeEvents.level(player, Ability.CROP_GROWTH);
        if (growth > 0) grow(player, level, 2 + 2 * growth);
        int back = GenomeEvents.level(player, Ability.VOID_RETURN);
        if (back > 0 && player.getY() < level.getMinY() - 5 && !player.getAbilities().flying && ready(player, Ability.VOID_RETURN, VOID_RETURN[back])) leaveVoid(player, VOID_RETURN[back]);
    }

    /** Tries a few random places, so the cost never depends on the size of the farm. Crops there grow about four times as fast. */
    private static void grow(ServerPlayer player, ServerLevel level, int radius) {
        var random = player.getRandom();
        int side = 2 * radius + 1;
        for (int i = side * side / 8; i > 0; i--) {
            BlockPos pos = player.blockPosition().offset(random.nextInt(side) - radius, random.nextInt(3) - 1, random.nextInt(side) - radius);
            BlockState state = level.getBlockState(pos);
            if (state.isRandomlyTicking() && (state.is(BlockTags.CROPS) || state.getBlock() instanceof CropBlock)) state.randomTick(level, pos, random);
        }
    }

    private static void leaveVoid(ServerPlayer player, int minutes) {
        Vec3 to = GenomeEvents.ground(player);
        player.stopFallFlying();
        // The ground may be gone by now: then the bed or the world spawn.
        if (to != null && !player.level().noCollision(player, player.getDimensions(player.getPose()).makeBoundingBox(to.add(0, -0.1, 0)))) player.teleportTo(to.x, to.y, to.z);
        else player.teleport(player.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING));
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        player.level().playSound(null, player.blockPosition(), ModRegistry.SOUND_BLINK.get(), SoundSource.PLAYERS, 0.7F, 0.8F);
        player.sendSystemMessage(Component.translatable("message.geneticengineering.void_return", minutes), true);
    }

    /** Starts the recharge and says yes, or says no while it still recharges. */
    private static boolean ready(ServerPlayer player, Ability ability, int minutes) {
        Map<Ability, Long> cooldowns = new HashMap<>(player.getData(ModRegistry.COOLDOWNS));
        long now = player.level().getGameTime();
        if (now < cooldowns.getOrDefault(ability, 0L)) return false;
        cooldowns.put(ability, now + minutes * 1200L);
        player.setData(ModRegistry.COOLDOWNS, cooldowns);
        return true;
    }

    /** After the totem, so a totem in hand is used first, but before the grave mods, or they would take the items of a player who lives. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void death(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        int level = GenomeEvents.level(player, Ability.DEATH_SAVE);
        if (level == 0 || GenomeEvents.rejecting(player) || !ready(player, Ability.DEATH_SAVE, DEATH_SAVE[level])) return;
        event.setCanceled(true);
        player.setHealth(player.getMaxHealth() * 0.3F);
        player.clearFire();
        player.level().playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.7F, 1.2F);
        player.sendSystemMessage(Component.translatable("message.geneticengineering.death_save", DEATH_SAVE[level]), true);
    }

    @SubscribeEvent
    public static void damaged(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();
        LivingEntity target = event.getEntity();
        // Reflected damage never heals or reflects again, or two players would hit each other forever.
        if (source.is(DamageTypes.THORNS) || !(source.getDirectEntity() instanceof LivingEntity attacker) || attacker == target) return;
        if (attacker instanceof ServerPlayer player) {
            int steal = GenomeEvents.level(player, Ability.LIFESTEAL);
            if (steal > 0) player.heal((float) (event.getInflictedDamage() * 0.05 * Balance.strength(steal)));
        }
        if (target instanceof ServerPlayer player && player.isAlive()) {
            int reflect = GenomeEvents.level(player, Ability.REFLECTION);
            if (reflect > 0) attacker.hurtServer(player.level(), player.damageSources().thorns(player), (float) (event.getOriginalDamage() * 0.25 * Balance.strength(reflect)));
        }
    }

    @SubscribeEvent
    public static void visibility(LivingVisibilityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        int level = GenomeEvents.level(player, Ability.CAMOUFLAGE);
        if (level > 0) event.modifyVisibility(0.65 - 0.15 * level);
    }

    @SubscribeEvent
    public static void mobExperience(LivingExperienceDropEvent event) { event.setDroppedExperience(more(event.getAttackingPlayer(), event.getDroppedExperience())); }

    @SubscribeEvent
    public static void oreExperience(BlockDropsEvent event) { event.setDroppedExperience(more(event.getBreaker(), event.getDroppedExperience())); }

    /** Only where experience is made: raising what a player absorbs would let experience tanks duplicate it. */
    private static int more(Object by, int experience) {
        return by instanceof ServerPlayer p ? (int) Math.round(experience * (1 + 0.25 * GenomeEvents.level(p, Ability.EXPERIENCE))) : experience;
    }

    @SubscribeEvent
    public static void effect(MobEffectEvent.Applicable event) {
        if (event.getEntity() instanceof ServerPlayer player && blocks(player, GenomeEvents.level(player, Ability.IMMUNITY), event.getEffectInstance().getEffect()))
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    /** I blocks three effects, II six and III every harmful one, but never the price of an overloaded genome. */
    private static boolean blocks(Player player, int level, Holder<MobEffect> effect) {
        if (level == 0 || GenomeEvents.rejecting(player) && REJECTION.contains(effect)) return false;
        return level >= 3 ? effect.value().getCategory() == MobEffectCategory.HARMFUL : BLOCKED.subList(0, 3 * level).contains(effect);
    }
}

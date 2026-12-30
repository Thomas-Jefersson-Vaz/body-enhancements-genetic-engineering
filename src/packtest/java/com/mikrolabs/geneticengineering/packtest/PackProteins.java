package com.mikrolabs.geneticengineering.packtest;

import static com.mikrolabs.geneticengineering.packtest.PackChecks.express;
import static com.mikrolabs.geneticengineering.packtest.PackChecks.set;
import static com.mikrolabs.geneticengineering.packtest.PackTest.ORIGIN;
import static com.mikrolabs.geneticengineering.packtest.PackTest.check;
import static com.mikrolabs.geneticengineering.packtest.PackTest.client;
import static com.mikrolabs.geneticengineering.packtest.PackTest.server;

import java.util.Set;

import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.ProteinEvents;
import com.mikrolabs.geneticengineering.data.Genome;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.gamerules.GameRules;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/** The proteins of tiers 4 to 6 on a real survival player, among all the mods of the pack. */
final class PackProteins {
    private static final BlockPos AT = ORIGIN.offset(-40, 0, 0);
    private static final int FIELD = 8;

    private PackProteins() {}

    private static void go(ServerPlayer p, int up) {
        p.resetFallDistance();
        p.teleportTo(p.level(), AT.getX() + .5, AT.getY() + up, AT.getZ() + .5, Set.of(), 0, 10, true);
    }

    private static Mob spawn(ServerPlayer p, EntityType<? extends Mob> type) {
        Mob mob = type.create(p.level(), EntitySpawnReason.COMMAND);
        mob.setNoAi(true);
        mob.snapTo(p.getX() + 2, p.getY(), p.getZ());
        p.level().addFreshEntity(mob);
        return mob;
    }

    static void schedule() {
        server("fighter", 1, p -> {
            p.setGameMode(GameType.SURVIVAL);
            go(p, 0);
            express(p, "titanin 1", "camouflin 1", "fortunin 3", "hemolysin 3", "chitinase 3");
        });
        server("fight", 45, p -> {
            check("Titanin I is 25% bigger, with +10 hearts", Math.abs(p.getScale() - 1.25) < 1e-4 && p.getMaxHealth() >= 40, p.getScale() + ", " + p.getMaxHealth() + " health");
            check("Camouflin I halves the distance at which monsters notice", Math.abs(p.getVisibilityPercent(null) - .5) < 1e-6, p.getVisibilityPercent(null));
            var xp = NeoForge.EVENT_BUS.post(new LivingExperienceDropEvent(p, p, 100));
            check("Fortunin III gives +3 luck and 75% more experience", p.getAttributeValue(Attributes.LUCK) >= 3 && xp.getDroppedExperience() == 175, p.getAttributeValue(Attributes.LUCK) + " luck, " + xp.getDroppedExperience());
            Mob zombie = spawn(p, EntityType.ZOMBIE);
            p.setHealth(10);
            zombie.hurtServer(p.level(), p.damageSources().playerAttack(p), 10);
            check("Hemolysin III heals with the hit", p.getHealth() > 10.3 && p.getHealth() < 11.1, p.getHealth());
            float before = zombie.getHealth();
            zombie.invulnerableTime = 0;
            p.hurtServer(p.level(), p.damageSources().mobAttack(zombie), 6);
            check("Chitinase III returns half of the damage", before - zombie.getHealth() > 2 && before - zombie.getHealth() <= 3.01, before - zombie.getHealth());
            zombie.discard();
            set(p.level(), AT.above(2), Blocks.STONE);
            p.setShiftKeyDown(true);
        });
        server("sneak", 5, p -> {
            check("Sneaking shrinks Titanin back", p.getScale() == 1, p.getScale());
            p.setShiftKeyDown(false);
        });
        server("under a ceiling", 25, p -> {
            check("Titanin does not grow into a ceiling", p.getScale() == 1, p.getScale());
            set(p.level(), AT.above(2), Blocks.AIR);
        });
        server("free again", 25, p -> {
            check("Titanin grows again in the open", Math.abs(p.getScale() - 1.25) < 1e-4, p.getScale());
            express(p, "telomerin 1", "panacein 3");
        });
        server("die", 25, p -> {
            p.addEffect(new MobEffectInstance(MobEffects.POISON, 600));
            p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 600));
            check("Panacein III blocks harmful effects and heals", !p.hasEffect(MobEffects.POISON) && !p.hasEffect(MobEffects.HUNGER) && p.getHealth() > 5, p.getHealth() + ", " + p.getActiveEffects());
            p.getInventory().add(new ItemStack(Items.DIAMOND));
            p.hurtServer(p.level(), p.damageSources().generic(), 100_000);
            check("Telomerin saves from death, and no grave takes the items", p.isAlive() && p.getHealth() > 0 && p.getInventory().countItem(Items.DIAMOND) == 1, p.getHealth() + ", " + p.getInventory().countItem(Items.DIAMOND) + " diamond");
            var again = new LivingDeathEvent(p, p.damageSources().generic());
            ProteinEvents.death(again); // not on the bus: a second death without dying would confuse the grave mods
            check("Telomerin does not save twice in a row", !again.isCanceled(), p.getData(ModRegistry.COOLDOWNS));
            express(p, "voidin 1");
        });
        server("fall into the void", 25, p -> go(p, -30));
        server("back from the void", 30, p -> {
            check("Voidin brings the player back to the ground", p.isAlive() && Math.abs(p.getY() - AT.getY()) < 1 && p.distanceToSqr(AT.getCenter()) < 9, p.position());
            express(p, "auxin 3");
            p.level().getGameRules().set(GameRules.RANDOM_TICK_SPEED, 0, p.level().getServer()); // so that only Auxin can grow anything
            for (BlockPos b : BlockPos.betweenClosed(AT.offset(-FIELD, 0, -FIELD), AT.offset(FIELD, 0, FIELD))) {
                set(p.level(), b.below(), Blocks.FARMLAND);
                set(p.level(), b, Blocks.WHEAT);
            }
        });
        server("harvest", 400, p -> {
            int grown = 0;
            for (BlockPos b : BlockPos.betweenClosed(AT.offset(-FIELD, 0, -FIELD), AT.offset(FIELD, 0, FIELD))) {
                var state = p.level().getBlockState(b);
                if (state.getBlock() instanceof CropBlock crop) grown += crop.getAge(state);
                set(p.level(), b, Blocks.AIR);
                set(p.level(), b.below(), Blocks.GRASS_BLOCK);
            }
            check("Auxin III makes crops grow", grown >= 5, grown + " growth steps in 20 s");
            express(p, "glidin 2");
        });
        server("jump off", 25, p -> go(p, 90));
        client("glide", 12, () -> {
            var player = Minecraft.getInstance().player;
            if (player.tryToStartFallFlying()) player.connection.send(new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
        });
        server("gliding", 60, p -> {
            double speed = Minecraft.getInstance().player.getDeltaMovement().horizontalDistance();
            check("Glidin II glides without an Elytra", p.isFallFlying() && p.getY() > AT.getY() + 20 && speed > .4, p.position() + ", " + speed * 20 + " blocks/s");
            p.stopFallFlying();
            p.setData(ModRegistry.GENOME, Genome.EMPTY);
            p.setGameMode(GameType.CREATIVE);
            p.resetFallDistance();
            p.teleportTo(p.level(), ORIGIN.getX() + 2.5, ORIGIN.getY(), ORIGIN.getZ() + .5, Set.of(), 0, 10, true);
        });
    }
}

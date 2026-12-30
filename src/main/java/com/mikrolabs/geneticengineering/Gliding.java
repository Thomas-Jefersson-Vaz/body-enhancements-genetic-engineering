package com.mikrolabs.geneticengineering;

import com.mikrolabs.geneticengineering.core.Ability;
import com.mikrolabs.geneticengineering.data.Genome;

import net.minecraft.world.entity.player.Player;

/** Glidin. The client starts the glide by itself and the server confirms it, so both sides need an answer. */
public final class Gliding {
    private Gliding() {}

    public static int level(Player player) {
        if (!player.level().isClientSide()) return GenomeEvents.level(player, Ability.GLIDE);
        // The client does not know which promoters are active; the server stops a glide that should not have started.
        return player.getData(ModRegistry.GENOME).entries().stream().filter(e -> Genome.has(e, Ability.GLIDE, player.registryAccess()))
                .mapToInt(e -> e.data().potency()).max().orElse(0);
    }
}

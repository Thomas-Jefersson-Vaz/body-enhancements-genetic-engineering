package com.mikrolabs.geneticengineering.compat.guideme;

import com.mikrolabs.geneticengineering.GeneticEngineering;

import guideme.GuidesCommon;
import net.minecraft.world.entity.player.Player;

/** The only class that touches GuideME: load it only when the mod is present. */
public final class GuideBook {
    private GuideBook() {}

    public static void open(Player player) { GuidesCommon.openGuide(player, GeneticEngineering.id("guide")); }
}

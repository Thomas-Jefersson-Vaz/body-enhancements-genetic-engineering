package com.mikrolabs.geneticengineering.item;

import java.util.function.Consumer;

import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.data.Genome;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Stabilizer clears temporary proteins; the genome purge clears grafts as well. Chaperones are never lost. */
public class SerumItem extends Item {
    private final boolean everything;

    public SerumItem(boolean everything, Properties properties) {
        super(properties);
        this.everything = everything;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        Genome genome = player.getData(ModRegistry.GENOME);
        Genome next = everything ? genome.purged() : genome.graftsOnly();
        if (next.equals(genome)) return InteractionResult.FAIL;
        if (player instanceof ServerPlayer) {
            player.setData(ModRegistry.GENOME, next);
            player.getItemInHand(hand).consume(1, player);
            level.playSound(null, player.blockPosition(), ModRegistry.SOUND_INJECT.get(), SoundSource.PLAYERS, 0.8F, 1.3F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        out.accept(Component.translatable(getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
    }
}

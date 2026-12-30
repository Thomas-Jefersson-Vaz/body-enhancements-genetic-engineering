package com.mikrolabs.geneticengineering.item;

import java.util.function.Consumer;

import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.core.Balance;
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

/** Permanent progression: each tier adds one protein slot and 50 genome capacity. Must be taken in order. */
public class ChaperoneItem extends Item {
    private final int tier;

    public ChaperoneItem(int tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        Genome genome = player.getData(ModRegistry.GENOME);
        boolean ok = genome.chaperones() == tier - 1;
        if (player instanceof ServerPlayer sp) {
            if (ok) {
                Genome next = genome.withChaperones(tier);
                sp.setData(ModRegistry.GENOME, next);
                sp.getItemInHand(hand).consume(1, sp);
                level.playSound(null, sp.blockPosition(), ModRegistry.SOUND_INJECT.get(), SoundSource.PLAYERS, 0.8F, 0.7F);
                sp.sendSystemMessage(Component.translatable("message.geneticengineering.chaperone", next.slots(), next.capacity()), true);
            } else {
                sp.sendSystemMessage(Component.translatable(genome.chaperones() >= tier ? "message.geneticengineering.chaperone_done"
                        : "message.geneticengineering.chaperone_order", genome.chaperones() + 1), true);
            }
        }
        return ok ? InteractionResult.SUCCESS : InteractionResult.FAIL;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        out.accept(Component.translatable("tooltip.geneticengineering.chaperone", Balance.slots(tier), Balance.capacity(tier)).withStyle(ChatFormatting.GRAY));
        if (Balance.stackLimit(tier) > 1)
            out.accept(Component.translatable("tooltip.geneticengineering.chaperone.stack", "I".repeat(Balance.stackLimit(tier))).withStyle(ChatFormatting.GRAY));
    }
}

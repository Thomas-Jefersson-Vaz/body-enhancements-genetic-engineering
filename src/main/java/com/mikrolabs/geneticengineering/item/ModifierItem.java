package com.mikrolabs.geneticengineering.item;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;

import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.data.ProteinData;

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

/** Promoters and the graft vector: used from the main hand on an ampoule held in the off hand. */
public class ModifierItem extends Item {
    private final UnaryOperator<ProteinData> change;

    public ModifierItem(UnaryOperator<ProteinData> change, Properties properties) {
        super(properties);
        this.change = change;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        ItemStack ampoules = player.getOffhandItem();
        ProteinData data = ampoules.get(ModRegistry.PROTEIN.get());
        if (data == null) {
            if (player instanceof ServerPlayer sp) sp.sendSystemMessage(Component.translatable("message.geneticengineering.hold_ampoule"), true);
            return InteractionResult.FAIL;
        }
        ProteinData next = change.apply(data);
        if (next.equals(data)) return InteractionResult.FAIL;
        if (player instanceof ServerPlayer) {
            ItemStack result = ampoules.split(1);
            result.set(ModRegistry.PROTEIN.get(), next);
            player.getItemInHand(hand).consume(1, player);
            level.playSound(null, player.blockPosition(), ModRegistry.SOUND_COMPLETE.get(), SoundSource.PLAYERS, 0.6F, 1.2F);
            if (ampoules.isEmpty()) player.setItemInHand(InteractionHand.OFF_HAND, result);
            else if (!player.getInventory().add(result)) player.drop(result, false);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        out.accept(Component.translatable(getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
        out.accept(Component.translatable("tooltip.geneticengineering.modifier").withStyle(ChatFormatting.DARK_GRAY));
    }
}

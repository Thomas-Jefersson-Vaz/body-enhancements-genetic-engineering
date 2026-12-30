package com.mikrolabs.geneticengineering.item;

import java.util.function.Consumer;

import com.mikrolabs.geneticengineering.core.Amino;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public class AminoItem extends Item {
    private final Amino amino;

    public AminoItem(Amino amino, Properties properties) {
        super(properties);
        this.amino = amino;
    }

    public Amino amino() { return amino; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        out.accept(Component.translatable("tooltip.geneticengineering.tier", amino.tier()).withStyle(ChatFormatting.DARK_AQUA));
        out.accept(Component.translatable("tooltip.geneticengineering.amino." + amino.id()).withStyle(ChatFormatting.GRAY));
    }
}

package com.mikrolabs.geneticengineering.item;

import java.util.function.Consumer;

import com.mikrolabs.geneticengineering.ModRegistry;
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

    public static ItemStack create(Amino amino, int level, int count) {
        ItemStack stack = new ItemStack(ModRegistry.AMINOS.get(amino).get(), count);
        if (level > 1) stack.set(ModRegistry.LEVEL.get(), level);
        return stack;
    }

    /** Set by the material it came from: iron gives I, netherite gives III. */
    public static int level(ItemStack stack) { return stack.getOrDefault(ModRegistry.LEVEL.get(), 1); }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.geneticengineering.amino.of", super.getName(stack), "I".repeat(level(stack)));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        out.accept(Component.translatable("tooltip.geneticengineering.tier", Math.max(amino.tier(), level(stack))).withStyle(ChatFormatting.DARK_AQUA));
        out.accept(Component.translatable("tooltip.geneticengineering.amino." + amino.id()).withStyle(ChatFormatting.GRAY));
        out.accept(Component.translatable("tooltip.geneticengineering.amino.level").withStyle(ChatFormatting.DARK_GRAY));
    }
}

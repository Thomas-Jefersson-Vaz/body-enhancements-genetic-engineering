package com.mikrolabs.geneticengineering.item;

import java.util.function.Consumer;

import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.data.Protein;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** Reusable recipe card: tells the synthesizer which protein to fold. */
public class SequenceItem extends Item {
    public SequenceItem(Properties properties) { super(properties); }

    public static ItemStack create(Identifier protein) {
        ItemStack stack = new ItemStack(ModRegistry.SEQUENCE_ITEM.get());
        stack.set(ModRegistry.SEQUENCE.get(), protein);
        return stack;
    }

    @Override
    public Component getName(ItemStack stack) {
        Identifier id = stack.get(ModRegistry.SEQUENCE.get());
        return id == null ? super.getName(stack) : Component.translatable("item.geneticengineering.sequence.of", Protein.name(id));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        Identifier id = stack.get(ModRegistry.SEQUENCE.get());
        if (id == null || context.registries() == null) return;
        context.registries().lookup(Protein.KEY).flatMap(l -> l.get(net.minecraft.resources.ResourceKey.create(Protein.KEY, id))).ifPresent(h -> {
            Protein p = h.value();
            out.accept(Component.translatable("tooltip.geneticengineering.tier", p.tier()).withStyle(ChatFormatting.DARK_AQUA));
            p.sequence().forEach((a, n) -> out.accept(Component.literal(" " + n + "x ")
                    .append(Component.translatable("item.geneticengineering." + a.id() + "_amino")).withStyle(ChatFormatting.GRAY)));
            out.accept(Component.translatable("tooltip.geneticengineering.reusable").withStyle(ChatFormatting.DARK_GREEN));
        });
    }
}

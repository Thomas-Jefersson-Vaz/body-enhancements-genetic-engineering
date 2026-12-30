package com.mikrolabs.geneticengineering.item;

import java.util.function.Consumer;

import com.mikrolabs.geneticengineering.compat.guideme.GuideBook;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

/** Opens the book. Our own item instead of GuideME's, so JEI and the creative tab list it with the rest of the mod. */
public class GuideItem extends Item {
    public GuideItem(Properties properties) { super(properties); }

    public static boolean available() { return ModList.get().isLoaded("guideme"); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            if (available()) GuideBook.open(player);
            else player.sendOverlayMessage(Component.translatable("message.geneticengineering.no_guideme"));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        out.accept(Component.translatable("item.geneticengineering.guide.desc").withStyle(ChatFormatting.GRAY));
    }
}

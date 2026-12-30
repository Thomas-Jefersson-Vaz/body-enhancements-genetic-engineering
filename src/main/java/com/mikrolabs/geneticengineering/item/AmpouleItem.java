package com.mikrolabs.geneticengineering.item;

import java.util.List;
import java.util.function.Consumer;

import com.mikrolabs.geneticengineering.Config;
import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.core.Balance;
import com.mikrolabs.geneticengineering.core.DeNovo;
import com.mikrolabs.geneticengineering.core.Promoter;
import com.mikrolabs.geneticengineering.data.Genome;
import com.mikrolabs.geneticengineering.data.Protein;
import com.mikrolabs.geneticengineering.data.ProteinData;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Single-use injector filled with one protein. */
public class AmpouleItem extends Item {
    public AmpouleItem(Properties properties) { super(properties); }

    public static ItemStack create(ProteinData data, int color) {
        ItemStack stack = new ItemStack(ModRegistry.AMPOULE.get());
        stack.set(ModRegistry.PROTEIN.get(), data);
        // The item model reads this color to tint the liquid.
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(), List.of(color)));
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) { return 20; }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) { return ItemUseAnimation.BOW; }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ProteinData data = player.getItemInHand(hand).get(ModRegistry.PROTEIN.get());
        if (data == null) return InteractionResult.PASS;
        if (!player.getData(ModRegistry.GENOME).canAccept(data)) {
            if (player instanceof ServerPlayer sp) sp.sendSystemMessage(Component.translatable("message.geneticengineering.no_slots"), true);
            return InteractionResult.FAIL;
        }
        if (inject(player, data).equals(player.getData(ModRegistry.GENOME))) {
            if (player instanceof ServerPlayer sp) sp.sendSystemMessage(Component.translatable("message.geneticengineering.no_gain"), true);
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    /** The genome after this dose; unchanged when the dose would be wasted. Sneaking renews the time without raising the level. */
    private static Genome inject(Player player, ProteinData data) {
        Genome genome = player.getData(ModRegistry.GENOME);
        var protein = data.resolve(player.level().registryAccess());
        if (protein == null || !genome.canAccept(data)) return genome;
        return genome.inject(data, Math.max(1, (int) (protein.seconds() * Config.DURATION.get())), protein.scales() && !player.isShiftKeyDown());
    }

    private static int level(Genome genome, ProteinData data) {
        return genome.entries().stream().filter(e -> e.data().sameMolecule(data)).mapToInt(e -> e.data().potency()).findFirst().orElse(0);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ProteinData data = stack.get(ModRegistry.PROTEIN.get());
        if (data != null && entity instanceof ServerPlayer player) {
            Genome genome = player.getData(ModRegistry.GENOME), next = inject(player, data);
            if (!next.equals(genome)) {
                player.setData(ModRegistry.GENOME, next);
                int before = level(genome, data), after = level(next, data);
                if (before > 0 && after > before) player.sendSystemMessage(Component.translatable("item.geneticengineering.ampoule.short", data.name(), "I".repeat(after)), true);
                level.playSound(null, player.blockPosition(), ModRegistry.SOUND_INJECT.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
                stack.consume(1, player);
            }
        }
        return stack;
    }

    @Override
    public Component getName(ItemStack stack) {
        ProteinData data = stack.get(ModRegistry.PROTEIN.get());
        if (data == null) return super.getName(stack);
        return Component.translatable("item.geneticengineering.ampoule.of", data.name(), "I".repeat(data.potency()));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        ProteinData data = stack.get(ModRegistry.PROTEIN.get());
        return data != null && data.graft() || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        ProteinData data = stack.get(ModRegistry.PROTEIN.get());
        if (data != null) describe(data, out);
    }

    /** What the protein does, also shown by the genome screen. */
    public static void describe(ProteinData data, Consumer<Component> out) {
        if (data.isDeNovo()) {
            DeNovo.traits(data.composition()).forEach((t, base) -> { double v = base * Balance.strength(data.potency()); out.accept(Component.translatable(
                    "tooltip.geneticengineering.trait." + t.name().toLowerCase(java.util.Locale.ROOT),
                    t == DeNovo.Trait.SPEED || t == DeNovo.Trait.MINING ? Math.round(v * 100) + "%" : String.format(java.util.Locale.ROOT, "%.1f", v))
                    .withStyle(ChatFormatting.BLUE)); });
            out.accept(Component.translatable("tooltip.geneticengineering.load", Balance.load(DeNovo.instability(data.composition()), data.potency(), data.promoter(), data.graft())).withStyle(ChatFormatting.GOLD));
        } else {
            out.accept(Protein.description(data.protein(), data.potency()).copy().withStyle(ChatFormatting.GRAY));
        }
        if (data.promoter() != Promoter.CONSTITUTIVE)
            out.accept(Component.translatable("tooltip.geneticengineering.when", Component.translatable("promoter.geneticengineering." + data.promoter().id()))
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        if (data.graft()) out.accept(Component.translatable("tooltip.geneticengineering.graft").withStyle(ChatFormatting.GREEN));
    }
}

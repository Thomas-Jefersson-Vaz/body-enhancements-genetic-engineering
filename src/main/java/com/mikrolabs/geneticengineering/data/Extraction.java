package com.mikrolabs.geneticengineering.data;

import com.mikrolabs.geneticengineering.core.Amino;
import com.mikrolabs.geneticengineering.core.Balance;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import com.mikrolabs.geneticengineering.ModRegistry;

/** Data map value: {@code data/geneticengineering/data_maps/item/extraction.json}. */
public record Extraction(Amino amino, int amount, int level) {
    public static final Codec<Extraction> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codecs.AMINO.fieldOf("amino").forGetter(Extraction::amino),
            Codec.intRange(1, 64).fieldOf("amount").forGetter(Extraction::amount),
            Codec.intRange(1, Balance.MAX_POTENCY).optionalFieldOf("level", 1).forGetter(Extraction::level)).apply(i, Extraction::new));

    /** Good materials need a matrix even when their family does not. */
    public int tier() { return Math.max(amino.tier(), level); }

    public static @Nullable Extraction of(ItemStack stack) {
        return stack.isEmpty() ? null : BuiltInRegistries.ITEM.wrapAsHolder(stack.getItem()).getData(ModRegistry.EXTRACTION);
    }
}

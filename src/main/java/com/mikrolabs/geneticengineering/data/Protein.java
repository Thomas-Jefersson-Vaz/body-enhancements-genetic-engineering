package com.mikrolabs.geneticengineering.data;

import java.util.List;
import java.util.Map;

import com.mikrolabs.geneticengineering.GeneticEngineering;
import com.mikrolabs.geneticengineering.core.Ability;
import com.mikrolabs.geneticengineering.core.Amino;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;

/** Datapack object, loaded from {@code data/<namespace>/geneticengineering/protein/<name>.json}. */
public record Protein(int tier, int color, TagKey<Item> source, Map<Amino, Integer> sequence, int instability, int seconds,
        List<Effect> effects, List<Modifier> attributes, List<Ability> abilities) {

    public static final ResourceKey<Registry<Protein>> KEY = ResourceKey.createRegistryKey(GeneticEngineering.id("protein"));

    public record Effect(Holder<MobEffect> effect, int amplifier) {
        public static final Codec<Effect> CODEC = RecordCodecBuilder.create(i -> i.group(
                BuiltInRegistries.MOB_EFFECT.holderByNameCodec().fieldOf("effect").forGetter(Effect::effect),
                Codec.intRange(0, 9).optionalFieldOf("amplifier", 0).forGetter(Effect::amplifier)).apply(i, Effect::new));
    }

    /** {@code scales = false} keeps the amount fixed no matter the potency (flight, for example). */
    public record Modifier(Holder<Attribute> attribute, double amount, boolean multiply, boolean scales) {
        public static final Codec<Modifier> CODEC = RecordCodecBuilder.create(i -> i.group(
                BuiltInRegistries.ATTRIBUTE.holderByNameCodec().fieldOf("attribute").forGetter(Modifier::attribute),
                Codec.DOUBLE.fieldOf("amount").forGetter(Modifier::amount),
                Codec.BOOL.optionalFieldOf("multiply", false).forGetter(Modifier::multiply),
                Codec.BOOL.optionalFieldOf("scales", true).forGetter(Modifier::scales)).apply(i, Modifier::new));

        public AttributeModifier.Operation operation() {
            return multiply ? AttributeModifier.Operation.ADD_MULTIPLIED_BASE : AttributeModifier.Operation.ADD_VALUE;
        }

        public double at(int potency) { return scales ? amount * (1.0 + 0.5 * (potency - 1)) : amount; }
    }

    public static final Codec<Protein> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(1, 6).fieldOf("tier").forGetter(Protein::tier),
            Codec.INT.fieldOf("color").forGetter(Protein::color),
            TagKey.codec(Registries.ITEM).fieldOf("source").forGetter(Protein::source),
            Codecs.COMPOSITION.fieldOf("sequence").forGetter(Protein::sequence),
            Codec.intRange(0, 1000).fieldOf("instability").forGetter(Protein::instability),
            Codec.intRange(1, 86400).optionalFieldOf("seconds", 600).forGetter(Protein::seconds),
            Effect.CODEC.listOf().optionalFieldOf("effects", List.of()).forGetter(Protein::effects),
            Modifier.CODEC.listOf().optionalFieldOf("attributes", List.of()).forGetter(Protein::attributes),
            Codecs.ABILITY.listOf().optionalFieldOf("abilities", List.of()).forGetter(Protein::abilities)).apply(i, Protein::new));

    public static Component name(Identifier id) { return Component.translatable(id.toLanguageKey("protein")); }

    public static Component description(Identifier id) { return Component.translatable(id.toLanguageKey("protein") + ".desc"); }
}

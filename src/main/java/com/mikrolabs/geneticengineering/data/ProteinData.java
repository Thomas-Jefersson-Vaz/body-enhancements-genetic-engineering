package com.mikrolabs.geneticengineering.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mikrolabs.geneticengineering.GeneticEngineering;
import com.mikrolabs.geneticengineering.core.Ability;
import com.mikrolabs.geneticengineering.core.Amino;
import com.mikrolabs.geneticengineering.core.Balance;
import com.mikrolabs.geneticengineering.core.DeNovo;
import com.mikrolabs.geneticengineering.core.Promoter;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jspecify.annotations.Nullable;

/**
 * What an ampoule carries and what a genome stores.
 * A catalogued protein has an id in the {@link Protein} registry; an invented one uses {@link #DE_NOVO} plus its composition.
 */
public record ProteinData(Identifier protein, int potency, boolean graft, Promoter promoter, Map<Amino, Integer> composition) {
    public static final Identifier DE_NOVO = GeneticEngineering.id("de_novo");
    private static final int DE_NOVO_SECONDS = 900;

    public static final Codec<ProteinData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Identifier.CODEC.fieldOf("protein").forGetter(ProteinData::protein),
            Codec.intRange(1, Balance.MAX_POTENCY).optionalFieldOf("potency", 1).forGetter(ProteinData::potency),
            Codec.BOOL.optionalFieldOf("graft", false).forGetter(ProteinData::graft),
            Codecs.PROMOTER.optionalFieldOf("promoter", Promoter.CONSTITUTIVE).forGetter(ProteinData::promoter),
            Codecs.COMPOSITION.optionalFieldOf("composition", Map.of()).forGetter(ProteinData::composition)).apply(i, ProteinData::new));

    public ProteinData {
        composition = Map.copyOf(composition);
    }

    public static ProteinData of(Identifier id, int potency) {
        return new ProteinData(id, potency, false, Promoter.CONSTITUTIVE, Map.of());
    }

    public static ProteinData deNovo(Map<Amino, Integer> comp, int potency) {
        return new ProteinData(DE_NOVO, potency, false, Promoter.CONSTITUTIVE, DeNovo.clamp(comp));
    }

    public ProteinData withPotency(int level) { return new ProteinData(protein, level, graft, promoter, composition); }

    public ProteinData withGraft() { return new ProteinData(protein, potency, true, promoter, composition); }

    public ProteinData withPromoter(Promoter p) { return new ProteinData(protein, potency, graft, p, composition); }

    public boolean isDeNovo() { return protein.equals(DE_NOVO); }

    /** Same molecule, regardless of potency, promoter or delivery. */
    public boolean sameMolecule(ProteinData o) { return protein.equals(o.protein) && composition.equals(o.composition); }

    /** Unique path used for attribute modifier ids. */
    public String key() {
        return isDeNovo() ? "de_novo/" + DeNovo.signature(composition).toLowerCase(java.util.Locale.ROOT)
                : protein.getNamespace() + "/" + protein.getPath();
    }

    public Component name() {
        return isDeNovo() ? Component.translatable("protein.geneticengineering.de_novo", DeNovo.signature(composition)) : Protein.name(protein);
    }

    /** Resolves the live definition; null when the datapack no longer has this protein. */
    public @Nullable Resolved resolve(RegistryAccess access) {
        if (isDeNovo()) {
            List<Protein.Modifier> mods = new ArrayList<>();
            DeNovo.traits(composition).forEach((trait, v) -> {
                switch (trait) {
                    case ARMOR -> mods.add(new Protein.Modifier(Attributes.ARMOR, v, false));
                    case SPEED -> mods.add(new Protein.Modifier(Attributes.MOVEMENT_SPEED, v, true));
                    case HEALTH -> mods.add(new Protein.Modifier(Attributes.MAX_HEALTH, v, false));
                    case MINING -> mods.add(new Protein.Modifier(Attributes.BLOCK_BREAK_SPEED, v, true));
                    case DAMAGE -> mods.add(new Protein.Modifier(Attributes.ATTACK_DAMAGE, v, false));
                    case REACH -> {
                        mods.add(new Protein.Modifier(Attributes.BLOCK_INTERACTION_RANGE, v, false));
                        mods.add(new Protein.Modifier(Attributes.ENTITY_INTERACTION_RANGE, v / 2, false));
                    }
                    case TOUGHNESS -> mods.add(new Protein.Modifier(Attributes.ARMOR_TOUGHNESS, v, false));
                }
            });
            return new Resolved(DeNovo.tier(composition), DeNovo.color(composition), DeNovo.instability(composition), DE_NOVO_SECONDS,
                    List.of(), mods, Set.of());
        }
        Protein p = access.lookupOrThrow(Protein.KEY).getValue(protein);
        return p == null ? null : new Resolved(p.tier(), 0xFF000000 | p.color(), p.instability(), p.seconds(), p.effects(), p.attributes(),
                Set.copyOf(p.abilities()));
    }

    public int load(RegistryAccess access) {
        Resolved r = resolve(access);
        return r == null ? 0 : Balance.load(r.instability(), potency, promoter, graft);
    }

    public record Resolved(int tier, int color, int instability, int seconds, List<Protein.Effect> effects,
            List<Protein.Modifier> attributes, Set<Ability> abilities) {
        /** Whether a higher level does anything: night vision and fire immunity never get stronger. */
        public boolean scales() {
            return attributes.stream().anyMatch(Protein.Modifier::scales) || abilities.stream().anyMatch(Ability::scales)
                    || effects.stream().anyMatch(e -> e.amplifier() > 0);
        }
    }
}

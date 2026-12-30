package com.mikrolabs.geneticengineering.data;

import java.util.ArrayList;
import java.util.List;

import com.mikrolabs.geneticengineering.core.Ability;
import com.mikrolabs.geneticengineering.core.Balance;
import com.mikrolabs.geneticengineering.core.Promoter;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.RegistryAccess;

/** Immutable player state. Every change creates a new genome, which keeps saving and syncing trivial. */
public record Genome(int chaperones, List<Entry> entries) {
    public static final Genome EMPTY = new Genome(0, List.of());

    /** {@code seconds} is -1 for permanent grafts. */
    public record Entry(ProteinData data, int seconds) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                ProteinData.CODEC.fieldOf("data").forGetter(Entry::data),
                Codec.INT.fieldOf("seconds").forGetter(Entry::seconds)).apply(i, Entry::new));

        public boolean permanent() { return seconds < 0; }
    }

    public static final MapCodec<Genome> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.intRange(0, Balance.MAX_TIER).optionalFieldOf("chaperones", 0).forGetter(Genome::chaperones),
            Entry.CODEC.listOf().optionalFieldOf("entries", List.of()).forGetter(Genome::entries)).apply(i, Genome::new));
    public static final Codec<Genome> CODEC = MAP_CODEC.codec();

    public Genome {
        entries = List.copyOf(entries);
    }

    public int slots() { return Balance.slots(chaperones); }

    public int capacity() { return Balance.capacity(chaperones); }

    public int load(RegistryAccess access) {
        int sum = 0;
        for (Entry e : entries) sum += load(e, access);
        return sum;
    }

    /** What one entry weighs here, after Harmonin. */
    public int load(Entry e, RegistryAccess access) {
        int load = e.data().load(access);
        return has(e, Ability.HARMONY, access) ? load : (int) Math.ceil(load * (1 - Balance.harmony(level(Ability.HARMONY, access))) - 1e-9);
    }

    /** Highest level of an ability among the proteins that always work, 0 without it. A load that depended on a promoter would flip rejection on and off. */
    public int level(Ability ability, RegistryAccess access) {
        return entries.stream().filter(e -> e.data().promoter() == Promoter.CONSTITUTIVE && has(e, ability, access)).mapToInt(e -> e.data().potency()).max().orElse(0);
    }

    public static boolean has(Entry e, Ability ability, RegistryAccess access) {
        var protein = e.data().resolve(access);
        return protein != null && protein.abilities().contains(ability);
    }

    public boolean canAccept(ProteinData data) {
        return entries.size() < slots() || entries.stream().anyMatch(e -> e.data().sameMolecule(data));
    }

    /**
     * Re-injecting the same molecule renews it and never lowers its level. With {@code stack} two equal doses make the next level, as far as the Chaperones allow.
     * Only a grafted dose changes a graft.
     */
    public Genome inject(ProteinData data, int seconds, boolean stack) {
        List<Entry> next = new ArrayList<>(entries);
        for (int i = 0; i < next.size(); i++) {
            Entry old = next.get(i);
            if (old.data().sameMolecule(data)) {
                if (old.permanent() && !data.graft()) return this;
                if (old.data().graft() == data.graft()) {
                    int had = old.data().potency(), dose = data.potency();
                    data = data.withPotency(stack ? Balance.stack(had, dose, chaperones) : Math.max(had, dose));
                }
                next.set(i, new Entry(data, data.graft() ? -1 : seconds));
                return new Genome(chaperones, next);
            }
        }
        next.add(new Entry(data, data.graft() ? -1 : seconds));
        return new Genome(chaperones, next);
    }

    /** One second passes. */
    public Genome age() {
        if (entries.stream().allMatch(Entry::permanent)) return this;
        List<Entry> next = new ArrayList<>();
        for (Entry e : entries) {
            if (e.permanent()) next.add(e);
            else if (e.seconds() > 1) next.add(new Entry(e.data(), e.seconds() - 1));
        }
        return new Genome(chaperones, next);
    }

    public Genome graftsOnly() { return new Genome(chaperones, entries.stream().filter(Entry::permanent).toList()); }

    public Genome purged() { return new Genome(chaperones, List.of()); }

    public Genome withChaperones(int level) { return new Genome(level, entries); }
}

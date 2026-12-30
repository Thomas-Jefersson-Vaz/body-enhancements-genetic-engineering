package com.mikrolabs.geneticengineering.data;

import java.util.Map;
import java.util.function.Function;

import com.mikrolabs.geneticengineering.core.Ability;
import com.mikrolabs.geneticengineering.core.Amino;
import com.mikrolabs.geneticengineering.core.Promoter;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

public final class Codecs {
    public static final Codec<Amino> AMINO = named(Amino::byId, Amino::id, "amino acid");
    public static final Codec<Promoter> PROMOTER = named(Promoter::byId, Promoter::id, "promoter");
    public static final Codec<Ability> ABILITY = named(Ability::byId, Ability::id, "ability");
    public static final Codec<Map<Amino, Integer>> COMPOSITION = Codec.unboundedMap(AMINO, Codec.intRange(1, 1024));

    private Codecs() {}

    private static <T> Codec<T> named(Function<String, T> from, Function<T, String> to, String what) {
        return Codec.STRING.comapFlatMap(s -> {
            T value = from.apply(s);
            return value == null ? DataResult.error(() -> "Unknown " + what + ": " + s) : DataResult.success(value);
        }, to);
    }
}

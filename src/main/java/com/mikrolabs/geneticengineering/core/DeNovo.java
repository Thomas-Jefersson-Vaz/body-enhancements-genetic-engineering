package com.mikrolabs.geneticengineering.core;

import java.util.EnumMap;
import java.util.Map;

/**
 * Invented proteins. The composition alone defines the result, so the same mix always folds the same way.
 * Each family counts up to 16 points and feeds one trait; stellar amplifies everything else.
 */
public final class DeNovo {
    public static final int MAX_POINTS = 16;
    public static final int MIN_FAMILIES = 2;

    public enum Trait { ARMOR, SPEED, HEALTH, MINING, DAMAGE, REACH, TOUGHNESS }

    private DeNovo() {}

    public static Map<Amino, Integer> clamp(Map<Amino, Integer> raw) {
        Map<Amino, Integer> out = new EnumMap<>(Amino.class);
        raw.forEach((a, n) -> { if (n > 0) out.put(a, Math.min(MAX_POINTS, n)); });
        return out;
    }

    public static boolean isViable(Map<Amino, Integer> comp) { return clamp(comp).size() >= MIN_FAMILIES; }

    public static int tier(Map<Amino, Integer> comp) {
        return clamp(comp).keySet().stream().mapToInt(Amino::tier).max().orElse(1);
    }

    /** Even mixes fold better: at least three families within 2 points of each other. */
    public static boolean isHarmonic(Map<Amino, Integer> comp) {
        var c = clamp(comp).values();
        if (c.size() < 3) return false;
        int max = c.stream().mapToInt(i -> i).max().orElse(0);
        int min = c.stream().mapToInt(i -> i).min().orElse(0);
        return max - min <= 2;
    }

    public static int instability(Map<Amino, Integer> comp) {
        int sum = clamp(comp).values().stream().mapToInt(i -> i).sum();
        return Math.max(5, (int) Math.round(sum * (isHarmonic(comp) ? 0.9 : 1.2)));
    }

    public static Map<Trait, Double> traits(Map<Amino, Integer> comp) {
        Map<Amino, Integer> c = clamp(comp);
        double boost = 1.0 + c.getOrDefault(Amino.STELLAR, 0) / (double) MAX_POINTS;
        Map<Trait, Double> out = new EnumMap<>(Trait.class);
        c.forEach((a, n) -> {
            switch (a) {
                case STRUCTURAL -> out.put(Trait.ARMOR, 0.25 * n * boost);
                case CONDUCTIVE -> out.put(Trait.SPEED, 0.01 * n * boost);
                case ORGANIC -> out.put(Trait.HEALTH, 0.5 * n * boost);
                case CRYSTALLINE -> out.put(Trait.MINING, 0.03 * n * boost);
                case VOLATILE -> out.put(Trait.DAMAGE, 0.25 * n * boost);
                case ENDER -> out.put(Trait.REACH, 0.125 * n * boost);
                case STELLAR -> out.put(Trait.TOUGHNESS, 0.25 * n);
            }
        });
        return out;
    }

    /** Mixed color, weighted by points. */
    public static int color(Map<Amino, Integer> comp) {
        long r = 0, g = 0, b = 0, t = 0;
        for (var e : clamp(comp).entrySet()) {
            int c = e.getKey().color(), n = e.getValue();
            r += (long) ((c >> 16) & 255) * n;
            g += (long) ((c >> 8) & 255) * n;
            b += (long) (c & 255) * n;
            t += n;
        }
        if (t == 0) return 0xFFFFFFFF;
        return 0xFF000000 | (int) (r / t) << 16 | (int) (g / t) << 8 | (int) (b / t);
    }

    /** Stable readable signature, for example S8-C4-V2. */
    public static String signature(Map<Amino, Integer> comp) {
        StringBuilder sb = new StringBuilder();
        for (var e : clamp(comp).entrySet()) {
            if (!sb.isEmpty()) sb.append('-');
            sb.append(switch (e.getKey()) {
                case STRUCTURAL -> "S"; case CONDUCTIVE -> "C"; case ORGANIC -> "O"; case CRYSTALLINE -> "K";
                case VOLATILE -> "V"; case ENDER -> "E"; case STELLAR -> "X";
            }).append(e.getValue());
        }
        return sb.toString();
    }
}

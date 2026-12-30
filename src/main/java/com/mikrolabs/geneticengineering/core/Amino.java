package com.mikrolabs.geneticengineering.core;

import java.util.Locale;

/** The seven amino acid families. {@link #tier} is the progression tier in which the family first becomes available. */
public enum Amino {
    STRUCTURAL(1, 0xFF9FB2C4),
    CONDUCTIVE(1, 0xFFE0563F),
    ORGANIC(1, 0xFF7CC25B),
    CRYSTALLINE(1, 0xFF5CC8E6),
    VOLATILE(2, 0xFFF39A2B),
    ENDER(3, 0xFF9A63D8),
    STELLAR(4, 0xFFF6DE6B);

    private final int tier;
    private final int color;

    Amino(int tier, int color) {
        this.tier = tier;
        this.color = color;
    }

    public int tier() { return tier; }

    public int color() { return color; }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Amino byId(String id) {
        for (Amino a : values()) if (a.id().equals(id)) return a;
        return null;
    }
}

package com.mikrolabs.geneticengineering.machine;

import java.util.Locale;

import com.mikrolabs.geneticengineering.core.Amino;

/** What a machine is doing or why it stopped, with one number of detail. Sent to the screen as shorts. */
public enum Status {
    WORKING, SLOW, EMPTY, OUTPUT_FULL, NO_POWER,
    /** Detail: tier of the matrix. */
    NO_MATRIX,
    NO_TEMPLATE, NO_SEQUENCE,
    /** Detail: family and missing amount, see {@link #missing}. */
    NO_AMINO,
    TOO_FEW_FAMILIES;

    private static final int FAMILIES = Amino.values().length;

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public boolean running() { return this == WORKING || this == SLOW; }

    /** An empty machine waits, it is not stuck. */
    public boolean blocked() { return !running() && this != EMPTY; }

    static int missing(Amino amino, int amount) { return Math.min(4000, amount) * FAMILIES + amino.ordinal(); }

    public static Amino amino(int detail) { return Amino.values()[Math.floorMod(detail, FAMILIES)]; }

    public static int amount(int detail) { return detail / FAMILIES; }

    static Status byIndex(int i) { return i >= 0 && i < values().length ? values()[i] : EMPTY; }
}

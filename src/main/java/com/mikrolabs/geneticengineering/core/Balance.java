package com.mikrolabs.geneticengineering.core;

/** Every balance formula in one place. Pure functions, covered by unit tests. */
public final class Balance {
    public static final int MAX_TIER = 6;
    public static final int MAX_POTENCY = 3;
    /** Above this tier a machine refuses to run without power. */
    public static final int MANUAL_TIER_LIMIT = 2;
    /** Work units added per tick when powered / unpowered. */
    public static final int POWERED_WORK = 4;
    public static final int MANUAL_WORK = 1;

    private Balance() {}

    /** A matrix of tier N unlocks work of tier N+1, so tier 1 needs no matrix at all. */
    public static boolean canProcess(int matrixTier, int workTier) {
        return workTier <= matrixTier + 1;
    }

    public static int ticks(int baseTicks, int matrixTier) {
        return Math.max(10, (int) Math.round(baseTicks * (1.0 - 0.14 * matrixTier)));
    }

    /** FE per operation: 2k, 8k, 32k, 128k, 512k, 2M. */
    public static int energy(int workTier) {
        return 2_000 << (2 * (clampTier(workTier) - 1));
    }

    /** FE per item extracted. */
    public static int extractionEnergy(int workTier) { return energy(workTier) / 8; }

    public static int energyCapacity(int matrixTier) {
        return 40_000 << (2 * Math.min(4, Math.max(0, matrixTier - 1)));
    }

    /** Items an extractor eats per operation. */
    public static int batch(int matrixTier) {
        return 1 << Math.min(MAX_TIER, Math.max(0, matrixTier));
    }

    /** Potency is deterministic on purpose: autocrafting needs predictable outputs. */
    public static int potency(int matrixTier, int proteinTier) {
        return Math.min(MAX_POTENCY, 1 + Math.max(0, matrixTier + 1 - proteinTier) / 2);
    }

    public static int slots(int chaperoneLevel) { return 3 + chaperoneLevel; }

    public static int capacity(int chaperoneLevel) { return 100 + 50 * chaperoneLevel; }

    public static int load(int instability, int potency, Promoter promoter, boolean graft) {
        double v = instability * (1.0 + 0.25 * (potency - 1)) * promoter.loadFactor() * (graft ? 1.25 : 1.0);
        return (int) Math.ceil(v - 1e-9);
    }

    /** 0 = stable, 1 = hunger, 2 = weakness and nausea, 3 = cellular decay. */
    public static int rejectionStage(int load, int capacity) {
        double r = load / (double) capacity;
        return r <= 1.0 ? 0 : r <= 1.25 ? 1 : r <= 1.5 ? 2 : 3;
    }

    private static int clampTier(int t) { return Math.max(1, Math.min(MAX_TIER, t)); }
}

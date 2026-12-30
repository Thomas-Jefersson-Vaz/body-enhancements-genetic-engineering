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

    /** Each level above I works like one tier more. The best matrix makes everything. */
    public static int workTier(int proteinTier, int potency) { return Math.min(MAX_TIER + 1, proteinTier + potency - 1); }

    public static int slots(int chaperoneLevel) { return 3 + chaperoneLevel; }

    public static int capacity(int chaperoneLevel) { return 100 + 50 * chaperoneLevel; }

    /** Bonuses and load grow together, so a higher level saves slots, never capacity. */
    public static double strength(int potency) { return 1.0 + 0.5 * (potency - 1); }

    /** Highest level reached by injecting the same protein again. */
    public static int stackLimit(int chaperoneLevel) { return chaperoneLevel >= 4 ? 3 : chaperoneLevel >= 2 ? 2 : 1; }

    /** Two equal doses make the next level, so weak ampoules alone never reach III. */
    public static int stack(int had, int dose, int chaperoneLevel) {
        return Math.max(Math.max(had, dose), had == dose ? Math.min(had + 1, stackLimit(chaperoneLevel)) : 0);
    }

    /** Share of the load that Harmonin takes off every other protein: 15%, 25%, 35%. */
    public static double harmony(int potency) { return potency == 0 ? 0 : 0.05 + 0.1 * potency; }

    public static int load(int instability, int potency, Promoter promoter, boolean graft) {
        double v = instability * strength(potency) * promoter.loadFactor() * (graft ? 1.25 : 1.0);
        return (int) Math.ceil(v - 1e-9);
    }

    /** 0 = stable, 1 = hunger, 2 = weakness and nausea, 3 = cellular decay. */
    public static int rejectionStage(int load, int capacity) {
        double r = load / (double) capacity;
        return r <= 1.0 ? 0 : r <= 1.25 ? 1 : r <= 1.5 ? 2 : 3;
    }

    private static int clampTier(int t) { return Math.max(1, Math.min(MAX_TIER, t)); }
}

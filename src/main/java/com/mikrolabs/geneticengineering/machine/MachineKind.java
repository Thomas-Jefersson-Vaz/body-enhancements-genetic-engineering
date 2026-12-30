package com.mikrolabs.geneticengineering.machine;

import java.util.Locale;

public enum MachineKind {
    EXTRACTOR(80), SEQUENCER(300), SYNTHESIZER(200);

    /** Powered duration of one operation, before the matrix discount. */
    public final int baseTicks;

    MachineKind(int baseTicks) { this.baseTicks = baseTicks; }

    public String id() { return name().toLowerCase(Locale.ROOT); }
}

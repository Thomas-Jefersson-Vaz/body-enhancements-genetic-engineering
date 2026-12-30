package com.mikrolabs.geneticengineering.machine;

import java.util.Locale;

/** What one face of a machine lets through. Everything is open until the player changes it. */
public enum SideMode {
    ALL, INPUT, OUTPUT, EXTRA, ENERGY, NONE;

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public boolean items() { return this != ENERGY && this != NONE; }

    public boolean energy() { return this == ALL || this == ENERGY; }

    public boolean ejects() { return this == ALL || this == OUTPUT; }

    boolean inserts(int slot) {
        return switch (this) {
            case ALL -> slot < MachineBlockEntity.INPUTS || slot == MachineBlockEntity.SPECIAL;
            case INPUT -> slot < MachineBlockEntity.INPUTS;
            case EXTRA -> isExtra(slot);
            default -> false;
        };
    }

    /** Extra sides also give items back, so a matrix or a sequence can be swapped by pipes. */
    boolean extracts(int slot) { return ejects() ? slot >= MachineBlockEntity.FIRST_OUTPUT : this == EXTRA && isExtra(slot); }

    private static boolean isExtra(int slot) { return slot == MachineBlockEntity.MATRIX || slot == MachineBlockEntity.SPECIAL; }

    public SideMode step(int by) { return values()[Math.floorMod(ordinal() + by, values().length)]; }

    static SideMode byIndex(int i) { return i >= 0 && i < values().length ? values()[i] : ALL; }
}

package com.mikrolabs.geneticengineering.machine;

import java.util.Locale;

import net.minecraft.core.Direction;

/** Faces relative to the front, as seen by a player looking at the machine, so the setup survives rotation. */
public enum Face {
    FRONT, BACK, LEFT, RIGHT, TOP, BOTTOM;

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Face of(Direction side, Direction front) {
        if (side == Direction.UP) return TOP;
        if (side == Direction.DOWN) return BOTTOM;
        if (side == front) return FRONT;
        if (side == front.getOpposite()) return BACK;
        return side == front.getClockWise() ? LEFT : RIGHT;
    }
}

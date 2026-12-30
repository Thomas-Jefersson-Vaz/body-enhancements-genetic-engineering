package com.mikrolabs.geneticengineering.core;

import java.util.Locale;

/** Behaviours that attributes and status effects cannot express. */
public enum Ability {
    REGENERATION, TELEPORT, NO_FALL, MAGNET, PHOTOSYNTHESIS, SONAR, HYDROPHOBIC, CLEANSING;

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Ability byId(String id) {
        for (Ability a : values()) if (a.id().equals(id)) return a;
        return null;
    }
}

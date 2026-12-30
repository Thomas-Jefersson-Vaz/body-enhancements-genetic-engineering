package com.mikrolabs.geneticengineering.core;

import java.util.Locale;

/** Gene regulation: decides when a protein is expressed. Conditional proteins weigh less on the genome. */
public enum Promoter {
    CONSTITUTIVE, LOW_HEALTH, FALLING, BURNING, COMBAT, SNEAKING, NIGHT, UNDERWATER;

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public double loadFactor() { return this == CONSTITUTIVE ? 1.0 : 0.6; }

    public static Promoter byId(String id) {
        for (Promoter p : values()) if (p.id().equals(id)) return p;
        return null;
    }
}

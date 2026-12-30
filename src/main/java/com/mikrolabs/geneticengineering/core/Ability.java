package com.mikrolabs.geneticengineering.core;

import java.util.Locale;

/** Behaviours that attributes and status effects cannot express. */
public enum Ability {
    REGENERATION, TELEPORT, NO_FALL, MAGNET, PHOTOSYNTHESIS, SONAR,
    /** Water hurts at level I only. */
    HYDROPHOBIC, CLEANSING, FIRE_HEALING, WATER_HEALING,
    /** II: no Blindness or Darkness. III: nearby creatures glow. */
    CLEAR_SIGHT,
    /** III: hits set the target on fire. */
    IGNITION,
    /** Cancels a death, then recharges. */
    DEATH_SAVE, CAMOUFLAGE, EXPERIENCE, LIFESTEAL, REFLECTION, CROP_GROWTH, GLIDE,
    /** Heals and blocks harmful effects, more of them at each level. */
    IMMUNITY,
    /** Brings the player back from the void, then recharges. */
    VOID_RETURN,
    /** The other proteins weigh less. */
    HARMONY;

    /** False when a higher potency changes nothing. */
    public boolean scales() { return this != NO_FALL && this != CLEANSING; }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Ability byId(String id) {
        for (Ability a : values()) if (a.id().equals(id)) return a;
        return null;
    }
}

package com.mikrolabs.geneticengineering;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server config (serverconfig/geneticengineering-server.toml), so packs and servers control the balance. */
public final class Config {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue DURATION = B.comment("Multiplies the duration of temporary proteins.")
            .defineInRange("durationMultiplier", 1.0, 0.1, 100.0);
    public static final ModConfigSpec.DoubleValue ENERGY = B.comment("Multiplies the FE cost of every machine.")
            .defineInRange("energyMultiplier", 1.0, 0.0, 5.0);
    public static final ModConfigSpec.BooleanValue KEEP_GRAFTS = B.comment("Keep permanent grafts after death.")
            .define("keepGraftsOnDeath", true);
    public static final ModConfigSpec.BooleanValue REJECTION = B.comment("Apply side effects when the genome is overloaded.")
            .define("rejection", true);
    public static final ModConfigSpec.IntValue TELEPORT_RANGE = B.comment("Base range, in blocks, of the Enderin teleport.")
            .defineInRange("teleportRange", 12, 4, 64);
    public static final ModConfigSpec.BooleanValue MACHINE_SOUND = B.comment("Play the machine hum.").define("machineSound", true);

    static final ModConfigSpec SPEC = B.build();

    private Config() {}
}

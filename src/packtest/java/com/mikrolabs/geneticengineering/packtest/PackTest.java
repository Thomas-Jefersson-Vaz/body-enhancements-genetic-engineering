package com.mikrolabs.geneticengineering.packtest;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Plays the manual checks A, B and C of docs/en/CORE_FEATURES.md inside a real pack, then closes the game.
 * Started by tools/pack_test.py: without the flag file it does nothing.
 */
@Mod(PackTest.MOD_ID)
public final class PackTest {
    static final String MOD_ID = "geneticengineering_packtest";
    /** Same names as in tools/pack_test.py, which deletes both. */
    private static final String WORLD = "geneticengineering_packtest", FLAG = "geneticengineering_packtest.run";
    /** On the surface of a flat world. */
    static final BlockPos ORIGIN = new BlockPos(0, -60, 0);

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static int wait, failed;
    private static boolean started;

    /** Runs once {@code delay} ticks after the previous step; a step that returns false is repeated until {@code timeout}. */
    private static final class Step {
        final String name;
        final Supplier<Boolean> run;
        final int delay;
        int timeout;

        Step(String name, int delay, int timeout, Supplier<Boolean> run) {
            this.name = name;
            this.delay = delay;
            this.timeout = timeout;
            this.run = run;
        }
    }

    public PackTest() {
        if (FMLPaths.GAMEDIR.get().resolve(FLAG).toFile().delete()) NeoForge.EVENT_BUS.addListener(PackTest::tick);
    }

    static void log(String text) { LOGGER.info("PACKTEST {}", text); }

    static void check(String name, boolean ok, Object got) {
        if (!ok) failed++;
        log((ok ? "PASS " : "FAIL ") + name + " -> " + got);
    }

    static void client(String name, int delay, Runnable run) {
        STEPS.add(new Step(name, delay, 0, () -> {
            run.run();
            return true;
        }));
    }

    static void server(String name, int delay, Consumer<ServerPlayer> run) { client(name, delay, () -> onServer(run)); }

    /** Waits for something to become true, so slow computers do not fail and fast ones do not wait. */
    static void until(String name, int seconds, Predicate<ServerLevel> condition, Consumer<ServerLevel> report) {
        boolean[] ok = new boolean[1];
        STEPS.add(new Step(name, 10, seconds * 20, () -> {
            onServer(p -> ok[0] = condition.test(p.level()));
            return ok[0];
        }));
        server(name, 0, p -> report.accept(p.level()));
    }

    private static void onServer(Consumer<ServerPlayer> run) {
        var server = Minecraft.getInstance().getSingleplayerServer();
        server.executeBlocking(() -> run.accept(server.getPlayerList().getPlayers().getFirst()));
    }

    private static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!started) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            started = true;
            log("creating the world");
            PackChecks.schedule();
            client("end", 5, () -> {
                log("DONE, " + failed + " failed");
                mc.stop();
            });
            wait = 100;
            mc.createWorldOpenFlows().createFreshLevel(WORLD,
                    new LevelSettings(WORLD, GameType.CREATIVE, LevelSettings.DifficultySettings.DEFAULT, true, WorldDataConfiguration.DEFAULT),
                    new WorldOptions(0, false, false), WorldPresets::createFlatWorldDimensions, mc.screen);
            return;
        }
        if (mc.player == null || STEPS.isEmpty() || wait-- > 0) return;
        Step step = STEPS.peek();
        try {
            if (!step.run.get() && (step.timeout -= 10) > 0) {
                wait = 10;
                return;
            }
        } catch (Throwable t) {
            failed++;
            LOGGER.error("PACKTEST FAIL exception in {}", step.name, t);
        }
        STEPS.poll();
        wait = STEPS.isEmpty() ? 0 : STEPS.peek().delay;
    }
}

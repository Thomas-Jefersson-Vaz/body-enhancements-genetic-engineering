package com.mikrolabs.geneticengineering.client;

import com.mikrolabs.geneticengineering.ActivatePayload;
import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.GeneticEngineering;
import com.mikrolabs.geneticengineering.Gliding;
import com.mikrolabs.geneticengineering.core.Balance;
import com.mikrolabs.geneticengineering.data.Genome;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

@Mod(value = GeneticEngineering.MOD_ID, dist = Dist.CLIENT)
public final class GeneticEngineeringClient {
    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(GeneticEngineering.id("main"));
    private static final KeyMapping ACTIVATE = new KeyMapping("key.geneticengineering.activate", GLFW.GLFW_KEY_V, CATEGORY);
    private static final KeyMapping GENOME = new KeyMapping("key.geneticengineering.genome", GLFW.GLFW_KEY_N, CATEGORY);

    public GeneticEngineeringClient(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(RegisterMenuScreensEvent.class, e -> e.register(ModRegistry.MACHINE_MENU.get(), MachineScreen::new));
        modBus.addListener(RegisterGuiLayersEvent.class, e -> e.registerAboveAll(GeneticEngineering.id("genome"), GeneticEngineeringClient::hud));
        modBus.addListener(RegisterKeyMappingsEvent.class, e -> {
            e.registerCategory(CATEGORY);
            e.register(ACTIVATE);
            e.register(GENOME);
        });
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, e -> keys());
    }

    private static void keys() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        // Vanilla moves the player on the client, so the push of Glidin II and III has to happen here too.
        int glide = mc.player.isFallFlying() ? Gliding.level(mc.player) : 0;
        if (glide > 1) mc.player.addDeltaMovement(mc.player.getLookAngle().scale(0.01 * (glide - 1)));
        while (ACTIVATE.consumeClick()) ClientPacketDistributor.sendToServer(new ActivatePayload());
        while (GENOME.consumeClick()) mc.setScreen(new GenomeScreen());
    }

    /** Thin load bar on the left edge, shown only while the genome holds something. */
    private static void hud(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        Genome genome = mc.player.getData(ModRegistry.GENOME);
        if (genome.entries().isEmpty()) return;
        int x = 4, h = 60, y = g.guiHeight() / 2 - h / 2;
        int load = genome.load(mc.player.registryAccess());
        int fill = (int) Math.min(h, (long) h * load / genome.capacity());
        g.fill(x - 1, y - 1, x + 4, y + h + 1, 0xA0101418);
        g.fill(x, y + h - fill, x + 3, y + h, stageColor(Balance.rejectionStage(load, genome.capacity())));
    }

    static int stageColor(int stage) {
        return switch (stage) {
            case 0 -> 0xFF54D6A8;
            case 1 -> 0xFFF2C94C;
            case 2 -> 0xFFF2994A;
            default -> 0xFFEB5757;
        };
    }
}

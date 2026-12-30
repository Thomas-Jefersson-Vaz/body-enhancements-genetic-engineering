package com.mikrolabs.geneticengineering;

import com.mikrolabs.geneticengineering.data.Protein;
import com.mojang.logging.LogUtils;

import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import org.slf4j.Logger;

@Mod(GeneticEngineering.MOD_ID)
public final class GeneticEngineering {
    public static final String MOD_ID = "geneticengineering";
    public static final Logger LOGGER = LogUtils.getLogger();

    public GeneticEngineering(IEventBus modBus, ModContainer container) {
        ModRegistry.register(modBus);
        container.registerConfig(ModConfig.Type.SERVER, Config.SPEC);

        modBus.addListener(DataPackRegistryEvent.NewRegistry.class, e -> e.dataPackRegistry(Protein.KEY, Protein.CODEC, Protein.CODEC));
        modBus.addListener(RegisterDataMapTypesEvent.class, e -> e.register(ModRegistry.EXTRACTION));
        modBus.addListener(RegisterPayloadHandlersEvent.class, e -> e.registrar("1")
                .playToServer(ActivatePayload.TYPE, ActivatePayload.STREAM_CODEC, ActivatePayload::handle));

        NeoForge.EVENT_BUS.register(GenomeEvents.class);
    }

    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(MOD_ID, path); }
}

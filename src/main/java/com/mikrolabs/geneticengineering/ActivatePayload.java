package com.mikrolabs.geneticengineering;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client to server: the player pressed the "express protein" key. Carries no data, so there is nothing to forge. */
public record ActivatePayload() implements CustomPacketPayload {
    public static final Type<ActivatePayload> TYPE = new Type<>(GeneticEngineering.id("activate"));
    public static final StreamCodec<ByteBuf, ActivatePayload> STREAM_CODEC = StreamCodec.unit(new ActivatePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    static void handle(ActivatePayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) GenomeEvents.activate(player);
    }
}

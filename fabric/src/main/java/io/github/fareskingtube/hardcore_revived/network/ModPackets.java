package io.github.fareskingtube.hardcore_revived.network;

import io.github.fareskingtube.hardcore_revived.Constants;
import io.github.fareskingtube.hardcore_revived.network.packet.DeadPlayersPayloadS2C;
import io.github.fareskingtube.hardcore_revived.network.packet.PlayerSelectionPayloadC2S;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class ModPackets {
    // Payload types
    private static void registerPayloadTypes() {
        PayloadTypeRegistry.playC2S().register(PlayerSelectionPayloadC2S.ID, PlayerSelectionPayloadC2S.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(DeadPlayersPayloadS2C.ID, DeadPlayersPayloadS2C.STREAM_CODEC);
    }

    // Payload from client to server (S2C) -> Serve to Client
    private static void registerServerBound() {
        ServerPlayNetworking.registerGlobalReceiver(PlayerSelectionPayloadC2S.ID, (payloadC2S, context) -> {
            ServerPlayer player = context.player();
            MinecraftServer server = context.server();
            ServerBoundPackets.handlePlayerSelectionPayload(payloadC2S, player, server);
        });
    }

    // Payload from server to client (C2S) -> Client to Server
    private static void registerClientBound() {
        ClientPlayNetworking.registerGlobalReceiver(DeadPlayersPayloadS2C.ID, (payloadS2C, context) -> {
            LocalPlayer player = context.player();
            ClientBoundPackets.handleDeadPlayersPayload(payloadS2C, player);
        });
    }

    public static void registerPackets() {
        Constants.LOG.info("Registering ServerBound Packets for " + Constants.MOD_ID);
        registerPayloadTypes();
        registerServerBound();
    }

    public static void registerClientPackets() {
        Constants.LOG.info("Registering ClientBound Packets for " + Constants.MOD_ID);
        registerClientBound();
    }
}

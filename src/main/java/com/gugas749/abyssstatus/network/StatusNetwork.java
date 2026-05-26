package com.gugas749.abyssstatus.network;

import com.gugas749.abyssstatus.client.ClientStatusHandler;
import com.gugas749.abyssstatus.data.RpStatus;
import com.gugas749.abyssstatus.data.StatusManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.*;

public class StatusNetwork {

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(StatusNetwork::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("abyssstatus");

        registrar.playToClient(
                SyncStatusPacket.TYPE,
                SyncStatusPacket.CODEC,
                (packet, context) -> {
                    // Handle on client
                    context.enqueueWork(() -> ClientStatusHandler.handleSync(packet));
                }
        );
    }

    /**
     * Sends full sync data to a specific player.
     */
    public static void sendSyncToPlayer(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        Map<UUID, RpStatus> statuses = new HashMap<>();
        Map<UUID, Boolean> visibility = new HashMap<>();

        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            UUID uuid = p.getUUID();
            statuses.put(uuid, StatusManager.getStatus(uuid));
            visibility.put(uuid, StatusManager.getPlayerVisibility(uuid));
        }

        Set<UUID> opPlayers = new HashSet<>();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (server.getPlayerList().isOp(p.getGameProfile())) {
                opPlayers.add(p.getUUID());
            }
        }

        SyncStatusPacket packet = new SyncStatusPacket(
                statuses,
                visibility,
                StatusManager.isServerVisibilityEnabled(),
                opPlayers
        );

        PacketDistributor.sendToPlayer(player, packet);
    }

    /**
     * Broadcasts a single status change to all online players.
     */
    public static void broadcastStatusUpdate(MinecraftServer server, ServerPlayer changed, RpStatus status) {
        Map<UUID, RpStatus> statuses = new HashMap<>();
        Map<UUID, Boolean> visibility = new HashMap<>();

        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            UUID uuid = p.getUUID();
            statuses.put(uuid, StatusManager.getStatus(uuid));
            visibility.put(uuid, StatusManager.getPlayerVisibility(uuid));
        }

        Set<UUID> opPlayers = new HashSet<>();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (server.getPlayerList().isOp(p.getGameProfile())) {
                opPlayers.add(p.getUUID());
            }
        }

        SyncStatusPacket packet = new SyncStatusPacket(
                statuses,
                visibility,
                StatusManager.isServerVisibilityEnabled(),
                opPlayers
        );

        PacketDistributor.sendToAllPlayers(packet);
    }
}

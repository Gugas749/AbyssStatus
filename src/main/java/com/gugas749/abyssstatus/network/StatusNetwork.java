package com.gugas749.abyssstatus.network;

import com.gugas749.abyssstatus.client.ClientStatusHandler;
import com.gugas749.abyssstatus.data.StatusManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class StatusNetwork {

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(StatusNetwork::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("abyssstatus");

        registrar.playToClient(
                SyncClientDataPacket.TYPE,
                SyncClientDataPacket.CODEC,
                (packet, context) -> context.enqueueWork(() ->
                        ClientStatusHandler.handleSync(packet))
        );
    }

    public static void syncToPlayer(ServerPlayer player) {
        boolean isOp = player.getServer().getPlayerList().isOp(player.getGameProfile());
        boolean nametagVisible = StatusManager.getOpNametagVisible(player.getUUID());
        PacketDistributor.sendToPlayer(player, new SyncClientDataPacket(isOp, nametagVisible));
    }

    public static void refreshAllTabListNames(MinecraftServer server) {
        if (server == null) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.refreshTabListName();
        }
    }
}

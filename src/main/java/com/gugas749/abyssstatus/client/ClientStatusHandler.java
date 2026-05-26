package com.gugas749.abyssstatus.client;

import com.gugas749.abyssstatus.data.RpStatus;
import com.gugas749.abyssstatus.network.SyncStatusPacket;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Client-side store of all players' statuses.
 * Used by the nametag renderer to decide what (if anything) to show.
 */
public class ClientStatusHandler {

    private static final Map<UUID, RpStatus> clientStatuses = new HashMap<>();
    private static final Map<UUID, Boolean> clientPlayerVisibility = new HashMap<>();
    private static boolean serverVisibility = true;

    public static void handleSync(SyncStatusPacket packet) {
        clientStatuses.clear();
        clientStatuses.putAll(packet.statuses());

        clientPlayerVisibility.clear();
        clientPlayerVisibility.putAll(packet.playerVisibility());

        serverVisibility = packet.serverVisibility();
    }

    public static RpStatus getStatus(UUID uuid) {
        return clientStatuses.getOrDefault(uuid, RpStatus.ON_RP);
    }

    /**
     * Whether the LOCAL player wants to see tags AND the server allows it.
     */
    public static boolean shouldShowTags(UUID localPlayerUUID) {
        if (!serverVisibility) return false;
        return clientPlayerVisibility.getOrDefault(localPlayerUUID, true);
    }

    public static boolean isServerVisibilityEnabled() {
        return serverVisibility;
    }
}

package com.gugas749.abyssstatus.client;

import com.gugas749.abyssstatus.data.RpStatus;
import com.gugas749.abyssstatus.network.SyncStatusPacket;

import java.util.*;

public class ClientStatusHandler {

    private static final Map<UUID, RpStatus> clientStatuses = new HashMap<>();
    private static final Map<UUID, Boolean> clientPlayerVisibility = new HashMap<>();
    private static boolean serverVisibility = true;
    private static final Set<UUID> opPlayers = new HashSet<>();

    public static void handleSync(SyncStatusPacket packet) {
        clientStatuses.clear();
        clientStatuses.putAll(packet.statuses());

        clientPlayerVisibility.clear();
        clientPlayerVisibility.putAll(packet.playerVisibility());

        serverVisibility = packet.serverVisibility();

        opPlayers.clear();
        opPlayers.addAll(packet.opPlayers());
    }

    public static RpStatus getStatus(UUID uuid) {
        return clientStatuses.getOrDefault(uuid, RpStatus.ON_RP);
    }

    /**
     * Whether the LOCAL player wants to see tags AND the server allows it.
     */
    public static boolean shouldShowTags(UUID localPlayerUUID) {
        boolean isOp = opPlayers.contains(localPlayerUUID);
        if (isOp) {
            return clientPlayerVisibility.getOrDefault(localPlayerUUID, true);
        }
        if (!serverVisibility) return false;
        return clientPlayerVisibility.getOrDefault(localPlayerUUID, true);
    }

    public static boolean isServerVisibilityEnabled() {
        return serverVisibility;
    }

    public static boolean isOp(UUID uuid) {
        return opPlayers.contains(uuid);
    }
}

package com.gugas749.abyssstatus.client;

import com.gugas749.abyssstatus.network.SyncClientDataPacket;

public class ClientStatusHandler {

    private static boolean isOp = false;
    private static boolean nametagVisible = false;

    public static void handleSync(SyncClientDataPacket packet) {
        isOp = packet.isOp();
        nametagVisible = packet.nametagVisible();
    }

    public static boolean isOp() {
        return isOp;
    }

    public static boolean shouldShowNametags() {
        return isOp && nametagVisible;
    }
}

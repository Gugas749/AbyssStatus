package com.gugas749.abyssstatus.network;

import com.gugas749.abyssstatus.data.RpStatus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.*;

public record SyncStatusPacket(
        Map<UUID, RpStatus> statuses,
        Map<UUID, Boolean> playerVisibility,
        boolean serverVisibility,
        Set<UUID> opPlayers
) implements CustomPacketPayload {

    public static final Type<SyncStatusPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("abyssstatus", "sync_status"));

    public static final StreamCodec<FriendlyByteBuf, SyncStatusPacket> CODEC =
            StreamCodec.of(SyncStatusPacket::encode, SyncStatusPacket::decode);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static void encode(FriendlyByteBuf buf, SyncStatusPacket packet) {
        // Write statuses
        buf.writeInt(packet.statuses.size());
        for (Map.Entry<UUID, RpStatus> entry : packet.statuses.entrySet()) {
            buf.writeUUID(entry.getKey());
            buf.writeEnum(entry.getValue());
        }
        // Write player visibility
        buf.writeInt(packet.playerVisibility.size());
        for (Map.Entry<UUID, Boolean> entry : packet.playerVisibility.entrySet()) {
            buf.writeUUID(entry.getKey());
            buf.writeBoolean(entry.getValue());
        }
        // Write server visibility
        buf.writeBoolean(packet.serverVisibility);
        // Write op players
        buf.writeInt(packet.opPlayers().size());
        for (UUID uuid : packet.opPlayers()) {
            buf.writeUUID(uuid);
        }
    }

    private static SyncStatusPacket decode(FriendlyByteBuf buf) {
        int statusCount = buf.readInt();
        Map<UUID, RpStatus> statuses = new HashMap<>();
        for (int i = 0; i < statusCount; i++) {
            UUID uuid = buf.readUUID();
            RpStatus status = buf.readEnum(RpStatus.class);
            statuses.put(uuid, status);
        }

        int visCount = buf.readInt();
        Map<UUID, Boolean> visibility = new HashMap<>();
        for (int i = 0; i < visCount; i++) {
            UUID uuid = buf.readUUID();
            boolean vis = buf.readBoolean();
            visibility.put(uuid, vis);
        }

        boolean serverVis = buf.readBoolean();

        int opCount = buf.readInt();
        Set<UUID> opPlayers = new HashSet<>();
        for (int i = 0; i < opCount; i++) {
            opPlayers.add(buf.readUUID());
        }
        return new SyncStatusPacket(statuses, visibility, serverVis, opPlayers);
    }
}

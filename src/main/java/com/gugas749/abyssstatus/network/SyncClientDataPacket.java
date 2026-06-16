package com.gugas749.abyssstatus.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncClientDataPacket(
        boolean isOp,
        boolean nametagVisible
) implements CustomPacketPayload {

    public static final Type<SyncClientDataPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("abyssstatus", "sync_client_data"));

    public static final StreamCodec<FriendlyByteBuf, SyncClientDataPacket> CODEC =
            StreamCodec.of(SyncClientDataPacket::encode, SyncClientDataPacket::decode);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static void encode(FriendlyByteBuf buf, SyncClientDataPacket packet) {
        buf.writeBoolean(packet.isOp);
        buf.writeBoolean(packet.nametagVisible);
    }

    private static SyncClientDataPacket decode(FriendlyByteBuf buf) {
        return new SyncClientDataPacket(buf.readBoolean(), buf.readBoolean());
    }
}

package com.gugas749.abyssstatus.event;

import com.gugas749.abyssstatus.data.RpStatus;
import com.gugas749.abyssstatus.data.StatusManager;
import com.gugas749.abyssstatus.network.StatusNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerEventHandler {

    // AFK detection
    private static final Map<UUID, Vec3> lastPositions = new HashMap<>();
    private static final Map<UUID, Long> stillSinceTick = new HashMap<>();
    private static final long AFK_TICKS = 20L * 60 * 5; // 5 minutes

    @SubscribeEvent
    public void onTabListName(PlayerEvent.TabListNameFormat event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        RpStatus status = StatusManager.getStatus(player.getUUID());
        event.setDisplayName(status.buildNameTag(player.getGameProfile().getName()));
    }

    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // Ensure default status exists
        StatusManager.getStatus(player.getUUID());
        // Refresh tab list for everyone so the new player's tag shows
        StatusNetwork.refreshAllTabListNames(player.getServer());
        // Sync OP/nametag state to this player's client
        StatusNetwork.syncToPlayer(player);
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        UUID uuid = player.getUUID();
        lastPositions.remove(uuid);
        stillSinceTick.remove(uuid);
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer() == null) return;
        long currentTick = event.getServer().getTickCount();

        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            UUID uuid = player.getUUID();
            Vec3 currentPos = player.position();
            Vec3 lastPos = lastPositions.get(uuid);

            if (lastPos != null && currentPos.distanceToSqr(lastPos) < 0.0001) {
                // Player hasn't moved
                stillSinceTick.putIfAbsent(uuid, currentTick);
                long stillFor = currentTick - stillSinceTick.get(uuid);

                if (stillFor >= AFK_TICKS && StatusManager.getStatus(uuid) != RpStatus.AFK) {
                    StatusManager.setStatusWithPrevious(uuid, RpStatus.AFK);
                    StatusNetwork.refreshAllTabListNames(event.getServer());
                }
            } else {
                // Player moved
                lastPositions.put(uuid, currentPos);
                stillSinceTick.put(uuid, currentTick);

                if (StatusManager.getStatus(uuid) == RpStatus.AFK) {
                    StatusManager.setStatus(uuid, StatusManager.getPreviousStatus(uuid));
                    StatusNetwork.refreshAllTabListNames(event.getServer());
                }
            }
        }
    }
}

package com.gugas749.abyssstatus.event;

import com.gugas749.abyssstatus.data.RpStatus;
import com.gugas749.abyssstatus.data.StatusManager;
import com.gugas749.abyssstatus.network.StatusNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class PlayerEventHandler {

    private static int tickCounter = 0;
    private static final int SYNC_INTERVAL = 40; // sync every 2 seconds

    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        // Ensure player has a default status
        RpStatus current = StatusManager.getStatus(player.getUUID());

        // Update this player's nametag
        updateNameTag(player);

        // Sync all statuses to the newly joined player
        syncAllStatusesToPlayer(player);
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // Persist is handled automatically via StatusManager.save() on each change
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        tickCounter++;
        if (tickCounter >= SYNC_INTERVAL) {
            tickCounter = 0;
            // Periodically sync status data to all clients
            if (event.getServer() != null) {
                for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
                    syncAllStatusesToPlayer(player);
                }
            }
        }
    }

    /**
     * Updates the display name (nametag) of the given player for ALL observers.
     */
    public static void updateNameTag(ServerPlayer player) {
        broadcastStatusUpdate(player, StatusManager.getStatus(player.getUUID()));
    }

    /**
     * Uses scoreboard teams to inject the colored prefix into the player nametag.
     * Each status maps to its own team so the prefix color works correctly.
     */
    private static void updateTeamForPlayer(ServerPlayer player, RpStatus status) {
        var scoreboard = player.getServer().getScoreboard();
        String teamName = "abs_" + status.name().toLowerCase();

        // Ensure the team exists
        var team = scoreboard.getPlayerTeam(teamName);
        if (team == null) {
            team = scoreboard.addPlayerTeam(teamName);
            team.setColor(status.getColor());
            team.setPlayerPrefix(
                Component.literal("[" + status.getDisplayName() + "] ").withStyle(status.getColor())
            );
        }

        // Remove player from any existing AbyssStatus team
        var currentTeam = scoreboard.getPlayersTeam(player.getScoreboardName());
        if (currentTeam != null && currentTeam.getName().startsWith("abs_")) {
            scoreboard.removePlayerFromTeam(player.getScoreboardName(), currentTeam);
        }

        // Add to new team
        scoreboard.addPlayerToTeam(player.getScoreboardName(), team);
    }

    /**
     * Refreshes all nametags for a specific viewer (used when they toggle visibility).
     */
    public static void refreshAllNameTagsForPlayer(ServerPlayer viewer) {
        // Send a full sync to this player so client-side rendering updates
        syncAllStatusesToPlayer(viewer);
    }

    /**
     * Sends all current statuses + visibility settings to a specific player.
     */
    private static void syncAllStatusesToPlayer(ServerPlayer player) {
        StatusNetwork.sendSyncToPlayer(player);
    }

    /**
     * Broadcasts a single player's status update to all online players.
     */
    private static void broadcastStatusUpdate(ServerPlayer changed, RpStatus status) {
        if (changed.getServer() == null) return;
        StatusNetwork.broadcastStatusUpdate(changed.getServer(), changed, status);
    }
}

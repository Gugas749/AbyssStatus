package com.gugas749.abyssstatus.data;

import com.gugas749.abyssstatus.Abyssstatus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class StatusManager {

    // Player UUID -> their RP status
    private static final Map<UUID, RpStatus> playerStatuses = new HashMap<>();

    // Player UUID -> whether THEY want to see tags (client preference, stored server-side)
    private static final Map<UUID, Boolean> playerVisibility = new HashMap<>();

    // Server-wide visibility flag (OP controlled)
    private static boolean serverVisibilityEnabled = true;

    private static File dataFile;

    // -------------------------
    // Status
    // -------------------------

    public static RpStatus getStatus(UUID uuid) {
        return playerStatuses.getOrDefault(uuid, RpStatus.ON_RP);
    }

    public static void setStatus(UUID uuid, RpStatus status) {
        playerStatuses.put(uuid, status);
        save();
    }

    // -------------------------
    // Player visibility
    // -------------------------

    public static boolean getPlayerVisibility(UUID uuid) {
        return playerVisibility.getOrDefault(uuid, true);
    }

    public static void togglePlayerVisibility(UUID uuid) {
        boolean current = getPlayerVisibility(uuid);
        playerVisibility.put(uuid, !current);
        save();
    }

    public static void setPlayerVisibility(UUID uuid, boolean visible) {
        playerVisibility.put(uuid, visible);
        save();
    }

    // -------------------------
    // Server-wide visibility
    // -------------------------

    public static boolean isServerVisibilityEnabled() {
        return serverVisibilityEnabled;
    }

    public static void setServerVisibility(boolean enabled) {
        serverVisibilityEnabled = enabled;
        save();
    }

    /**
     * Whether a given player should actually see tags.
     */
    public static boolean shouldPlayerSeeTags(UUID uuid, boolean isOp) {
        if (isOp) {
            // OP: own visibility preference always wins, ignores server toggle
            return getPlayerVisibility(uuid);
        }
        if (!serverVisibilityEnabled) return false;
        return getPlayerVisibility(uuid);
    }

    // -------------------------
    // Persistence
    // -------------------------

    public static void init(MinecraftServer server) {
        File worldDir = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).toFile();
        File dataDir = new File(worldDir, "abyssstatus");
        dataDir.mkdirs();
        dataFile = new File(dataDir, "status_data.dat");
        load();
    }

    public static void save() {
        if (dataFile == null) return;
        CompoundTag root = new CompoundTag();

        // Save statuses
        CompoundTag statuses = new CompoundTag();
        for (Map.Entry<UUID, RpStatus> entry : playerStatuses.entrySet()) {
            statuses.putString(entry.getKey().toString(), entry.getValue().name());
        }
        root.put("statuses", statuses);

        // Save player visibility
        CompoundTag visibility = new CompoundTag();
        for (Map.Entry<UUID, Boolean> entry : playerVisibility.entrySet()) {
            visibility.putBoolean(entry.getKey().toString(), entry.getValue());
        }
        root.put("visibility", visibility);

        // Save server visibility
        root.putBoolean("serverVisibility", serverVisibilityEnabled);

        try {
            NbtIo.writeCompressed(root, dataFile.toPath());
        } catch (IOException e) {
            Abyssstatus.LOGGER.error("Failed to save AbyssStatus data", e);
        }
    }

    public static void load() {
        if (dataFile == null || !dataFile.exists()) return;
        try {
            CompoundTag root = NbtIo.readCompressed(dataFile.toPath(), net.minecraft.nbt.NbtAccounter.unlimitedHeap());

            playerStatuses.clear();
            if (root.contains("statuses")) {
                CompoundTag statuses = root.getCompound("statuses");
                for (String key : statuses.getAllKeys()) {
                    try {
                        UUID uuid = UUID.fromString(key);
                        RpStatus status = RpStatus.valueOf(statuses.getString(key));
                        playerStatuses.put(uuid, status);
                    } catch (Exception ignored) {}
                }
            }

            playerVisibility.clear();
            if (root.contains("visibility")) {
                CompoundTag visibility = root.getCompound("visibility");
                for (String key : visibility.getAllKeys()) {
                    try {
                        UUID uuid = UUID.fromString(key);
                        playerVisibility.put(uuid, visibility.getBoolean(key));
                    } catch (Exception ignored) {}
                }
            }

            if (root.contains("serverVisibility")) {
                serverVisibilityEnabled = root.getBoolean("serverVisibility");
            }

        } catch (IOException e) {
            Abyssstatus.LOGGER.error("Failed to load AbyssStatus data", e);
        }
    }
}

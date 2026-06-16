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

    private static final Map<UUID, RpStatus> playerStatuses = new HashMap<>();
    private static final Map<UUID, RpStatus> previousStatuses = new HashMap<>();
    private static final Map<UUID, Boolean> opNametagVisible = new HashMap<>();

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

    public static void setStatusWithPrevious(UUID uuid, RpStatus newStatus) {
        if (getStatus(uuid) != RpStatus.AFK) {
            previousStatuses.put(uuid, getStatus(uuid));
        }
        playerStatuses.put(uuid, newStatus);
        save();
    }

    public static RpStatus getPreviousStatus(UUID uuid) {
        return previousStatuses.getOrDefault(uuid, RpStatus.ON_RP);
    }

    // -------------------------
    // OP nametag visibility
    // -------------------------

    public static boolean getOpNametagVisible(UUID uuid) {
        return opNametagVisible.getOrDefault(uuid, false); // off by default
    }

    public static void toggleOpNametagVisible(UUID uuid) {
        opNametagVisible.put(uuid, !getOpNametagVisible(uuid));
        save();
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

        CompoundTag statuses = new CompoundTag();
        for (Map.Entry<UUID, RpStatus> entry : playerStatuses.entrySet()) {
            statuses.putString(entry.getKey().toString(), entry.getValue().name());
        }
        root.put("statuses", statuses);

        CompoundTag previous = new CompoundTag();
        for (Map.Entry<UUID, RpStatus> entry : previousStatuses.entrySet()) {
            previous.putString(entry.getKey().toString(), entry.getValue().name());
        }
        root.put("previousStatuses", previous);

        CompoundTag nametags = new CompoundTag();
        for (Map.Entry<UUID, Boolean> entry : opNametagVisible.entrySet()) {
            nametags.putBoolean(entry.getKey().toString(), entry.getValue());
        }
        root.put("opNametags", nametags);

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
                        playerStatuses.put(UUID.fromString(key), RpStatus.valueOf(statuses.getString(key)));
                    } catch (Exception ignored) {}
                }
            }

            previousStatuses.clear();
            if (root.contains("previousStatuses")) {
                CompoundTag previous = root.getCompound("previousStatuses");
                for (String key : previous.getAllKeys()) {
                    try {
                        previousStatuses.put(UUID.fromString(key), RpStatus.valueOf(previous.getString(key)));
                    } catch (Exception ignored) {}
                }
            }

            opNametagVisible.clear();
            if (root.contains("opNametags")) {
                CompoundTag nametags = root.getCompound("opNametags");
                for (String key : nametags.getAllKeys()) {
                    try {
                        opNametagVisible.put(UUID.fromString(key), nametags.getBoolean(key));
                    } catch (Exception ignored) {}
                }
            }

        } catch (IOException e) {
            Abyssstatus.LOGGER.error("Failed to load AbyssStatus data", e);
        }
    }
}

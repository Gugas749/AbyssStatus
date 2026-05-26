package com.gugas749.abyssstatus.data;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public enum RpStatus {

    ON_RP("ON RP", ChatFormatting.BLUE),
    OFF_RP("OFF RP", ChatFormatting.RED),
    AFK("AFK", ChatFormatting.GRAY);

    private final String displayName;
    private final ChatFormatting color;

    RpStatus(String displayName, ChatFormatting color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public ChatFormatting getColor() {
        return color;
    }

    /**
     * Returns the colored [TAG] prefix component.
     */
    public MutableComponent getTagComponent() {
        return Component.literal("[" + displayName + "]").withStyle(color);
    }

    /**
     * Builds the full nametag: [TAG] PlayerName
     */
    public MutableComponent buildNameTag(String playerName) {
        return getTagComponent()
                .append(Component.literal(" "))
                .append(Component.literal(playerName).withStyle(ChatFormatting.WHITE));
    }
}

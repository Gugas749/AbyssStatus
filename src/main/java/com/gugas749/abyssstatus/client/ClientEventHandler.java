package com.gugas749.abyssstatus.client;

import com.gugas749.abyssstatus.data.RpStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;

import java.util.UUID;

@OnlyIn(Dist.CLIENT)
public class ClientEventHandler {

    @SubscribeEvent
    public void onRenderNameTag(RenderNameTagEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer localPlayer = mc.player;
        if (localPlayer == null) return;

        UUID localUUID = localPlayer.getUUID();

        boolean localIsOp = ClientStatusHandler.isOp(localUUID);

        if (!ClientStatusHandler.shouldShowTags(localUUID)) {
            event.setCanRender(TriState.FALSE);
            return;
        }

        UUID targetUUID = player.getUUID();
        RpStatus status = ClientStatusHandler.getStatus(targetUUID);

        // OPs see [TAG] PlayerName, regular players see [TAG] only
        if (localIsOp) {
            event.setContent(status.buildNameTag(player.getGameProfile().getName()));
        } else {
            event.setContent(status.getTagComponent());
        }

        event.setCanRender(TriState.TRUE);
    }
}
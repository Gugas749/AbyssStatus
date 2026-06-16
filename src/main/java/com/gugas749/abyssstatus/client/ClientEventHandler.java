package com.gugas749.abyssstatus.client;

import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;

@OnlyIn(Dist.CLIENT)
public class ClientEventHandler {

    @SubscribeEvent
    public void onRenderNameTag(RenderNameTagEvent event) {
        if (!(event.getEntity() instanceof Player)) return;

        if (!ClientStatusHandler.shouldShowNametags()) {
            // Hide nametag for everyone — normal players always, OPs when toggled off
            event.setCanRender(TriState.FALSE);
        }
        // If OP has nametags on, do nothing — vanilla name renders normally
    }
}

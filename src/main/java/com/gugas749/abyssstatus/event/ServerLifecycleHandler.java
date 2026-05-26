package com.gugas749.abyssstatus.event;

import com.gugas749.abyssstatus.data.StatusManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import com.gugas749.abyssstatus.Abyssstatus;

@EventBusSubscriber(modid = Abyssstatus.MODID)
public class ServerLifecycleHandler {

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        StatusManager.init(event.getServer());
        Abyssstatus.LOGGER.info("AbyssStatus data loaded.");
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        StatusManager.save();
        Abyssstatus.LOGGER.info("AbyssStatus data saved.");
    }
}

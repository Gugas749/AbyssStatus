package com.gugas749.abyssstatus.client;

import com.gugas749.abyssstatus.Abyssstatus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Abyssstatus.MODID, dist = Dist.CLIENT)
public class AbyssStatusClient {

    public AbyssStatusClient(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.register(new ClientEventHandler());
    }
}

package com.gugas749.abyssstatus;

import com.gugas749.abyssstatus.command.NametagCommand;
import com.gugas749.abyssstatus.command.StatusCommand;
import com.gugas749.abyssstatus.event.PlayerEventHandler;
import com.gugas749.abyssstatus.network.StatusNetwork;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.slf4j.Logger;

@Mod(Abyssstatus.MODID)
public class Abyssstatus {
    public static final String MODID = "abyssstatus";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Abyssstatus(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.register(new PlayerEventHandler());
        StatusNetwork.register(modEventBus);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("[AbyssStatus] initialized.");
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        StatusCommand.register(event.getDispatcher());
        NametagCommand.register(event.getDispatcher());
    }
}

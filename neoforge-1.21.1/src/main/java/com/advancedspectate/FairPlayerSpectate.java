package com.advancedspectate;

import com.advancedspectate.config.SpectateConfig;
import com.advancedspectate.network.Networking;
import com.advancedspectate.server.ServerEvents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;

@Mod(FairPlayerSpectate.MOD_ID)
public final class FairPlayerSpectate {
    public static final String MOD_ID = "advancedspectate";

    public FairPlayerSpectate(IEventBus modEventBus, ModContainer modContainer) {
        SpectateConfig.load(FMLPaths.CONFIGDIR.get());
        modEventBus.addListener(Networking::registerPayloads);
        NeoForge.EVENT_BUS.addListener(ServerEvents::registerCommands);
        NeoForge.EVENT_BUS.addListener(ServerEvents::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(ServerEvents::onPlayerLoggedOut);
    }
}

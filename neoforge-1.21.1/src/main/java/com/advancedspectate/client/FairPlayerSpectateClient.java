package com.advancedspectate.client;

import com.advancedspectate.FairPlayerSpectate;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = FairPlayerSpectate.MOD_ID, dist = Dist.CLIENT)
public final class FairPlayerSpectateClient {
    public FairPlayerSpectateClient(IEventBus modEventBus) {
        modEventBus.addListener(ClientEvents::registerKeyMappings);
        NeoForge.EVENT_BUS.addListener(ClientEvents::onClientTick);
        NeoForge.EVENT_BUS.addListener(ClientEvents::onClientLogout);
    }
}

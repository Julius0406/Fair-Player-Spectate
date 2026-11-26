package com.advancedspectate;

import com.advancedspectate.config.SpectateConfig;
import com.advancedspectate.network.PrivacyStatusPayload;
import com.advancedspectate.network.PrivacySyncPayload;
import com.advancedspectate.privacy.PrivacyManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class FairPlayerSpectate implements ModInitializer {
    public static final String MOD_ID = "advancedspectate";

    @Override
    public void onInitialize() {
        SpectateConfig.load(FabricLoader.getInstance().getConfigDir());
        PayloadTypeRegistry.clientboundPlay().register(PrivacyStatusPayload.TYPE, PrivacyStatusPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PrivacySyncPayload.TYPE, PrivacySyncPayload.CODEC);
        PrivacyManager.register();
    }
}

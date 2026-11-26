package com.advancedspectate.client;

import com.advancedspectate.FairPlayerSpectate;
import com.advancedspectate.network.PrivacyStatusPayload;
import com.advancedspectate.network.PrivacySyncPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class FairPlayerSpectateClient implements ClientModInitializer {
    private static KeyMapping toggleSpectate;
    private static KeyMapping nextPlayer;
    private static KeyMapping previousPlayer;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(FairPlayerSpectate.MOD_ID, "spectate")
        );
        toggleSpectate = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.advancedspectate.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_F7, category
        ));
        nextPlayer = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.advancedspectate.next", InputConstants.Type.KEYBOARD, InputConstants.KEY_RIGHT, category
        ));
        previousPlayer = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.advancedspectate.previous", InputConstants.Type.KEYBOARD, InputConstants.KEY_LEFT, category
        ));

        ClientPlayNetworking.registerGlobalReceiver(PrivacyStatusPayload.TYPE, (payload, context) ->
                SpectateManager.get().applyPrivacyUpdate(payload.playerId(), payload.isPrivate()));
        ClientPlayNetworking.registerGlobalReceiver(PrivacySyncPayload.TYPE, (payload, context) ->
                SpectateManager.get().replacePrivacySet(payload.privatePlayers()));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleSpectate.consumeClick()) {
                SpectateManager.get().toggleSpectate();
            }
            while (nextPlayer.consumeClick()) {
                SpectateManager.get().nextPlayer();
            }
            while (previousPlayer.consumeClick()) {
                SpectateManager.get().previousPlayer();
            }
            SpectateManager.get().clientTick();
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                SpectateManager.get().resetForDisconnect());
    }
}

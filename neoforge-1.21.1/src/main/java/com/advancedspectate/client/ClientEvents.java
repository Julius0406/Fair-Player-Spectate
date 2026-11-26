package com.advancedspectate.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class ClientEvents {
    private static final KeyMapping TOGGLE = new KeyMapping(
            "key.advancedspectate.toggle", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F7, "key.categories.advancedspectate"
    );
    private static final KeyMapping NEXT = new KeyMapping(
            "key.advancedspectate.next", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT, "key.categories.advancedspectate"
    );
    private static final KeyMapping PREVIOUS = new KeyMapping(
            "key.advancedspectate.previous", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT, "key.categories.advancedspectate"
    );

    private ClientEvents() {}

    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE);
        event.register(NEXT);
        event.register(PREVIOUS);
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        while (TOGGLE.consumeClick()) SpectateManager.get().toggleSpectate();
        while (NEXT.consumeClick()) SpectateManager.get().nextPlayer();
        while (PREVIOUS.consumeClick()) SpectateManager.get().previousPlayer();
        SpectateManager.get().clientTick();
    }

    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        SpectateManager.get().resetForDisconnect();
    }
}

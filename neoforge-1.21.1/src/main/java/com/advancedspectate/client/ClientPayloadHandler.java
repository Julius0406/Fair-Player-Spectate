package com.advancedspectate.client;

import com.advancedspectate.network.PrivacyStatusPayload;
import com.advancedspectate.network.PrivacySyncPayload;

public final class ClientPayloadHandler {
    private ClientPayloadHandler() {}

    public static void apply(PrivacyStatusPayload payload) {
        SpectateManager.get().applyPrivacyUpdate(payload.playerId(), payload.isPrivate());
    }

    public static void apply(PrivacySyncPayload payload) {
        SpectateManager.get().replacePrivacySet(payload.privatePlayers());
    }
}

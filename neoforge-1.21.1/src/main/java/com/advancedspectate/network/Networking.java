package com.advancedspectate.network;

import com.advancedspectate.client.ClientPayloadHandler;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class Networking {
    private Networking() {}

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        if (FMLEnvironment.dist == Dist.CLIENT) {
            registrar.playToClient(PrivacyStatusPayload.TYPE, PrivacyStatusPayload.CODEC,
                    (payload, context) -> ClientPayloadHandler.apply(payload));
            registrar.playToClient(PrivacySyncPayload.TYPE, PrivacySyncPayload.CODEC,
                    (payload, context) -> ClientPayloadHandler.apply(payload));
        } else {
            registrar.playToClient(PrivacyStatusPayload.TYPE, PrivacyStatusPayload.CODEC, (payload, context) -> {});
            registrar.playToClient(PrivacySyncPayload.TYPE, PrivacySyncPayload.CODEC, (payload, context) -> {});
        }
    }
}

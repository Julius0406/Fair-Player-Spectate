package com.advancedspectate.server;

import com.advancedspectate.network.PrivacyStatusPayload;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PrivacyManager {
    private static final Set<UUID> PRIVATE_PLAYERS = ConcurrentHashMap.newKeySet();

    private PrivacyManager() {}

    public static Set<UUID> snapshot() {
        return Set.copyOf(PRIVATE_PLAYERS);
    }

    public static boolean setPrivacy(UUID playerId, boolean enabled) {
        boolean changed = enabled ? PRIVATE_PLAYERS.add(playerId) : PRIVATE_PLAYERS.remove(playerId);
        if (changed) {
            PacketDistributor.sendToAllPlayers(new PrivacyStatusPayload(playerId, enabled));
        }
        return changed;
    }

    public static boolean remove(UUID playerId) {
        return PRIVATE_PLAYERS.remove(playerId);
    }
}

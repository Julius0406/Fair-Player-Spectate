package com.advancedspectate.client;

import com.advancedspectate.config.SpectateConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class SpectateManager {
    private static final SpectateManager INSTANCE = new SpectateManager();

    private final Set<UUID> privatePlayers = new HashSet<>();
    private final List<UUID> candidates = new ArrayList<>();
    private boolean spectating;
    private int currentIndex = -1;
    private UUID currentTarget;

    private SpectateManager() {}

    public static SpectateManager get() {
        return INSTANCE;
    }

    public void toggleSpectate() {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null) return;

        if (spectating) {
            stopSpectate(player, true);
        } else {
            startSpectate(player);
        }
    }

    public void nextPlayer() {
        if (!spectating) return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) moveToCandidate(player, 1);
    }

    public void previousPlayer() {
        if (!spectating) return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) moveToCandidate(player, -1);
    }

    public void clientTick() {
        if (!spectating) return;

        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null || client.level == null) return;

        refreshCandidates(player);
        if (currentTarget == null) {
            moveToCandidate(player, 1);
            return;
        }

        Player target = client.level.getPlayerByUUID(currentTarget);
        if (!isValidTarget(player, target)) {
            moveToCandidate(player, 1);
        } else if (client.getCameraEntity() != target) {
            client.setCameraEntity(target);
        }
    }

    public void applyPrivacyUpdate(UUID playerId, boolean isPrivate) {
        boolean currentTargetBecamePrivate = isPrivate && playerId.equals(currentTarget);
        if (isPrivate) privatePlayers.add(playerId);
        else privatePlayers.remove(playerId);

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        refreshCandidates(player);

        if (currentTargetBecamePrivate && spectating) {
            announcePrivate(player, playerId);
            moveToCandidate(player, 1);
        }
    }

    public void replacePrivacySet(Set<UUID> newPrivatePlayers) {
        UUID previousTarget = currentTarget;
        privatePlayers.clear();
        privatePlayers.addAll(newPrivatePlayers);

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        refreshCandidates(player);

        if (spectating && previousTarget != null && privatePlayers.contains(previousTarget)) {
            announcePrivate(player, previousTarget);
            moveToCandidate(player, 1);
        }
    }

    public void resetForDisconnect() {
        spectating = false;
        currentTarget = null;
        currentIndex = -1;
        candidates.clear();
        privatePlayers.clear();
    }

    private void startSpectate(LocalPlayer player) {
        refreshCandidates(player);
        currentIndex = -1;

        if (candidates.isEmpty()) {
            UUID privatePlayer = firstPrivatePlayer(player);
            if (privatePlayer != null) announcePrivate(player, privatePlayer);
            else announce(player, "No players available to spectate");
            spectating = false;
            return;
        }

        spectating = true;
        moveToCandidate(player, 1);
    }

    private void stopSpectate(LocalPlayer player, boolean notify) {
        spectating = false;
        currentTarget = null;
        currentIndex = -1;
        candidates.clear();
        Minecraft.getInstance().setCameraEntity(player);
        if (notify) announce(player, "Stopped spectating");
    }

    private void moveToCandidate(LocalPlayer player, int direction) {
        if (candidates.isEmpty()) {
            stopSpectate(player, true);
            return;
        }

        int remaining = candidates.size();
        int index = currentIndex;
        while (remaining-- > 0 && !candidates.isEmpty()) {
            index = wrapIndex(index + direction, candidates.size());
            UUID targetId = candidates.get(index);
            if (setTarget(player, targetId, index)) return;
        }
        stopSpectate(player, true);
    }

    private boolean setTarget(LocalPlayer player, UUID targetId, int index) {
        Player target = player.level().getPlayerByUUID(targetId);
        if (!isValidTarget(player, target)) {
            candidates.remove(targetId);
            return false;
        }

        currentIndex = index;
        currentTarget = targetId;
        Minecraft.getInstance().setCameraEntity(target);
        announce(player, "Spectating: " + target.getName().getString());
        return true;
    }

    private void refreshCandidates(LocalPlayer player) {
        UUID previousTarget = currentTarget;
        candidates.clear();

        if (Minecraft.getInstance().level == null) return;
        double maxDistance = SpectateConfig.maxDistance();

        for (Player candidate : Minecraft.getInstance().level.players()) {
            UUID candidateId = candidate.getUUID();
            if (candidateId.equals(player.getUUID())) continue;
            if (privatePlayers.contains(candidateId)) continue;
            if (candidate.level() != player.level()) continue;
            if (maxDistance > 0.0 && player.distanceTo(candidate) > maxDistance) continue;
            candidates.add(candidateId);
        }

        if (previousTarget != null) {
            int index = candidates.indexOf(previousTarget);
            if (index >= 0) {
                currentIndex = index;
            } else {
                currentTarget = null;
                currentIndex = -1;
            }
        }
    }

    private boolean isValidTarget(LocalPlayer player, Player target) {
        if (target == null) return false;
        if (privatePlayers.contains(target.getUUID())) return false;
        if (target.level() != player.level()) return false;
        double maxDistance = SpectateConfig.maxDistance();
        return maxDistance <= 0.0 || player.distanceTo(target) <= maxDistance;
    }

    private UUID firstPrivatePlayer(LocalPlayer player) {
        for (Player candidate : player.level().players()) {
            UUID id = candidate.getUUID();
            if (!id.equals(player.getUUID()) && privatePlayers.contains(id)) return id;
        }
        return null;
    }

    private void announcePrivate(LocalPlayer player, UUID playerId) {
        Player target = player.level().getPlayerByUUID(playerId);
        String name = target == null ? null : target.getName().getString();
        announce(player, name == null ? "Player is private" : name + " is private");
    }

    private void announce(LocalPlayer player, String message) {
        player.displayClientMessage(Component.literal(message), true);
    }

    private int wrapIndex(int index, int size) {
        int result = index % size;
        return result < 0 ? result + size : result;
    }
}

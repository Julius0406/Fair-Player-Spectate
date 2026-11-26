package com.advancedspectate.privacy;

import com.advancedspectate.network.PrivacyStatusPayload;
import com.advancedspectate.network.PrivacySyncPayload;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PrivacyManager {
    private static final Set<UUID> PRIVATE_PLAYERS = ConcurrentHashMap.newKeySet();

    private PrivacyManager() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("privacy")
                        .then(Commands.literal("on").executes(context -> applyPrivacy(context, true)))
                        .then(Commands.literal("off").executes(context -> applyPrivacy(context, false)))));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            Set<UUID> snapshot = snapshot();
            if (!snapshot.isEmpty()) {
                ServerPlayNetworking.send(handler.getPlayer(), new PrivacySyncPayload(snapshot));
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID playerId = handler.getPlayer().getUUID();
            if (PRIVATE_PLAYERS.remove(playerId)) {
                broadcast(server, new PrivacyStatusPayload(playerId, false));
            }
        });
    }

    public static Set<UUID> snapshot() {
        return Set.copyOf(PRIVATE_PLAYERS);
    }

    private static int applyPrivacy(CommandContext<CommandSourceStack> context, boolean enabled)
            throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        boolean changed = enabled ? PRIVATE_PLAYERS.add(player.getUUID()) : PRIVATE_PLAYERS.remove(player.getUUID());
        if (changed) {
            broadcast(context.getSource().getServer(), new PrivacyStatusPayload(player.getUUID(), enabled));
        }
        context.getSource().sendSuccess(
                () -> Component.literal(enabled ? "Privacy enabled" : "Privacy disabled"), false
        );
        return changed ? Command.SINGLE_SUCCESS : 0;
    }

    private static void broadcast(MinecraftServer server, PrivacyStatusPayload payload) {
        for (ServerPlayer player : PlayerLookup.all(server)) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}

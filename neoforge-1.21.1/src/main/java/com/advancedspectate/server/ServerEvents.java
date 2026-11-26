package com.advancedspectate.server;

import com.advancedspectate.network.PrivacyStatusPayload;
import com.advancedspectate.network.PrivacySyncPayload;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ServerEvents {
    private ServerEvents() {}

    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("privacy")
                .then(Commands.literal("on").executes(context -> applyPrivacy(context, true)))
                .then(Commands.literal("off").executes(context -> applyPrivacy(context, false))));
    }

    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            var snapshot = PrivacyManager.snapshot();
            if (!snapshot.isEmpty()) {
                PacketDistributor.sendToPlayer(player, new PrivacySyncPayload(snapshot));
            }
        }
    }

    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && PrivacyManager.remove(player.getUUID())) {
            PacketDistributor.sendToAllPlayers(new PrivacyStatusPayload(player.getUUID(), false));
        }
    }

    private static int applyPrivacy(CommandContext<CommandSourceStack> context, boolean enabled)
            throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        boolean changed = PrivacyManager.setPrivacy(player.getUUID(), enabled);
        player.displayClientMessage(Component.literal(enabled ? "Privacy enabled" : "Privacy disabled"), true);
        return changed ? Command.SINGLE_SUCCESS : 0;
    }
}

package com.advancedspectate.network;

import com.advancedspectate.FairPlayerSpectate;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public record PrivacySyncPayload(Set<UUID> privatePlayers) implements CustomPacketPayload {
    private static final int MAX_PLAYERS = 10_000;

    public PrivacySyncPayload {
        privatePlayers = Set.copyOf(privatePlayers);
    }

    public static final Type<PrivacySyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(FairPlayerSpectate.MOD_ID, "privacy_sync"));

    public static final StreamCodec<ByteBuf, PrivacySyncPayload> CODEC = StreamCodec.of(
            PrivacySyncPayload::encode,
            PrivacySyncPayload::decode
    );

    private static void encode(ByteBuf buffer, PrivacySyncPayload payload) {
        buffer.writeInt(payload.privatePlayers().size());
        for (UUID id : payload.privatePlayers()) {
            buffer.writeLong(id.getMostSignificantBits());
            buffer.writeLong(id.getLeastSignificantBits());
        }
    }

    private static PrivacySyncPayload decode(ByteBuf buffer) {
        int count = buffer.readInt();
        if (count < 0 || count > MAX_PLAYERS) {
            throw new DecoderException("Invalid private-player count: " + count);
        }
        Set<UUID> players = new HashSet<>();
        for (int i = 0; i < count; i++) {
            players.add(new UUID(buffer.readLong(), buffer.readLong()));
        }
        return new PrivacySyncPayload(players);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

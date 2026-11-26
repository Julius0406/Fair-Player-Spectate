package com.advancedspectate.network;

import com.advancedspectate.FairPlayerSpectate;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record PrivacyStatusPayload(UUID playerId, boolean isPrivate) implements CustomPacketPayload {
    public static final Type<PrivacyStatusPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(FairPlayerSpectate.MOD_ID, "privacy_status"));

    public static final StreamCodec<ByteBuf, PrivacyStatusPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeLong(payload.playerId().getMostSignificantBits());
                buffer.writeLong(payload.playerId().getLeastSignificantBits());
                buffer.writeBoolean(payload.isPrivate());
            },
            buffer -> new PrivacyStatusPayload(
                    new UUID(buffer.readLong(), buffer.readLong()),
                    buffer.readBoolean()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

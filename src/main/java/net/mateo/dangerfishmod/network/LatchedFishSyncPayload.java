package net.mateo.dangerfishmod.network;

import io.netty.buffer.ByteBuf;
import net.mateo.dangerfishmod.DangerFishMod;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record LatchedFishSyncPayload(int playerId, int fishCount) implements CustomPacketPayload {

    public static final Type<LatchedFishSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(DangerFishMod.MOD_ID, "latched_fish_sync"));

    public static final StreamCodec<ByteBuf, LatchedFishSyncPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, LatchedFishSyncPayload::playerId,
                    ByteBufCodecs.INT, LatchedFishSyncPayload::fishCount,
                    LatchedFishSyncPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

package com.reelsedition.content.machine;

import com.reelsedition.ReelsEdition;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ReactorSoundPayload(BlockPos pos, boolean burning)
        implements CustomPacketPayload {

    public static final Type<ReactorSoundPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ReelsEdition.MOD_ID, "reactor_sound"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ReactorSoundPayload> CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    ReactorSoundPayload::pos,
                    net.minecraft.network.codec.ByteBufCodecs.BOOL,
                    ReactorSoundPayload::burning,
                    ReactorSoundPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

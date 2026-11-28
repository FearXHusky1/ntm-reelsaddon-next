package com.reelsedition.platform;

import com.reelsedition.client.ReelsClient;
import com.reelsedition.content.machine.ReactorSoundPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ReelsNetwork {

    private ReelsNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToClient(
                        ReactorSoundPayload.TYPE,
                        ReactorSoundPayload.CODEC,
                        ReelsClient::handle);
    }

    public static void sendReactorSound(
            ServerLevel level, ChunkPos pos, ReactorSoundPayload payload) {
        PacketDistributor.sendToPlayersTrackingChunk(level, pos, payload);
    }
}

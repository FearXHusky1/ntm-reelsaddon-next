package com.reelsedition.platform;

import com.reelsedition.client.ReelsClientRuntime;
import com.reelsedition.content.machine.ReactorSoundPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

public final class ReelsNetwork {

    private ReelsNetwork() {}

    public static void init() {
        PayloadTypeRegistry.clientboundPlay()
                .register(ReactorSoundPayload.TYPE, ReactorSoundPayload.CODEC);
    }

    public static void registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(
                ReactorSoundPayload.TYPE,
                (payload, context) ->
                        context.client()
                                .execute(
                                        () ->
                                                ReelsClientRuntime.reactorState(
                                                        payload.pos(), payload.burning())));
    }

    public static void sendReactorSound(
            ServerLevel level, ChunkPos pos, ReactorSoundPayload payload) {
        PlayerLookup.tracking(level, pos).forEach(player -> ServerPlayNetworking.send(player, payload));
    }
}

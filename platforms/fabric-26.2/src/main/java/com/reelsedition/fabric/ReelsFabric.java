package com.reelsedition.fabric;

import com.reelsedition.ReelsEdition;
import com.reelsedition.content.effects.PlayerMarks;
import com.reelsedition.platform.ReelsNetwork;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.world.InteractionResult;

public final class ReelsFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        ReelsNetwork.init();
        ReelsFabricBiomes.register();
        ServerTickEvents.END_LEVEL_TICK.register(ReelsEdition::levelTick);
        ServerTickEvents.END_SERVER_TICK.register(ReelsEdition::serverTick);
        ServerPlayerEvents.JOIN.register(ReelsEdition::playerJoined);
        ServerPlayerEvents.AFTER_RESPAWN.register(
                (oldPlayer, newPlayer, alive) -> ReelsEdition.playerRespawned(newPlayer));
        ServerMessageEvents.CHAT_MESSAGE.register(
                (message, player, bound) -> ReelsEdition.chat(player, message.signedContent()));
        UseItemCallback.EVENT.register(
                (player, level, hand) ->
                        PlayerMarks.onUseItemStart(player, player.getItemInHand(hand))
                                ? InteractionResult.CONSUME
                                : InteractionResult.PASS);
    }
}

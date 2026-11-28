package com.reelsedition;

import com.hbm.registration.Registrar;
import com.reelsedition.content.effects.PlayerMarks;
import com.reelsedition.platform.ReelsNetwork;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(ReelsEdition.MOD_ID)
public final class ReelsEditionNeoForge {

    public ReelsEditionNeoForge(IEventBus modBus) {
        Registrar.addon(ReelsEdition.MOD_ID, modBus, ReelsEdition::registerAll);
        modBus.addListener((RegisterPayloadHandlersEvent event) -> ReelsNetwork.register(event));
        wireGameEvents();
    }

    private static void wireGameEvents() {
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post event) -> {
            if (event.getLevel() instanceof ServerLevel level) ReelsEdition.levelTick(level);
        });
        NeoForge.EVENT_BUS.addListener(
                (ServerTickEvent.Post event) -> ReelsEdition.serverTick(event.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerChatEvent event) ->
                ReelsEdition.chat(event.getPlayer(), event.getRawText()));
        NeoForge.EVENT_BUS.addListener((LivingEntityUseItemEvent.Start event) -> {
            if (event.getEntity() instanceof Player player
                    && PlayerMarks.onUseItemStart(player, event.getItem())) {
                event.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) ReelsEdition.playerJoined(player);
            else PlayerMarks.keepMarksApplied(event.getEntity());
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player)
                ReelsEdition.playerRespawned(player);
        });
    }
}

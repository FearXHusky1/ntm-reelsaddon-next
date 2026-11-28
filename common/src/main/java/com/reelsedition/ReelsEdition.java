package com.reelsedition;

import com.hbm.registration.Addon;
import com.reelsedition.content.effects.PlayerMarks;
import com.reelsedition.content.effects.ReelsEffects;
import com.reelsedition.content.entity.ReelsEntities;
import com.reelsedition.content.norwood.NorwoodSmite;
import com.reelsedition.content.raid.RaidManager;

public final class ReelsEdition implements Addon {

    public static final String MOD_ID = "reelsedition";
    public static final org.slf4j.Logger LOGGER =
            org.slf4j.LoggerFactory.getLogger("ReelsEdition");

    public ReelsEdition() {}

    @Override
    public void register() {
        registerAll();
    }

    public static void registerAll() {
        PlayerMarks.init();
        ReelsSounds.register();
        ReelsEffects.register();
        ReelsItems.register();
        ReelsBlocks.register();
        ReelsFluids.register();
        ReelsMenus.register();
        ReelsEntities.register();
        ReelsCreativeTab.register();
    }

    public static void levelTick(net.minecraft.server.level.ServerLevel level) {
        RaidManager.tick(level);
    }

    public static void serverTick(net.minecraft.server.MinecraftServer server) {
        NorwoodSmite.tick();
        if (server.getTickCount() % 20 != 0) return;
        for (net.minecraft.server.level.ServerPlayer player :
                server.getPlayerList().getPlayers()) {
            PlayerMarks.keepMarksApplied(player);
        }
    }

    public static void playerJoined(net.minecraft.server.level.ServerPlayer player) {
        RaidManager.track(player);
        PlayerMarks.keepMarksApplied(player);
    }

    public static void playerRespawned(net.minecraft.server.level.ServerPlayer player) {
        PlayerMarks.keepMarksApplied(player);
    }

    public static void chat(net.minecraft.server.level.ServerPlayer player, String message) {
        NorwoodSmite.onChat(player, message);
    }
}

package com.reelsedition.content.raid;

import com.reelsedition.content.entity.ReelsEntities;
import com.reelsedition.content.entity.YnEntity;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

public final class RaidManager {

    private static @Nullable RaidManager active;

    private final ServerBossEvent bar =
            new ServerBossEvent(
                    java.util.UUID.randomUUID(),
                    Component.literal("Peaceful Protest"),
                    BossEvent.BossBarColor.RED,
                    BossEvent.BossBarOverlay.PROGRESS);
    private final List<UUID> raiders = new ArrayList<>();
    private final ServerLevel level;
    private final int initialSize;

    private RaidManager(ServerLevel level, int initialSize) {
        this.level = level;
        this.initialSize = initialSize;
    }

    public static void start(ServerLevel level, Player player) {
        if (active != null) active.end();

        RaidManager raid = new RaidManager(level, 5);
        raid.bar.setProgress(1.0F);
        raid.bar.setVisible(true);

        for (int i = 0; i < 5; i++) {
            YnEntity yn = ReelsEntities.YN.get().create(level, EntitySpawnReason.EVENT);
            if (yn == null) continue;
            double angle = level.getRandom().nextDouble() * Math.PI * 2;
            double dist = 10 + level.getRandom().nextDouble() * 10;
            double x = player.getX() + Math.cos(angle) * dist;
            double z = player.getZ() + Math.sin(angle) * dist;
            yn.snapTo(x, player.getY(), z, level.getRandom().nextFloat() * 360F, 0F);
            yn.finalizeSpawn(
                    level,
                    level.getCurrentDifficultyAt(yn.blockPosition()),
                    EntitySpawnReason.EVENT,
                    null);
            level.addFreshEntity(yn);
            raid.raiders.add(yn.getUUID());
        }

        if (player instanceof ServerPlayer serverPlayer) raid.bar.addPlayer(serverPlayer);
        active = raid;
    }

    public static void tick(ServerLevel level) {
        RaidManager raid = active;
        if (raid == null || raid.level != level) return;
        raid.update();
    }

    public static void track(ServerPlayer player) {
        RaidManager raid = active;
        if (raid == null || raid.level != player.level()) return;
        raid.bar.addPlayer(player);
    }

    private void update() {
        Iterator<UUID> it = raiders.iterator();
        while (it.hasNext()) {
            UUID id = it.next();
            var entity = level.getEntity(id);
            if (entity == null || !entity.isAlive()) it.remove();
        }
        if (initialSize <= 0) {
            bar.setProgress(0.0F);
        } else {
            bar.setProgress(Math.max(0.0F, raiders.size() / (float) initialSize));
        }
        if (raiders.isEmpty()) end();
    }

    public void end() {
        bar.setVisible(false);
        for (ServerPlayer player : new ArrayList<>(bar.getPlayers())) bar.removePlayer(player);
        raiders.clear();
        if (active == this) active = null;
    }

}

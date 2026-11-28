package com.reelsedition.content.norwood;

import com.reelsedition.ReelsDamageTypes;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;

public final class NorwoodSmite {

    private static final String PHRASE = "packdevs are devs too";
    private static final String JOIN = "MrNorwood joined the game";

    private static final class Task {
        int ticks;
        final Runnable action;

        Task(int ticks, Runnable action) {
            this.ticks = ticks;
            this.action = action;
        }
    }

    private static final List<Task> TASKS = new ArrayList<>();

    private NorwoodSmite() {}

    public static void onChat(ServerPlayer player, String rawText) {
        if (!PHRASE.equals(rawText.trim())) return;
        TASKS.add(new Task(20, () -> announceJoin(player)));
        TASKS.add(new Task(60, () -> smite(player)));
    }

    public static void tick() {
        if (TASKS.isEmpty()) return;
        for (Iterator<Task> it = TASKS.iterator(); it.hasNext(); ) {
            Task task = it.next();
            if (--task.ticks <= 0) {
                it.remove();
                task.action.run();
            }
        }
    }

    private static void announceJoin(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        if (server == null) return;
        server.getPlayerList()
                .broadcastSystemMessage(Component.literal(JOIN).withStyle(ChatFormatting.YELLOW), false);
    }

    private static void smite(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) return;
        LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt != null) {
            bolt.snapTo(player.getX(), player.getY(), player.getZ());
            level.addFreshEntity(bolt);
        }
        player.hurtServer(
                level,
                level.damageSources().source(ReelsDamageTypes.SMITED_BY_NORWOOD),
                Float.MAX_VALUE);
    }
}

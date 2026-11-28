package com.reelsedition.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public final class ReelsClientRuntime {

    private static final Map<BlockPos, FentReactorSound> REACTOR_SOUNDS = new HashMap<>();

    private ReelsClientRuntime() {}

    public static void reactorState(BlockPos pos, boolean burning) {
        Minecraft mc = Minecraft.getInstance();
        FentReactorSound sound = REACTOR_SOUNDS.get(pos);
        if (burning) {
            if (sound == null) {
                sound =
                        new FentReactorSound(
                                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                sound.run();
                mc.getSoundManager().play(sound);
                REACTOR_SOUNDS.put(pos, sound);
            } else {
                sound.run();
            }
        } else if (sound != null) {
            sound.release();
        }
    }

    public static void stopReactorSound(BlockPos pos) {
        FentReactorSound sound = REACTOR_SOUNDS.remove(pos);
        if (sound == null) return;
        sound.stopNow();
        Minecraft.getInstance().getSoundManager().stop(sound);
    }

    public static void tick() {
        ReelsOverlays.tick();
        if (REACTOR_SOUNDS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            REACTOR_SOUNDS.values().forEach(mc.getSoundManager()::stop);
            REACTOR_SOUNDS.clear();
            return;
        }
        REACTOR_SOUNDS.values().removeIf(sound -> {
            if (!sound.finished()) return false;
            mc.getSoundManager().stop(sound);
            return true;
        });
    }
}

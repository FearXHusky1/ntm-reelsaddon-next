package com.reelsedition.client;

import com.reelsedition.ReelsSounds;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class FentReactorSound extends AbstractTickableSoundInstance {

    private static final float MAX_VOLUME = 0.85F;
    private static final float AUDIBLE_FLOOR = 0.01F;
    private static final float FADE_IN_TICKS = 20F;
    private static final float FADE_OUT_TICKS = 100F;

    private float level;
    private boolean running;

    public FentReactorSound(double x, double y, double z) {
        super(ReelsSounds.FENT_REACTOR.get(), SoundSource.BLOCKS, RandomSource.create());
        looping = true;
        volume = AUDIBLE_FLOOR;
        pitch = 0.9F;
        this.x = x;
        this.y = y;
        this.z = z;
        attenuation = Attenuation.LINEAR;
    }

    public void run() {
        running = true;
    }

    public void release() {
        running = false;
    }

    public void stopNow() {
        running = false;
        level = 0F;
        stop();
    }

    public boolean finished() {
        return !running && level <= 0F;
    }

    @Override
    public void tick() {
        if (running) {
            level = Math.min(1F, level + 1F / FADE_IN_TICKS);
        } else {
            level = Math.max(0F, level - 1F / FADE_OUT_TICKS);
            if (level <= 0F) stop();
        }
        volume = Math.max(AUDIBLE_FLOOR, MAX_VOLUME * level);
    }
}

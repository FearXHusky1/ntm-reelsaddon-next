package com.reelsedition.client;

import com.reelsedition.ReelsSounds;
import com.reelsedition.content.effects.ReelsEffects;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public final class ReelsOverlays {

    private static final Identifier FUNNY = id("textures/funny.png");

    private static final Random RNG = new Random();
    private static int communismFrames;
    private static net.minecraft.client.resources.sounds.SoundInstance communismSound;

    private static final int FIRST_FLASH = 600;
    private static final int FLASH = 60;
    private static final int SHAKE = 240;

    private static int flashTicks;
    private static int shakeTicks;
    private static int flashMax;
    private static long lastFlash;
    private static float shakeYaw;
    private static float shakePitch;

    private ReelsOverlays() {}

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("reelsedition", path);
    }

    public static void renderCommunism(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!mc.player.hasEffect(ReelsEffects.communism())) {
            communismFrames = 0;
            return;
        }
        communismFrames++;
        float t = Math.min(1f, communismFrames / 600f);
        int alpha = (int) (255 * 0.5f * t * t);
        if (alpha <= 0) return;
        int w = graphics.guiWidth();
        int h = graphics.guiHeight();
        graphics.blit(
                net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                FUNNY,
                0,
                0,
                0F,
                0F,
                w,
                h,
                w,
                h,
                ARGB.color(alpha, 255, 255, 255));
    }

    public static void renderFlash(GuiGraphicsExtractor graphics) {
        if (flashTicks <= 0) return;
        float alpha = (float) flashTicks / Math.max(flashMax, 1);
        graphics.fill(
                0,
                0,
                graphics.guiWidth(),
                graphics.guiHeight(),
                ARGB.color((int) (255 * alpha * 0.6f), 255, 255, 255));
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        boolean communist = mc.player.hasEffect(ReelsEffects.communism());
        if (communist && communismSound == null) {
            communismSound =
                    new net.minecraft.client.resources.sounds.SimpleSoundInstance(
                            ReelsSounds.RUSIA.get().location(),
                            net.minecraft.sounds.SoundSource.MUSIC,
                            1F,
                            1F,
                            net.minecraft.util.RandomSource.create(),
                            true,
                            0,
                            net.minecraft.client.resources.sounds.SoundInstance.Attenuation.NONE,
                            0D,
                            0D,
                            0D,
                            true);
            mc.getSoundManager().play(communismSound);
        } else if (!communist && communismSound != null) {
            mc.getSoundManager().stop(communismSound);
            communismSound = null;
        }

        boolean lobotomised = mc.player.hasEffect(ReelsEffects.lobotomised());
        if (!lobotomised) {
            flashTicks = 0;
            shakeTicks = 0;
            return;
        }

        long now = System.currentTimeMillis();
        if (flashTicks == 0 && shakeTicks == 0 && now - lastFlash > 4000) {
            lastFlash = now;
            flashTicks = flashMax = FIRST_FLASH;
            shakeTicks = SHAKE;
            shakeYaw = mc.player.getYRot();
            shakePitch = -90F;
            play(mc, ReelsSounds.HWAA_HIGH.get());
        } else if (flashTicks <= 0
                && shakeTicks <= 0
                && now - lastFlash >= 10000
                && RNG.nextFloat() < 0.02F) {
            lastFlash = now;
            flashTicks = flashMax = FLASH;
            shakeTicks = SHAKE;
            shakeYaw = mc.player.getYRot() + RNG.nextFloat() * 360F - 180F;
            shakePitch = mc.player.getXRot() + RNG.nextFloat() * 180F - 90F;
            play(mc, ReelsSounds.HWAA.get());
        }

        if (shakeTicks > 0) {
            shakeTicks--;
            mc.player.setYRot(shakeYaw + (RNG.nextFloat() - 0.5F) * 30F);
            mc.player.setXRot(shakePitch + (RNG.nextFloat() - 0.5F) * 20F);
        }
        if (flashTicks > 0) flashTicks--;
    }

    private static void play(Minecraft mc, net.minecraft.sounds.SoundEvent sound) {
        if (sound == null) return;
        mc.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1F, 1F));
    }
}

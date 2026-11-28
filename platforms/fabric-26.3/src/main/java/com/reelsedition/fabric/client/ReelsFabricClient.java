package com.reelsedition.fabric.client;

import com.reelsedition.ReelsBlocks;
import com.reelsedition.ReelsEdition;
import com.reelsedition.ReelsMenus;
import com.reelsedition.client.CrateAddonScreen;
import com.reelsedition.client.CyberStationScreen;
import com.reelsedition.client.FabricFentReactorRenderer;
import com.reelsedition.client.ReelsClientRuntime;
import com.reelsedition.client.ReelsHumanoidRenderer;
import com.reelsedition.client.ReelsOverlays;
import com.reelsedition.content.entity.ReelsEntities;
import com.reelsedition.platform.ReelsNetwork;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.Identifier;

public final class ReelsFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ReelsNetwork.registerClient();
        MenuScreens.register(ReelsMenus.CRATE_ADDON.get(), CrateAddonScreen::new);
        MenuScreens.register(ReelsMenus.CYBER_STATION.get(), CyberStationScreen::new);
        BlockEntityRendererRegistry.register(
                ReelsBlocks.FENT_REACTOR_BE.get(), ctx -> new FabricFentReactorRenderer());
        EntityRendererRegistry.register(
                ReelsEntities.FENT_BRICK_PROJECTILE.get(),
                ctx ->
                        new ThrownItemRenderer<
                                com.reelsedition.content.entity.FentBrickProjectile>(
                                ctx, 1.0F, true));
        EntityRendererRegistry.register(
                ReelsEntities.DROID.get(),
                ctx -> new ReelsHumanoidRenderer<>(ctx, texture("droid"), 0.5F));
        EntityRendererRegistry.register(
                ReelsEntities.YN.get(),
                ctx -> new ReelsHumanoidRenderer<>(ctx, texture("yn"), 0.5F));
        EntityRendererRegistry.register(
                ReelsEntities.DRESDEN.get(),
                ctx -> new ReelsHumanoidRenderer<>(ctx, texture("dresden"), 0.5F));
        EntityRendererRegistry.register(
                ReelsEntities.FAUCI.get(),
                ctx -> new ReelsHumanoidRenderer<>(ctx, texture("fauci"), 0.5F));
        HudElementRegistry.addLast(
                id("communism"),
                (graphics, deltaTracker) -> ReelsOverlays.renderCommunism(graphics));
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CROSSHAIR,
                id("lobotomy"),
                (graphics, deltaTracker) -> ReelsOverlays.renderFlash(graphics));
        ClientTickEvents.END_CLIENT_TICK.register(client -> ReelsClientRuntime.tick());
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(
                ReelsEdition.MOD_ID, "textures/entity/" + name + ".png");
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ReelsEdition.MOD_ID, path);
    }
}

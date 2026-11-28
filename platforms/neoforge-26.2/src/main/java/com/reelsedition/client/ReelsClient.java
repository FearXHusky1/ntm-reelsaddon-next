package com.reelsedition.client;

import com.reelsedition.ReelsBlocks;
import com.reelsedition.ReelsEdition;
import com.reelsedition.ReelsMenus;
import com.reelsedition.content.entity.ReelsEntities;
import com.reelsedition.content.machine.ReactorSoundPayload;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@Mod(value = ReelsEdition.MOD_ID, dist = Dist.CLIENT)
public final class ReelsClient {

    public ReelsClient(net.neoforged.bus.api.IEventBus modBus) {
        modBus.addListener(ReelsClient::screens);
        modBus.addListener(ReelsClient::renderers);
        modBus.addListener(ReelsClient::overlays);
        NeoForge.EVENT_BUS.addListener(
                (ClientTickEvent.Post event) -> ReelsClientRuntime.tick());
    }

    public static void handle(ReactorSoundPayload payload, IPayloadContext context) {
        context.enqueueWork(
                () -> ReelsClientRuntime.reactorState(payload.pos(), payload.burning()));
    }

    public static void screens(RegisterMenuScreensEvent event) {
        event.register(ReelsMenus.CRATE_ADDON.get(), CrateAddonScreen::new);
        event.register(ReelsMenus.CYBER_STATION.get(), CyberStationScreen::new);
    }

    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                ReelsBlocks.FENT_REACTOR_BE.get(), ctx -> new FentReactorRenderer());
        event.registerEntityRenderer(
                ReelsEntities.FENT_BRICK_PROJECTILE.get(),
                ctx ->
                        new ThrownItemRenderer<
                                com.reelsedition.content.entity.FentBrickProjectile>(
                                ctx, 1.0F, true));
        event.registerEntityRenderer(
                ReelsEntities.DROID.get(),
                ctx -> new ReelsHumanoidRenderer<>(ctx, texture("droid"), 0.5F));
        event.registerEntityRenderer(
                ReelsEntities.YN.get(),
                ctx -> new ReelsHumanoidRenderer<>(ctx, texture("yn"), 0.5F));
        event.registerEntityRenderer(
                ReelsEntities.DRESDEN.get(),
                ctx -> new ReelsHumanoidRenderer<>(ctx, texture("dresden"), 0.5F));
        event.registerEntityRenderer(
                ReelsEntities.FAUCI.get(),
                ctx -> new ReelsHumanoidRenderer<>(ctx, texture("fauci"), 0.5F));
    }

    public static void overlays(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
                id("communism"), (graphics, delta) -> ReelsOverlays.renderCommunism(graphics));
        event.registerAbove(
                VanillaGuiLayers.CROSSHAIR,
                id("lobotomy"),
                (graphics, delta) -> ReelsOverlays.renderFlash(graphics));
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(
                ReelsEdition.MOD_ID, "textures/entity/" + name + ".png");
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ReelsEdition.MOD_ID, path);
    }
}

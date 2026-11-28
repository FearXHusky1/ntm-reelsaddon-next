package com.reelsedition.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

public class ReelsHumanoidRenderer<T extends Mob>
        extends HumanoidMobRenderer<T, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {

    private final Identifier texture;

    public ReelsHumanoidRenderer(
            EntityRendererProvider.Context context, Identifier texture, float shadow) {
        super(
                context,
                new HumanoidModel<>(
                        LayerDefinition.create(
                                        HumanoidModel.createMesh(CubeDeformation.NONE, 0F),
                                        64,
                                        64)
                                .bakeRoot(),
                        RenderTypes::entityCutout),
                shadow);
        this.texture = texture;
    }

    @Override
    public HumanoidRenderState createRenderState() {
        return new HumanoidRenderState();
    }

    @Override
    public Identifier getTextureLocation(HumanoidRenderState state) {
        return texture;
    }
}

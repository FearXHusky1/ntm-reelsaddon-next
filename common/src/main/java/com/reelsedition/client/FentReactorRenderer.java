package com.reelsedition.client;

import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reelsedition.ReelsEdition;
import com.reelsedition.content.machine.FentReactorBlock;
import com.reelsedition.content.machine.FentReactorBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class FentReactorRenderer
        implements BlockEntityRenderer<FentReactorBlockEntity, FentReactorRenderer.State> {

    private static final Identifier SIDE_TEXTURE =
            Identifier.fromNamespaceAndPath(
                    ReelsEdition.MOD_ID, "textures/block/fent_reactor_side.png");
    private static final Identifier FRONT_TEXTURE =
            Identifier.fromNamespaceAndPath(
                    ReelsEdition.MOD_ID, "textures/block/fent_reactor_front.png");
    private static final RenderType SIDE_TYPE = RenderTypes.entityCutout(SIDE_TEXTURE);
    private static final RenderType FRONT_TYPE = RenderTypes.entityCutout(FRONT_TEXTURE);

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
            FentReactorBlockEntity be,
            State state,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(
                be, state, partialTicks, cameraPosition, breakProgress);
        BlockState st = be.getBlockState();
        state.shell = st.getBlock() instanceof MultiblockCoreBlock;
        if (state.shell && st.hasProperty(MultiblockCoreBlock.FACING))
            state.front = st.getValue(MultiblockCoreBlock.FACING);
    }

    @Override
    public void submit(State s, PoseStack ps, SubmitNodeCollector col, CameraRenderState camera) {
        if (!s.shell) return;
        int light = s.lightCoords;
        for (Direction d : Direction.values()) {
            RenderType type = d == s.front ? FRONT_TYPE : SIDE_TYPE;
            col.submitCustomGeometry(
                    ps, type, (pose, buffer) -> wall(pose, buffer, light, d));
        }
    }

    public AABB getRenderBoundingBox(FentReactorBlockEntity be) {
        BlockPos pos = be.getBlockPos();
        int r = FentReactorBlock.RADIUS;
        return new AABB(
                pos.getX() - r,
                pos.getY() - 1,
                pos.getZ() - r,
                pos.getX() + r + 1,
                pos.getY() + FentReactorBlock.HEIGHT,
                pos.getZ() + r + 1);
    }

    private static void wall(PoseStack.Pose pose, VertexConsumer buf, int light, Direction dir) {
        float a = -FentReactorBlock.RADIUS, b = FentReactorBlock.RADIUS + 1F;
        float y0 = 0F, y1 = FentReactorBlock.HEIGHT;
        switch (dir) {
            case NORTH ->
                    quad(pose, buf, light, 0, 0, -1,
                            a, y1, a, 0, 0, a, y0, a, 0, 1, b, y0, a, 1, 1, b, y1, a, 1, 0);
            case SOUTH ->
                    quad(pose, buf, light, 0, 0, 1,
                            b, y1, b, 0, 0, b, y0, b, 0, 1, a, y0, b, 1, 1, a, y1, b, 1, 0);
            case WEST ->
                    quad(pose, buf, light, -1, 0, 0,
                            a, y1, a, 0, 0, a, y0, a, 0, 1, a, y0, b, 1, 1, a, y1, b, 1, 0);
            case EAST ->
                    quad(pose, buf, light, 1, 0, 0,
                            b, y1, b, 0, 0, b, y0, b, 0, 1, b, y0, a, 1, 1, b, y1, a, 1, 0);
            case UP ->
                    quad(pose, buf, light, 0, 1, 0,
                            a, y1, a, 0, 0, b, y1, a, 1, 0, b, y1, b, 1, 1, a, y1, b, 0, 1);
            case DOWN ->
                    quad(pose, buf, light, 0, -1, 0,
                            a, y0, b, 0, 0, b, y0, b, 1, 0, b, y0, a, 1, 1, a, y0, a, 0, 1);
        }
    }

    private static void quad(
            PoseStack.Pose pose,
            VertexConsumer buf,
            int light,
            float nx,
            float ny,
            float nz,
            float ax,
            float ay,
            float az,
            float au,
            float av,
            float bx,
            float by,
            float bz,
            float bu,
            float bv,
            float cx,
            float cy,
            float cz,
            float cu,
            float cv,
            float dx,
            float dy,
            float dz,
            float du,
            float dv) {
        vertex(buf, pose, light, ax, ay, az, au, av, nx, ny, nz);
        vertex(buf, pose, light, bx, by, bz, bu, bv, nx, ny, nz);
        vertex(buf, pose, light, cx, cy, cz, cu, cv, nx, ny, nz);
        vertex(buf, pose, light, dx, dy, dz, du, dv, nx, ny, nz);
    }

    private static void vertex(
            VertexConsumer buf,
            PoseStack.Pose pose,
            int light,
            float x,
            float y,
            float z,
            float u,
            float v,
            float nx,
            float ny,
            float nz) {
        buf.addVertex(pose, x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }

    public static final class State extends BlockEntityRenderState {
        public boolean shell;
        public Direction front = Direction.NORTH;
    }
}

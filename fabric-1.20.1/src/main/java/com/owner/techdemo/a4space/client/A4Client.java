package com.owner.techdemo.a4space.client;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.a4space.A4Entities;
import com.owner.techdemo.a4space.entity.RocketEntity;
import com.owner.techdemo.a4space.entity.SatelliteEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** 1.3 Alpha 4 — 客户端：火箭与卫星 3D 顶点着色渲染器。 */
public final class A4Client implements ClientModInitializer {

    private static final Identifier TEX = TechDemo.id("textures/entity/a4i_vehicle.png");

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(A4Entities.ROCKET_TYPE, RocketRenderer::new);
        EntityRendererRegistry.register(A4Entities.SATELLITE_TYPE, SatelliteRenderer::new);
    }

    public static final class RocketRenderer extends EntityRenderer<RocketEntity> {
        public RocketRenderer(EntityRendererFactory.Context ctx) { super(ctx); shadowRadius = 2.0F; }
        @Override public Identifier getTexture(RocketEntity entity) { return TEX; }
        @Override
        public void render(RocketEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                           VertexConsumerProvider vcp, int light) {
            super.render(entity, yaw, tickDelta, matrices, vcp, light);
            matrices.push();
            matrices.translate(0, 0.20F, 0);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
            VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntitySolid(getTexture(entity)));
            // 一级箭体（银白）
            box(matrices, vc, -0.45F, 0.00F, -0.45F, 0.45F, 3.20F, 0.45F, 0.92F, 0.94F, 0.97F, light);
            // 整流罩（红白）
            box(matrices, vc, -0.42F, 3.20F, -0.42F, 0.42F, 4.00F, 0.42F, 0.88F, 0.20F, 0.18F, light);
            // 舷窗（青）
            box(matrices, vc, -0.30F, 2.45F, 0.44F, 0.30F, 2.90F, 0.48F, 0.25F, 0.72F, 0.95F, light);
            // 四片尾翼（蓝）
            box(matrices, vc, -0.95F, 0.00F, -0.12F, -0.45F, 0.85F, 0.12F, 0.18F, 0.42F, 0.85F, light);
            box(matrices, vc, 0.45F, 0.00F, -0.12F, 0.95F, 0.85F, 0.12F, 0.18F, 0.42F, 0.85F, light);
            box(matrices, vc, -0.12F, 0.00F, -0.95F, 0.12F, 0.85F, -0.45F, 0.18F, 0.42F, 0.85F, light);
            box(matrices, vc, -0.12F, 0.00F, 0.45F, 0.12F, 0.85F, 0.95F, 0.18F, 0.42F, 0.85F, light);
            // 尾焰（点火时可见）
            if (entity.fired && !entity.crashed && !entity.deployed && entity.propKg > 0) {
                box(matrices, vc, -0.26F, -1.10F, -0.26F, 0.26F, 0.00F, 0.26F, 1.0F, 0.62F, 0.14F, light);
            }
            matrices.pop();
        }
    }

    public static final class SatelliteRenderer extends EntityRenderer<SatelliteEntity> {
        public SatelliteRenderer(EntityRendererFactory.Context ctx) { super(ctx); shadowRadius = 0.8F; }
        @Override public Identifier getTexture(SatelliteEntity entity) { return TEX; }
        @Override
        public void render(SatelliteEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                           VertexConsumerProvider vcp, int light) {
            super.render(entity, yaw, tickDelta, matrices, vcp, light);
            matrices.push();
            matrices.translate(0, 0.20F, 0);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
            VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntitySolid(getTexture(entity)));
            // 星体（金）
            box(matrices, vc, -0.45F, -0.45F, -0.45F, 0.45F, 0.45F, 0.45F, 0.95F, 0.78F, 0.25F, light);
            // 太阳翼（深蓝）
            box(matrices, vc, -2.00F, -0.06F, -0.50F, -0.45F, 0.06F, 0.50F, 0.12F, 0.30F, 0.78F, light);
            box(matrices, vc, 0.45F, -0.06F, -0.50F, 2.00F, 0.06F, 0.50F, 0.12F, 0.30F, 0.78F, light);
            // 天线（白）
            box(matrices, vc, -0.08F, 0.45F, -0.08F, 0.08F, 1.05F, 0.08F, 0.90F, 0.92F, 0.95F, light);
            box(matrices, vc, -0.40F, 0.95F, -0.40F, 0.40F, 1.05F, 0.40F, 0.90F, 0.92F, 0.95F, light);
            matrices.pop();
        }
    }

    private static void box(MatrixStack m, VertexConsumer vc,
                            float x0, float y0, float z0, float x1, float y1, float z1,
                            float r, float g, float b, int light) {
        org.joml.Matrix4f mat = m.peek().getPositionMatrix();
        quad(mat, vc, x0, y1, z1, x1, y1, z1, x1, y0, z1, x0, y0, z1, 0, 0, 1, r, g, b, light);
        quad(mat, vc, x1, y1, z0, x0, y1, z0, x0, y0, z0, x1, y0, z0, 0, 0, -1, r, g, b, light);
        quad(mat, vc, x0, y1, z0, x0, y1, z1, x0, y0, z1, x0, y0, z0, -1, 0, 0, r, g, b, light);
        quad(mat, vc, x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1, 1, 0, 0, r, g, b, light);
        quad(mat, vc, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, 0, 1, 0, r, g, b, light);
        quad(mat, vc, x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0, 0, -1, 0, r, g, b, light);
    }

    private static void quad(org.joml.Matrix4f mat, VertexConsumer vc,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz,
                             float nx, float ny, float nz, float r, float g, float b, int light) {
        v(mat, vc, ax, ay, az, nx, ny, nz, r, g, b, light, 0, 0);
        v(mat, vc, bx, by, bz, nx, ny, nz, r, g, b, light, 1, 0);
        v(mat, vc, cx, cy, cz, nx, ny, nz, r, g, b, light, 1, 1);
        v(mat, vc, dx, dy, dz, nx, ny, nz, r, g, b, light, 0, 1);
    }

    private static void v(org.joml.Matrix4f mat, VertexConsumer vc,
                          float x, float y, float z, float nx, float ny, float nz,
                          float r, float g, float b, int light, float u, float t) {
        vc.vertex(mat, x, y, z)
                .color(r, g, b, 1.0F)
                .texture(u, t)
                .overlay(OverlayTexture.packUv(0, 0))
                .light(light)
                .normal(nx, ny, nz)
                .next();
    }

    public A4Client() {}
}

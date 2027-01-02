package com.owner.techdemo.p20b.client;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.p20b.entity.P20bLocomotiveEntity;
import com.owner.techdemo.p20b.entity.P20bWagonEntity;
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

/** 2.0 原型 2 — 实体机车与货厢 3D 顶点着色渲染器（真 3D 转向架/轮对/受电弓/货厢）。 */
public final class P20bClient implements ClientModInitializer {

    private static final Identifier TEX = TechDemo.id("textures/entity/a3i_vehicle.png");

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(P20bLocomotiveEntity.TYPE, LocoRenderer::new);
        EntityRendererRegistry.register(P20bWagonEntity.TYPE, WagonRenderer::new);
    }

    public static final class LocoRenderer extends EntityRenderer<P20bLocomotiveEntity> {
        public LocoRenderer(EntityRendererFactory.Context ctx) { super(ctx); shadowRadius = 2.0F; }
        @Override public Identifier getTexture(P20bLocomotiveEntity e) { return TEX; }

        @Override
        public void render(P20bLocomotiveEntity e, float yaw, float delta, MatrixStack m,
                           VertexConsumerProvider vcp, int light) {
            super.render(e, yaw, delta, m, vcp, light);
            m.push();
            m.translate(0, 0.35F, 0);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
            VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntitySolid(getTexture(e)));
            boolean el = e.electric;
            // 主车体（柴油深绿 / 电力深蓝）
            box(m, vc, -0.82F, 0.20F, -2.30F, 0.82F, 1.25F, 2.30F,
                    el ? 0.14F : 0.16F, el ? 0.30F : 0.42F, el ? 0.62F : 0.20F, light);
            // 驾驶室与玻璃
            box(m, vc, -0.68F, 1.25F, -0.95F, 0.68F, 2.05F, 0.65F,
                    el ? 0.12F : 0.18F, el ? 0.26F : 0.34F, el ? 0.55F : 0.18F, light);
            box(m, vc, -0.72F, 1.45F, 0.62F, 0.72F, 1.92F, 0.68F, 0.30F, 0.72F, 0.92F, light);
            box(m, vc, -0.70F, 1.45F, -0.98F, 0.70F, 1.92F, -0.92F, 0.30F, 0.72F, 0.92F, light);
            // 车顶与警示条
            box(m, vc, -0.86F, 1.25F, -2.35F, 0.86F, 1.34F, 2.35F, 0.42F, 0.45F, 0.48F, light);
            box(m, vc, -0.84F, 0.28F, -2.32F, 0.84F, 0.42F, 2.32F, 0.92F, 0.72F, 0.12F, light);
            // 两台三轴转向架 + 六对轮对
            for (float bz : new float[]{-1.45F, 1.45F}) {
                box(m, vc, -0.88F, -0.10F, bz - 0.78F, 0.88F, 0.20F, bz + 0.78F, 0.16F, 0.17F, 0.19F, light);
                for (float wz : new float[]{-0.56F, 0.0F, 0.56F}) {
                    for (float wx : new float[]{-0.84F, 0.84F}) {
                        box(m, vc, wx - 0.07F, -0.34F, bz + wz - 0.24F,
                                wx + 0.07F, 0.04F, bz + wz + 0.24F, 0.09F, 0.09F, 0.10F, light);
                    }
                }
            }
            // 排障器
            box(m, vc, -0.90F, -0.22F, 2.28F, 0.90F, 0.18F, 2.48F, 0.20F, 0.20F, 0.22F, light);
            // 头灯
            box(m, vc, -0.48F, 0.85F, 2.30F, -0.20F, 1.08F, 2.38F, 1.0F, 0.94F, 0.52F, light);
            box(m, vc, 0.20F, 0.85F, 2.30F, 0.48F, 1.08F, 2.38F, 1.0F, 0.94F, 0.52F, light);
            if (el) {
                // 受电弓
                box(m, vc, -0.55F, 1.34F, -0.10F, 0.55F, 1.44F, 0.10F, 0.85F, 0.85F, 0.88F, light);
                box(m, vc, -0.62F, 1.98F, -0.35F, 0.62F, 2.08F, 0.35F, 0.90F, 0.90F, 0.92F, light);
                box(m, vc, -0.28F, 1.44F, -0.05F, -0.16F, 1.98F, 0.05F, 0.70F, 0.70F, 0.74F, light);
                box(m, vc, 0.16F, 1.44F, -0.05F, 0.28F, 1.98F, 0.05F, 0.70F, 0.70F, 0.74F, light);
            } else {
                // 柴油机排气烟囱与散热格栅
                box(m, vc, -0.22F, 1.34F, -1.60F, 0.22F, 1.95F, -1.20F, 0.14F, 0.14F, 0.16F, light);
                box(m, vc, -0.84F, 0.60F, -2.15F, 0.84F, 1.10F, -1.95F, 0.12F, 0.12F, 0.14F, light);
            }
            m.pop();
        }
    }

    public static final class WagonRenderer extends EntityRenderer<P20bWagonEntity> {
        public WagonRenderer(EntityRendererFactory.Context ctx) { super(ctx); shadowRadius = 1.7F; }
        @Override public Identifier getTexture(P20bWagonEntity e) { return TEX; }

        @Override
        public void render(P20bWagonEntity e, float yaw, float delta, MatrixStack m,
                           VertexConsumerProvider vcp, int light) {
            super.render(e, yaw, delta, m, vcp, light);
            m.push();
            m.translate(0, 0.35F, 0);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
            VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntitySolid(getTexture(e)));
            // 底架与转向架
            box(m, vc, -0.82F, 0.10F, -2.05F, 0.82F, 0.35F, 2.05F, 0.22F, 0.23F, 0.25F, light);
            for (float bz : new float[]{-1.20F, 1.20F}) {
                box(m, vc, -0.84F, -0.12F, bz - 0.50F, 0.84F, 0.12F, bz + 0.50F, 0.15F, 0.16F, 0.18F, light);
                for (float wx : new float[]{-0.82F, 0.82F})
                    box(m, vc, wx - 0.07F, -0.34F, bz - 0.24F, wx + 0.07F, 0.04F, bz + 0.24F,
                            0.09F, 0.09F, 0.10F, light);
            }
            if (e.wagonType == 1) {
                // 罐车
                box(m, vc, -0.68F, 0.35F, -1.85F, 0.68F, 1.60F, 1.85F, 0.78F, 0.80F, 0.82F, light);
                box(m, vc, -0.30F, 1.60F, -0.25F, 0.30F, 1.82F, 0.25F, 0.60F, 0.60F, 0.64F, light);
            } else if (e.wagonType == 2) {
                // 平车 + 集装箱
                box(m, vc, -0.72F, 0.35F, -1.65F, 0.72F, 1.55F, 1.65F, 0.72F, 0.22F, 0.16F, light);
                box(m, vc, -0.74F, 0.65F, -1.68F, 0.74F, 0.78F, 1.68F, 0.90F, 0.70F, 0.12F, light);
            } else {
                // 敞车
                box(m, vc, -0.80F, 0.35F, -1.95F, 0.80F, 1.45F, -1.78F, 0.42F, 0.28F, 0.20F, light);
                box(m, vc, -0.80F, 0.35F, 1.78F, 0.80F, 1.45F, 1.95F, 0.42F, 0.28F, 0.20F, light);
                box(m, vc, -0.80F, 0.35F, -1.95F, -0.62F, 1.45F, 1.95F, 0.42F, 0.28F, 0.20F, light);
                box(m, vc, 0.62F, 0.35F, -1.95F, 0.80F, 1.45F, 1.95F, 0.42F, 0.28F, 0.20F, light);
                if (!e.inventory.isEmpty()) {
                    box(m, vc, -0.60F, 0.36F, -1.70F, 0.60F, 1.05F, 1.70F, 0.36F, 0.30F, 0.22F, light);
                }
            }
            m.pop();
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
}

package com.owner.techdemo.a3industry.client;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.a3industry.A3Entities;
import com.owner.techdemo.a3industry.entity.AbstractVehicleEntity;
import com.owner.techdemo.a3industry.entity.CarEntity;
import com.owner.techdemo.a3industry.entity.PlaneEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.network.PacketByteBuf;

/** 1.3 Alpha 3 — 客户端：载具渲染器 + 键盘控制包上传。 */
public final class A3Client implements ClientModInitializer {

    private static final Identifier VEHICLE_TEX = TechDemo.id("textures/entity/a3i_vehicle.png");

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(CarEntity.TYPE, VehicleRenderer::new);
        EntityRendererRegistry.register(PlaneEntity.TYPE, VehicleRenderer::new);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MinecraftClient mc = client;
            if (mc.player == null || mc.world == null) return;
            if (!(mc.player.getVehicle() instanceof AbstractVehicleEntity vehicle)) return;
            Input in = mc.player.input;
            PacketByteBuf buf = new PacketByteBuf(io.netty.buffer.Unpooled.buffer());
            buf.writeFloat(in.movementForward);
            buf.writeFloat(in.movementSideways);
            buf.writeBoolean(in.jumping);
            buf.writeBoolean(in.sneaking);
            ClientPlayNetworking.send(A3Entities.CONTROL_PACKET, buf);
        });
    }

    /** 顶点着色实体渲染器：无需外部模型文件也能渲染真 3D 车身/机翼。 */
    public static final class VehicleRenderer extends EntityRenderer<AbstractVehicleEntity> {

        public VehicleRenderer(EntityRendererFactory.Context ctx) { super(ctx); shadowRadius = 1.6F; }

        @Override
        public Identifier getTexture(AbstractVehicleEntity entity) { return VEHICLE_TEX; }

        @Override
        public void render(AbstractVehicleEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                           VertexConsumerProvider vcp, int light) {
            super.render(entity, yaw, tickDelta, matrices, vcp, light);
            matrices.push();
            matrices.translate(0, 0.25F, 0);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
            VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntitySolid(getTexture(entity)));
            if (entity instanceof PlaneEntity plane) {
                drawPlane(matrices, vc, light, plane.pitch);
            } else {
                drawCar(matrices, vc, light);
            }
            matrices.pop();
        }

        private static void drawCar(MatrixStack m, VertexConsumer vc, int light) {
            // 主车身（红）
            box(m, vc, -0.75F, 0.10F, -1.25F, 0.75F, 0.68F, 1.25F, 0.78F, 0.16F, 0.16F, light);
            // 驾驶舱（浅蓝玻璃）
            box(m, vc, -0.58F, 0.68F, -0.50F, 0.58F, 1.15F, 0.55F, 0.32F, 0.65F, 0.88F, light);
            // 四个车轮（黑）
            for (float x : new float[]{-0.82F, 0.82F}) {
                for (float z : new float[]{-0.78F, 0.78F}) {
                    box(m, vc, x - 0.14F, -0.20F, z - 0.25F, x + 0.14F, 0.24F, z + 0.25F, 0.10F, 0.10F, 0.12F, light);
                }
            }
            // 前灯（金）
            box(m, vc, -0.55F, 0.32F, 1.22F, -0.25F, 0.50F, 1.30F, 1.0F, 0.92F, 0.40F, light);
            box(m, vc, 0.25F, 0.32F, 1.22F, 0.55F, 0.50F, 1.30F, 1.0F, 0.92F, 0.40F, light);
        }

        private static void drawPlane(MatrixStack m, VertexConsumer vc, int light, double pitch) {
            // 机身（银白）
            box(m, vc, -0.35F, 0.10F, -1.90F, 0.35F, 0.72F, 1.90F, 0.88F, 0.91F, 0.95F, light);
            // 座舱（青色玻璃）
            box(m, vc, -0.28F, 0.72F, 0.35F, 0.28F, 1.12F, 1.05F, 0.25F, 0.70F, 0.95F, light);
            // 主翼（蓝）
            box(m, vc, -2.60F, 0.24F, -0.45F, 2.60F, 0.36F, 0.55F, 0.20F, 0.45F, 0.85F, light);
            // 尾翼
            box(m, vc, -1.10F, 0.28F, -1.85F, 1.10F, 0.38F, -1.40F, 0.20F, 0.45F, 0.85F, light);
            box(m, vc, -0.08F, 0.70F, -1.90F, 0.08F, 1.45F, -1.40F, 0.85F, 0.22F, 0.22F, light);
            // 尾喷（金）
            box(m, vc, -0.25F, 0.22F, -2.00F, 0.25F, 0.60F, -1.88F, 0.98F, 0.65F, 0.15F, light);
        }

        /** 直接输出 6 面带顶点色的长方体，避免模型 JSON 依赖。 */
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

    public A3Client() {}
}

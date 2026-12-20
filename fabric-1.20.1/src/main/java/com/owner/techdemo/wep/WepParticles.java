package com.owner.techdemo.wep;

import com.owner.techdemo.wep.entity.ReceiverBlockEntity;
import com.owner.techdemo.wep.entity.TransmitterBlockEntity;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * 1.2 Beta 1.1 build254a — 无线能量束可视化（纯客户端）。
 *
 * 发射塔与已连接接收器之间画一道粒子能量束——"看得见的无线输电"。
 * 用世界坐标+时间驱动，不依赖 BE 字段同步。
 */
public final class WepParticles {

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(WepParticles::tick);
    }

    private static int counter = 0;

    private static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) return;
        if (++counter % 2 != 0) return;
        ClientWorld world = mc.world;
        BlockPos center = mc.player.getBlockPos();
        int R = 24;

        for (int dx = -R; dx <= R; dx += 2) {
            for (int dy = -6; dy <= 6; dy += 2) {
                for (int dz = -R; dz <= R; dz += 2) {
                    BlockPos pos = center.add(dx, dy, dz);
                    BlockEntity be = world.getBlockEntity(pos);
                    if (!(be instanceof ReceiverBlockEntity r) || !r.isLinked()) continue;
                    BlockPos from = r.getLinked();
                    if (from == null) continue;
                    // 沿链路画粒子（世界坐标 + 时间推进，形成流动感）
                    Vec3d a = Vec3d.ofCenter(from);
                    Vec3d b = Vec3d.ofCenter(r.getPos());
                    double dist = a.distanceTo(b);
                    if (dist > 1 && dist < 30) {
                        int steps = Math.min(12, (int) dist);
                        for (int i = 1; i < steps; i++) {
                            double t = ((i / (double) steps) + (world.getTime() * 0.03)) % 1.0;
                            double x = a.x + (b.x - a.x) * t;
                            double y = a.y + (b.y - a.y) * t;
                            double z = a.z + (b.z - a.z) * t;
                            world.addParticle(ParticleTypes.END_ROD, x, y, z, 0, 0, 0);
                        }
                    }
                }
            }
        }
    }

    private WepParticles() {}
}

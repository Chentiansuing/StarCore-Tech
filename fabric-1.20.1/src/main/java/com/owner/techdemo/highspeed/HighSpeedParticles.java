package com.owner.techdemo.highspeed;

import com.owner.techdemo.api.IRotarySource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;

/**
 * 1.2 Beta 1 build109a — 高速马达可视化粒子（纯客户端）。
 * 转速越高火花环越密；世界坐标+时间驱动，不依赖 BE 字段同步。
 */
public final class HighSpeedParticles {

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(HighSpeedParticles::tick);
    }

    private static int counter = 0;

    private static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) return;
        if (++counter % 3 != 0) return;
        ClientWorld world = mc.world;
        BlockPos center = mc.player.getBlockPos();
        int R = 14;
        long t = world.getTime();

        for (int dx = -R; dx <= R; dx++) {
            for (int dy = -6; dy <= 6; dy++) {
                for (int dz = -R; dz <= R; dz++) {
                    BlockPos pos = center.add(dx, dy, dz);
                    BlockEntity be = world.getBlockEntity(pos);
                    if (!(be instanceof IRotarySource src) || !src.isOutputting()) continue;
                    double cx = pos.getX() + 0.5, cy = pos.getY() + 0.5, cz = pos.getZ() + 0.5;
                    float rpm = src.getOutputRpm();
                    // 转速越高，火花环点数越多
                    int sparks = Math.min(6, 1 + (int) rpm);
                    for (int i = 0; i < sparks; i++) {
                        float a = (float) (t * 0.2 * rpm + i * (Math.PI * 2 / sparks));
                        double rx = Math.cos(a) * 0.4, rz = Math.sin(a) * 0.4;
                        world.addParticle(ParticleTypes.CRIT,
                                cx + rx, cy + Math.sin(a * 2) * 0.25, cz + rz, 0, 0, 0);
                    }
                }
            }
        }
    }

    private HighSpeedParticles() {}
}

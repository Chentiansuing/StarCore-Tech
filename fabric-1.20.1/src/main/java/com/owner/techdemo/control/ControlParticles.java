package com.owner.techdemo.control;

import com.owner.techdemo.control.entity.AlarmBlockEntity;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;

/**
 * 1.2 Beta 1.1 build30a — 监控设备可视化粒子（纯客户端）。
 * 告警报警器冒红色火花；正常设备顶部有淡蓝数据粒子。
 */
public final class ControlParticles {

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ControlParticles::tick);
    }

    private static int counter = 0;

    private static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) return;
        if (++counter % 4 != 0) return;
        ClientWorld world = mc.world;
        BlockPos center = mc.player.getBlockPos();
        int R = 12;

        for (int dx = -R; dx <= R; dx++) {
            for (int dy = -4; dy <= 4; dy++) {
                for (int dz = -R; dz <= R; dz++) {
                    BlockPos pos = center.add(dx, dy, dz);
                    BlockEntity be = world.getBlockEntity(pos);
                    if (!(be instanceof AlarmBlockEntity alarm)) continue;
                    double cx = pos.getX() + 0.5, cy = pos.getY() + 0.5, cz = pos.getZ() + 0.5;
                    if (alarm.isAlerting()) {
                        world.addParticle(ParticleTypes.CRIT, cx, cy + 0.6, cz, 0, 0.03, 0);
                    } else {
                        world.addParticle(ParticleTypes.END_ROD, cx, cy + 0.5, cz, 0, 0.01, 0);
                    }
                }
            }
        }
    }

    private ControlParticles() {}
}

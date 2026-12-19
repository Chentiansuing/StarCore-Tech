package com.owner.techdemo.loginet;

import com.owner.techdemo.loginet.entity.StorageCoreBlockEntity;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;

/**
 * 1.2 Beta 1.1 build83a — 物流网络可视化粒子（纯客户端）。
 * 存储核心有物品时冒青色数据流粒子，越多越密。
 */
public final class LogiNetParticles {

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(LogiNetParticles::tick);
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
                    if (!(be instanceof StorageCoreBlockEntity core) || core.getTotalStored() <= 0) continue;
                    double cx = pos.getX() + 0.5, cy = pos.getY() + 0.5, cz = pos.getZ() + 0.5;
                    int count = Math.min(4, 1 + core.getTypes() / 4);
                    for (int i = 0; i < count; i++) {
                        double a = world.getTime() * 0.1 + i * 1.57;
                        world.addParticle(ParticleTypes.END_ROD,
                                cx + Math.cos(a) * 0.35, cy + 0.2, cz + Math.sin(a) * 0.35, 0, 0.02, 0);
                    }
                }
            }
        }
    }

    private LogiNetParticles() {}
}

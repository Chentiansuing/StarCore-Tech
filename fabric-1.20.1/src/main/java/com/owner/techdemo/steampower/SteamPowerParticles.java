package com.owner.techdemo.steampower;

import com.owner.techdemo.steampower.entity.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;

/**
 * 1.2 Beta 1 build64a — 蒸汽动力可视化粒子（纯客户端）。
 * 世界坐标+时间驱动，不依赖 BE 字段同步。锅炉冒白烟、管道飘蒸汽、轮机转子火花、冷凝水滴。
 */
public final class SteamPowerParticles {

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(SteamPowerParticles::tick);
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
                    if (be == null) continue;
                    double cx = pos.getX() + 0.5, cy = pos.getY() + 0.5, cz = pos.getZ() + 0.5;

                    if (be instanceof SteamBoilerBlockEntity boiler && boiler.isBurning()) {
                        // 烟囱白烟上升
                        world.addParticle(ParticleTypes.CLOUD,
                                cx, cy + 0.6, cz,
                                (Math.random() - 0.5) * 0.02, 0.05, (Math.random() - 0.5) * 0.02);
                        world.addParticle(ParticleTypes.FLAME,
                                cx, cy - 0.3, cz, 0, 0.02, 0);
                    } else if (be instanceof SteamPipeBlockEntity pipe && pipe.getFlow() > 0) {
                        world.addParticle(ParticleTypes.CLOUD,
                                cx, cy + 0.2, cz, 0, 0.03, 0);
                    } else if (be instanceof SteamTurbineGenBlockEntity turbine && turbine.isRunning()) {
                        float a = (float) (t * 0.3);
                        world.addParticle(ParticleTypes.CRIT,
                                cx + Math.cos(a) * 0.4, cy + Math.sin(a) * 0.4, cz,
                                0, 0, 0);
                    } else if (be instanceof SteamCondenserBlockEntity condenser && condenser.getSteam() > 0) {
                        world.addParticle(ParticleTypes.DRIPPING_WATER,
                                cx, cy + 0.3, cz, 0, -0.05, 0);
                    }
                }
            }
        }
    }

    private SteamPowerParticles() {}
}

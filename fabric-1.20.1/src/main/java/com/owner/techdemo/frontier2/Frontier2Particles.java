package com.owner.techdemo.frontier2;

import com.owner.techdemo.frontier2.entity.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * 1.2 Beta 1 build20a — 动态机械的可视化粒子（纯客户端）。
 *
 * 不依赖 BlockEntity 字段同步——用世界坐标 + 时间驱动动画，稳定且零网络开销。
 * 传送带：沿线移动的光点；能量管道：上浮的能量火花；
 * 旋转轴：绕轴旋转的火花；提取器：抽取烟雾。
 */
public final class Frontier2Particles {

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(Frontier2Particles::tick);
    }

    private static int counter = 0;

    private static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) return;
        if (++counter % 3 != 0) return; // 每 3 tick 发一次，省性能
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

                    if (be instanceof ConveyorBlockEntity conveyor) {
                        // 光点沿朝向从背面滑到正面
                        Direction f = conveyor.getFacing();
                        double phase = (t % 8) / 8.0;
                        double bx = cx - f.getOffsetX() * 0.5, bz = cz - f.getOffsetZ() * 0.5;
                        world.addParticle(ParticleTypes.GLOW,
                                bx + f.getOffsetX() * phase, cy + 0.35, bz + f.getOffsetZ() * phase,
                                0, 0.01, 0);
                    } else if (be instanceof EnergyPipeBlockEntity pipe) {
                        // 能量火花上浮 + 侧摆
                        double sway = Math.sin(t * 0.15 + pos.hashCode()) * 0.15;
                        world.addParticle(ParticleTypes.END_ROD,
                                cx + sway, cy, cz + Math.cos(t * 0.15) * 0.15,
                                0, 0.04, 0);
                    } else if (be instanceof RotaryShaftBlockEntity shaft) {
                        // 绕轴旋转的火花（角速度来自世界时间，视觉上就是轴在转）
                        float a = (float) (t * 0.25 + pos.hashCode() * 0.01);
                        double rx = Math.cos(a) * 0.35, rz = Math.sin(a) * 0.35;
                        world.addParticle(ParticleTypes.CRIT,
                                cx + rx, cy + Math.sin(a * 2) * 0.3, cz + rz,
                                0, 0, 0);
                    } else if (be instanceof ExtractorBlockEntity) {
                        world.addParticle(ParticleTypes.SMOKE,
                                cx, cy + 0.4, cz, 0, 0.02, 0);
                    }
                }
            }
        }
    }

    private Frontier2Particles() {}
}

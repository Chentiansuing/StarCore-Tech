package com.owner.techdemo.pa1;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Pre-Alpha 1 纯逻辑工具：爆炸、加热、抑制 */
public final class PA1Logic {

    private PA1Logic() {}

    /** 在世界坐标处制造爆炸（不生火） */
    public static void explode(World world, BlockPos pos, float power) {
        if (world.isClient) return;
        world.createExplosion(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                power, World.ExplosionSourceType.BLOCK);
    }

    /** 方块加热器：把正上方的冰变成水、雪变成空气、沙子变成玻璃 */
    public static void heatAbove(World world, BlockPos pos) {
        if (world.isClient) return;
        BlockPos above = pos.up();
        BlockState state = world.getBlockState(above);
        if (state.isOf(Blocks.ICE)) {
            world.setBlockState(above, Blocks.WATER.getDefaultState());
        } else if (state.isOf(Blocks.SNOW) || state.isOf(Blocks.SNOW_BLOCK)) {
            world.setBlockState(above, Blocks.AIR.getDefaultState());
        } else if (state.isOf(Blocks.SAND)) {
            world.setBlockState(above, Blocks.GLASS.getDefaultState());
        } else if (state.isOf(Blocks.COBBLESTONE)) {
            world.setBlockState(above, Blocks.STONE.getDefaultState());
        }
    }

    /** 拉绳：红石激活时记录一次触发事件（广播给附近玩家） */
    public static void markPull(World world, BlockPos pos) {
        if (world.isClient) return;
        net.minecraft.server.world.ServerWorld sw = (net.minecraft.server.world.ServerWorld) world;
        net.minecraft.text.Text msg = net.minecraft.text.Text.literal("[StarCore] 拉绳被触发 @ " + pos.getX() + "," + pos.getY() + "," + pos.getZ());
        sw.getServer().getPlayerManager().broadcast(msg, false);
    }

    /** 爆炸抑制器：给定范围内是否为激活的抑制器（供 Max-TNT 检查） */
    public static boolean hasSuppressorNear(World world, BlockPos pos, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockState s = world.getBlockState(pos.add(dx, dy, dz));
                    if (s.isOf(PA1Blocks.EXPLOSION_SUPPRESSOR)) return true;
                }
            }
        }
        return false;
    }
}

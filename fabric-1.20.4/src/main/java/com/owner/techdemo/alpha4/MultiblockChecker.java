package com.owner.techdemo.alpha4;

import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha 4 多方块结构检测 - 3x3x3 框架 + 核心 */
public final class MultiblockChecker {

    /** 检查以 pos 为中心、半径 r 的空心壳是否由 shell 方块构成 */
    public static boolean checkShell(World world, BlockPos pos, int r, Block shell) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    boolean onShell = Math.abs(dx) == r || Math.abs(dy) == r || Math.abs(dz) == r;
                    if (!onShell) continue;
                    if (!world.getBlockState(pos.add(dx, dy, dz)).isOf(shell)) return false;
                }
            }
        }
        return true;
    }

    /** 统计壳层方块数 */
    public static int countShell(World world, BlockPos pos, int r, Block shell) {
        int n = 0;
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    boolean onShell = Math.abs(dx) == r || Math.abs(dy) == r || Math.abs(dz) == r;
                    if (onShell && world.getBlockState(pos.add(dx,dy,dz)).isOf(shell)) n++;
                }
            }
        }
        return n;
    }

    private MultiblockChecker() {}
}

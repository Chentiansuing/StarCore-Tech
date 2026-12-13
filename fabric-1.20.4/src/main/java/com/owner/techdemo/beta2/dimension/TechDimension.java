package com.owner.techdemo.beta2.dimension;

import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Beta 2 科技维度 - 在主世界深层的专用"维度区域"（Y=-60），配返回锚点 */
public final class TechDimension {

    /** 维度层基准 Y（深层，避开正常挖矿） */
    public static final int DIMENSION_Y = -60;
    /** 传送落点 X/Z 偏移（远离原点） */
    public static final int ENTRY_X = 1000;
    public static final int ENTRY_Z = 1000;

    /** 进入维度：传送实体到专用区域 */
    public static void enter(World world, Entity entity) {
        if (!(world instanceof ServerWorld server)) return;
        BlockPos entry = new BlockPos(ENTRY_X, DIMENSION_Y, ENTRY_Z);
        entity.teleport(ENTRY_X + 0.5, DIMENSION_Y + 2, ENTRY_Z + 0.5);
        if (entity instanceof net.minecraft.entity.player.PlayerEntity player) {
            player.sendMessage(net.minecraft.text.Text.literal(
                    "§b[科技维度] §f欢迎来到 Future-Platform 深层维度！"), false);
            com.owner.techdemo.beta2.SystemBus.emit(
                    com.owner.techdemo.beta2.SystemBus.Event.DIMENSION_ENTERED,
                    world, entry, player, null);
        }
    }

    /** 返回主世界：传送到入口坐标 */
    public static void exit(World world, Entity entity) {
        if (!(world instanceof ServerWorld server)) return;
        entity.teleport(0.5, 64, 0.5);
        if (entity instanceof net.minecraft.entity.player.PlayerEntity player) {
            player.sendMessage(net.minecraft.text.Text.literal("§b[科技维度] §f已返回主世界"), false);
        }
    }

    /** 判断是否在维度区域内 */
    public static boolean inDimension(BlockPos pos) {
        return pos.getX() >= ENTRY_X - 32 && pos.getX() <= ENTRY_X + 32
                && pos.getZ() >= ENTRY_Z - 32 && pos.getZ() <= ENTRY_Z + 32
                && pos.getY() >= DIMENSION_Y - 10 && pos.getY() <= DIMENSION_Y + 20;
    }

    private TechDimension() {}
}

package com.owner.techdemo.alpha1;

import com.owner.techdemo.alpha1.entity.MachineBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** Alpha 1 纯逻辑：齿轮传动、吸附漏斗、清雪、水车判定 */
public final class Alpha1Logic {

    private Alpha1Logic() {}

    /** 齿轮传动：扫描相邻齿轮/传动轴，统计连通数量（机械网络规模） */
    public static int gearNetworkSize(World world, BlockPos pos) {
        int count = 0;
        for (Direction d : Direction.values()) {
            BlockState s = world.getBlockState(pos.add(d.getVector()));
            if (s.isOf(Alpha1Blocks.LARGE_GEAR) || s.isOf(Alpha1Blocks.POWER_AXLE)
                    || s.isOf(Alpha1Blocks.CRUSHER_WHEEL) || s.isOf(Alpha1Blocks.WATER_WHEEL)) {
                count++;
            }
        }
        return count;
    }

    /** 吸附漏斗：吸取半径 3 格内的掉落物进库存 */
    public static void vacuumTick(World world, BlockPos pos, net.minecraft.inventory.SimpleInventory inv) {
        if (world.isClient) return;
        Box box = new Box(pos.getX()-3, pos.getY()-1, pos.getZ()-3,
                pos.getX()+4, pos.getY()+2, pos.getZ()+4);
        for (ItemEntity item : world.getEntitiesByClass(ItemEntity.class, box, e -> true)) {
            net.minecraft.item.ItemStack remaining = inv.addStack(item.getStack().copy());
            item.setStack(remaining);
            if (remaining.isEmpty()) item.discard();
        }
    }

    /** 清雪车：清除半径 3 格内的雪/冰层 */
    public static void snowplowTick(World world, BlockPos pos) {
        if (world.isClient || world.getTime() % 20 != 0) return;
        for (int dx=-3; dx<=3; dx++) for (int dz=-3; dz<=3; dz++) {
            BlockPos p = pos.add(dx, 0, dz);
            BlockState s = world.getBlockState(p);
            if (s.isOf(Blocks.SNOW) || s.isOf(Blocks.SNOW_BLOCK)) {
                world.setBlockState(p, Blocks.AIR.getDefaultState());
            } else if (s.isOf(Blocks.ICE)) {
                world.setBlockState(p, Blocks.WATER.getDefaultState());
            }
        }
    }

    /** 连传动报：右击传动部件时提示网络规模 */
    public static void reportGear(World world, BlockPos pos, net.minecraft.entity.player.PlayerEntity player) {
        int n = gearNetworkSize(world, pos);
        player.sendMessage(Text.literal("§e[传动] 相邻机械部件: " + n + " 个"), false);
    }
}

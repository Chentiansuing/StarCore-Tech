package com.owner.techdemo.alpha1e.entity;

import com.owner.techdemo.alpha1e.Alpha1eBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** build203a: 转速/应力表 - 统计相邻传动部件，显示网络负载 */
public class StressGaugeBlockEntity extends BlockEntity {
    private int neighbors = 0;
    private int speed = 0;
    private int peak = 0;
    public StressGaugeBlockEntity(BlockPos pos, BlockState state) { super(Alpha1eBlockEntities.STRESS_GAUGE, pos, state); }
    public int getNeighbors() { return neighbors; }
    public int getSpeed() { return speed; }
    public int getPeak() { return peak; }
    public static void tick(World world, BlockPos pos, BlockState state, StressGaugeBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n = 0;
        for (Direction d : Direction.values()) {
            BlockPos p = pos.offset(d);
            String name = world.getBlockState(p).getBlock().getTranslationKey().toLowerCase();
            if (name.contains("gear") || name.contains("shaft") || name.contains("axle") || name.contains("cable")) n++;
        }
        be.neighbors = n;
        be.speed = Math.min(256, n * 16);
        if (be.speed > be.peak) be.peak = be.speed;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("neighbors", neighbors);
        nbt.putInt("speed", speed);
        nbt.putInt("peak", peak);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.neighbors = nbt.getInt("neighbors");
        this.speed = nbt.getInt("speed");
        this.peak = nbt.getInt("peak");
    }
}

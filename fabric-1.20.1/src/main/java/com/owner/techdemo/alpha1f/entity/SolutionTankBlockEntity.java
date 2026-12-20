package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build302a: 溶液槽 - 存储流体单位，支持注入/抽取（命令控制） */
public class SolutionTankBlockEntity extends BlockEntity {
    private int fluid = 0;
    private int capacity = 8000;
    private int transfers = 0;    public int getFluid() { return fluid; }
    public int getCapacity() { return capacity; }
    public int getTransfers() { return transfers; }
    public void inject(int amount) { this.fluid = Math.min(capacity, fluid + Math.max(0, amount)); this.transfers++; markDirty(); }
    public int extract(int amount) { int got = Math.min(fluid, Math.max(0, amount)); this.fluid -= got; this.transfers++; markDirty(); return got; }
    public SolutionTankBlockEntity(BlockPos pos, BlockState state) { super(Alpha1fBlockEntities.SOLUTION_TANK, pos, state); }

    public static void tick(World world, BlockPos pos, BlockState state, SolutionTankBlockEntity be) {
        if (world.isClient) return;
        // 被动：每 20t 微量蒸发损耗（模拟真实流体系统）
        if (world.getTime() % 200 == 0 && be.fluid > 0) { be.fluid -= 1; be.markDirty(); }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("fluid", fluid);
        nbt.putInt("capacity", capacity);
        nbt.putInt("transfers", transfers);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.fluid = nbt.getInt("fluid");
        this.capacity = nbt.getInt("capacity");
        this.transfers = nbt.getInt("transfers");
    }
}

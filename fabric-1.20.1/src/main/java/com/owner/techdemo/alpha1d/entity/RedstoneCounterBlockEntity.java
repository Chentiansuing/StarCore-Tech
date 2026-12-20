package com.owner.techdemo.alpha1d.entity;

import com.owner.techdemo.alpha1d.Alpha1dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build193a: 计数器 - 记录输入脉冲次数，达上限归零 */
public class RedstoneCounterBlockEntity extends BlockEntity {
    private int count = 0;
    private int limit = 15;
    private boolean wasPowered = false;
    private int cycles = 0;
    public RedstoneCounterBlockEntity(BlockPos pos, BlockState state) { super(Alpha1dBlockEntities.REDSTONE_COUNTER, pos, state); }
    public int getCount() { return count; }
    public int getLimit() { return limit; }
    public boolean getWasPowered() { return wasPowered; }
    public boolean isWasPowered() { return wasPowered; }
    public int getCycles() { return cycles; }
    public void setLimit(int v) { this.limit = v; markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, RedstoneCounterBlockEntity be) {
        if (world.isClient) return;
        int power = world.getReceivedRedstonePower(pos);
        if (power > 0 && !be.wasPowered) {
            be.count++;
            if (be.count > be.limit) be.count = 0;
        }
        be.wasPowered = power > 0;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("count", count);
        nbt.putInt("limit", limit);
        nbt.putBoolean("wasPowered", wasPowered);
        nbt.putInt("cycles", cycles);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.count = nbt.getInt("count");
        this.limit = nbt.getInt("limit");
        this.wasPowered = nbt.getBoolean("wasPowered");
        this.cycles = nbt.getInt("cycles");
    }
}

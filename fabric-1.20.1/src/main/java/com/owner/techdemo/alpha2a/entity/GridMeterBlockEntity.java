package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build15a: 智能电表 - 累计通过电量与峰值 */
public class GridMeterBlockEntity extends BlockEntity {
    private int total = 0;
    private int current = 0;
    private int peak = 0;
    private boolean resettable = true;
    public GridMeterBlockEntity(BlockPos pos, BlockState state) { super(Alpha2aBlockEntities.GRID_METER, pos, state); }
    public int getTotal() { return total; }
    public void setTotal(int v) { this.total = v; markDirty(); }
    public int getCurrent() { return current; }
    public void setCurrent(int v) { this.current = v; markDirty(); }
    public int getPeak() { return peak; }
    public void setPeak(int v) { this.peak = v; markDirty(); }
    public boolean getResettable() { return resettable; }
    public boolean isResettable() { return resettable; }
    public static void tick(World world, BlockPos pos, BlockState state, GridMeterBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.current = world.getReceivedRedstonePower(pos) * 16;
        be.total += be.current;
        if (be.current > be.peak) be.peak = be.current;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("total", total);
        nbt.putInt("current", current);
        nbt.putInt("peak", peak);
        nbt.putBoolean("resettable", resettable);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.total = nbt.getInt("total");
        this.current = nbt.getInt("current");
        this.peak = nbt.getInt("peak");
        this.resettable = nbt.getBoolean("resettable");
    }
}

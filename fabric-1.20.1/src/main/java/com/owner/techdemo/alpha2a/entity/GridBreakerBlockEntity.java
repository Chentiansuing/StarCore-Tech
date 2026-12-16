package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build15a: 断路器 - 电流超阈值自动跳闸，可复位 */
public class GridBreakerBlockEntity extends BlockEntity {
    private int limit = 240;
    private int current = 0;
    private boolean tripped = false;
    private int trips = 0;
    public GridBreakerBlockEntity(BlockPos pos, BlockState state) { super(Alpha2aBlockEntities.GRID_BREAKER, pos, state); }
    public int getLimit() { return limit; }
    public void setLimit(int v) { this.limit = v; markDirty(); }
    public int getCurrent() { return current; }
    public void setCurrent(int v) { this.current = v; markDirty(); }
    public boolean getTripped() { return tripped; }
    public boolean isTripped() { return tripped; }
    public void setTripped(boolean v) { this.tripped = v; markDirty(); }
    public int getTrips() { return trips; }
    public void setTrips(int v) { this.trips = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GridBreakerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        be.current = world.getReceivedRedstonePower(pos) * 16;
        if (be.current > be.limit && !be.tripped) { be.tripped = true; be.trips++; }
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("limit", limit);
        nbt.putInt("current", current);
        nbt.putBoolean("tripped", tripped);
        nbt.putInt("trips", trips);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.limit = nbt.getInt("limit");
        this.current = nbt.getInt("current");
        this.tripped = nbt.getBoolean("tripped");
        this.trips = nbt.getInt("trips");
    }
}

package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build51a: 内存模块 - 容量与读写统计 */
public class ComputeMemoryBlockEntity extends BlockEntity {
    private int capacity = 8192;
    private int used = 0;
    private int reads = 0;
    private int writes = 0;
    public ComputeMemoryBlockEntity(BlockPos pos, BlockState state) { super(Alpha2bBlockEntities.COMPUTE_MEMORY, pos, state); }
    public int getCapacity() { return capacity; }
    public void setCapacity(int v) { this.capacity = v; markDirty(); }
    public int getUsed() { return used; }
    public void setUsed(int v) { this.used = v; markDirty(); }
    public int getReads() { return reads; }
    public void setReads(int v) { this.reads = v; markDirty(); }
    public int getWrites() { return writes; }
    public void setWrites(int v) { this.writes = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, ComputeMemoryBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.reads += 32; be.writes += 16;
        be.used = Math.min(be.capacity, be.used + 8);
        if (be.used >= be.capacity) be.used = 0;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("capacity", capacity);
        nbt.putInt("used", used);
        nbt.putInt("reads", reads);
        nbt.putInt("writes", writes);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.capacity = nbt.getInt("capacity");
        this.used = nbt.getInt("used");
        this.reads = nbt.getInt("reads");
        this.writes = nbt.getInt("writes");
    }
}

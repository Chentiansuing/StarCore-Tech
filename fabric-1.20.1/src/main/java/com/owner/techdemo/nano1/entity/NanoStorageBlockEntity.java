package com.owner.techdemo.nano1.entity;

import com.owner.techdemo.nano1.Nano1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Alpha 1: 纳米存储阵列 - 高密度原子存储 */
public class NanoStorageBlockEntity extends BlockEntity {
    private int stored = 0;
    private int capacity = 1000000;
    private int used = 0;
    private boolean sealed = true;
    public NanoStorageBlockEntity(BlockPos pos, BlockState state) { super(Nano1BlockEntities.NANO_STORAGE, pos, state); }
    public int getStored() { return stored; }
    public void setStored(int v) { this.stored = v; markDirty(); }
    public int getCapacity() { return capacity; }
    public void setCapacity(int v) { this.capacity = v; markDirty(); }
    public int getUsed() { return used; }
    public void setUsed(int v) { this.used = v; markDirty(); }
    public boolean getSealed() { return sealed; }
    public boolean isSealed() { return sealed; }
    public void setSealed(boolean v) { this.sealed = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NanoStorageBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.stored = Math.min(be.capacity, be.stored + 1000);
        be.used = be.stored * 100 / be.capacity; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("stored", stored);
        nbt.putInt("capacity", capacity);
        nbt.putInt("used", used);
        nbt.putBoolean("sealed", sealed); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.stored = nbt.getInt("stored");
        this.capacity = nbt.getInt("capacity");
        this.used = nbt.getInt("used");
        this.sealed = nbt.getBoolean("sealed"); }
}

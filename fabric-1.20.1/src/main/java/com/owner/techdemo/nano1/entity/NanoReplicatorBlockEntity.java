package com.owner.techdemo.nano1.entity;

import com.owner.techdemo.nano1.Nano1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Alpha 1: 分子复制机 - 复制物品样本，统计复制次数与保真度 */
public class NanoReplicatorBlockEntity extends BlockEntity {
    private int copies = 0;
    private int fidelity = 99;
    private int energy = 100;
    private boolean stable = true;
    public NanoReplicatorBlockEntity(BlockPos pos, BlockState state) { super(Nano1BlockEntities.NANO_REPLICATOR, pos, state); }
    public int getCopies() { return copies; }
    public void setCopies(int v) { this.copies = v; markDirty(); }
    public int getFidelity() { return fidelity; }
    public void setFidelity(int v) { this.fidelity = v; markDirty(); }
    public int getEnergy() { return energy; }
    public void setEnergy(int v) { this.energy = v; markDirty(); }
    public boolean getStable() { return stable; }
    public boolean isStable() { return stable; }
    public void setStable(boolean v) { this.stable = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NanoReplicatorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.energy = Math.max(0, be.energy - 1);
        if (be.energy > 0) { be.copies++; be.fidelity = Math.max(80, be.fidelity - 1); be.stable = true; }
        else { be.energy = 100; be.stable = false; }
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("copies", copies);
        nbt.putInt("fidelity", fidelity);
        nbt.putInt("energy", energy);
        nbt.putBoolean("stable", stable); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.copies = nbt.getInt("copies");
        this.fidelity = nbt.getInt("fidelity");
        this.energy = nbt.getInt("energy");
        this.stable = nbt.getBoolean("stable"); }
}

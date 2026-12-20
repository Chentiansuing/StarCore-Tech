package com.owner.techdemo.nano1.entity;

import com.owner.techdemo.nano1.Nano1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Alpha 1: 纳米分解器 - 把物质拆解为原子并计数 */
public class NanoDisassemblerBlockEntity extends BlockEntity {
    private int atoms = 0;
    private int stored = 0;
    private int cycles = 0;
    private boolean active = false;
    public NanoDisassemblerBlockEntity(BlockPos pos, BlockState state) { super(Nano1BlockEntities.NANO_DISASSEMBLER, pos, state); }
    public int getAtoms() { return atoms; }
    public void setAtoms(int v) { this.atoms = v; markDirty(); }
    public int getStored() { return stored; }
    public void setStored(int v) { this.stored = v; markDirty(); }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NanoDisassemblerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.atoms += 32; be.stored = Math.min(1000000, be.stored + 32);
        be.cycles++; be.active = true; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("atoms", atoms);
        nbt.putInt("stored", stored);
        nbt.putInt("cycles", cycles);
        nbt.putBoolean("active", active); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.atoms = nbt.getInt("atoms");
        this.stored = nbt.getInt("stored");
        this.cycles = nbt.getInt("cycles");
        this.active = nbt.getBoolean("active"); }
}

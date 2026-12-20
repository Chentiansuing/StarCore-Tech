package com.owner.techdemo.nano1.entity;

import com.owner.techdemo.nano1.Nano1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Alpha 1: 纳米装配器 - 逐原子装配，统计装配进度与原子数 */
public class NanoAssemblerBlockEntity extends BlockEntity {
    private int atoms = 0;
    private int progress = 0;
    private int cycles = 0;
    private boolean running = false;
    public NanoAssemblerBlockEntity(BlockPos pos, BlockState state) { super(Nano1BlockEntities.NANO_ASSEMBLER, pos, state); }
    public int getAtoms() { return atoms; }
    public void setAtoms(int v) { this.atoms = v; markDirty(); }
    public int getProgress() { return progress; }
    public void setProgress(int v) { this.progress = v; markDirty(); }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public boolean getRunning() { return running; }
    public boolean isRunning() { return running; }
    public void setRunning(boolean v) { this.running = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NanoAssemblerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.atoms += 64; be.progress = (be.progress + 5) % 100; be.cycles++;
        be.running = true; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("atoms", atoms);
        nbt.putInt("progress", progress);
        nbt.putInt("cycles", cycles);
        nbt.putBoolean("running", running); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.atoms = nbt.getInt("atoms");
        this.progress = nbt.getInt("progress");
        this.cycles = nbt.getInt("cycles");
        this.running = nbt.getBoolean("running"); }
}

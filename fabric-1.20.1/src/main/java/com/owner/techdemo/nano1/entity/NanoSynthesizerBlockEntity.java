package com.owner.techdemo.nano1.entity;

import com.owner.techdemo.nano1.Nano1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Alpha 1: 纳米合成器 - 从元素合成化合物 */
public class NanoSynthesizerBlockEntity extends BlockEntity {
    private int synthesized = 0;
    private int elements = 8;
    private int energy = 100;
    private boolean running = false;
    public NanoSynthesizerBlockEntity(BlockPos pos, BlockState state) { super(Nano1BlockEntities.NANO_SYNTHESIZER, pos, state); }
    public int getSynthesized() { return synthesized; }
    public void setSynthesized(int v) { this.synthesized = v; markDirty(); }
    public int getElements() { return elements; }
    public void setElements(int v) { this.elements = v; markDirty(); }
    public int getEnergy() { return energy; }
    public void setEnergy(int v) { this.energy = v; markDirty(); }
    public boolean getRunning() { return running; }
    public boolean isRunning() { return running; }
    public void setRunning(boolean v) { this.running = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NanoSynthesizerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        if (be.energy > 0) { be.energy -= 2; be.synthesized += be.elements; be.running = true; }
        else { be.energy = 100; be.running = false; }
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("synthesized", synthesized);
        nbt.putInt("elements", elements);
        nbt.putInt("energy", energy);
        nbt.putBoolean("running", running); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.synthesized = nbt.getInt("synthesized");
        this.elements = nbt.getInt("elements");
        this.energy = nbt.getInt("energy");
        this.running = nbt.getBoolean("running"); }
}

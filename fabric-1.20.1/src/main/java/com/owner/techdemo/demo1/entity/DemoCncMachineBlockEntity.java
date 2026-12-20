package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Demo 1: CNC 加工中心 - 精密加工，计数与精度 */
public class DemoCncMachineBlockEntity extends BlockEntity {
    private int processed = 0;
    private int precision = 99;
    private int tools = 8;
    private boolean running = false;
    public DemoCncMachineBlockEntity(BlockPos pos, BlockState state) { super(Demo1BlockEntities.DEMO_CNC_MACHINE, pos, state); }
    public int getProcessed() { return processed; }
    public void setProcessed(int v) { this.processed = v; markDirty(); }
    public int getPrecision() { return precision; }
    public void setPrecision(int v) { this.precision = v; markDirty(); }
    public int getTools() { return tools; }
    public void setTools(int v) { this.tools = v; markDirty(); }
    public boolean getRunning() { return running; }
    public boolean isRunning() { return running; }
    public void setRunning(boolean v) { this.running = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DemoCncMachineBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.processed += be.tools; be.precision = Math.max(50, Math.min(100, be.precision));
        be.running = be.tools > 0; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("processed", processed);
        nbt.putInt("precision", precision);
        nbt.putInt("tools", tools);
        nbt.putBoolean("running", running); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.processed = nbt.getInt("processed");
        this.precision = nbt.getInt("precision");
        this.tools = nbt.getInt("tools");
        this.running = nbt.getBoolean("running"); }
}

package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Demo 1: 自动装配机 - 逐件装配，统计产出与速度 */
public class DemoAssemblyMachineBlockEntity extends BlockEntity {
    private int assembled = 0;
    private int speed = 20;
    private int queue = 0;
    private boolean running = false;
    public DemoAssemblyMachineBlockEntity(BlockPos pos, BlockState state) { super(Demo1BlockEntities.DEMO_ASSEMBLY_MACHINE, pos, state); }
    public int getAssembled() { return assembled; }
    public void setAssembled(int v) { this.assembled = v; markDirty(); }
    public int getSpeed() { return speed; }
    public void setSpeed(int v) { this.speed = v; markDirty(); }
    public int getQueue() { return queue; }
    public void setQueue(int v) { this.queue = v; markDirty(); }
    public boolean getRunning() { return running; }
    public boolean isRunning() { return running; }
    public void setRunning(boolean v) { this.running = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DemoAssemblyMachineBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        if (be.queue > 0) { be.queue--; be.assembled++; be.running = true; }
        else { be.queue = be.speed; be.running = false; }
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("assembled", assembled);
        nbt.putInt("speed", speed);
        nbt.putInt("queue", queue);
        nbt.putBoolean("running", running); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.assembled = nbt.getInt("assembled");
        this.speed = nbt.getInt("speed");
        this.queue = nbt.getInt("queue");
        this.running = nbt.getBoolean("running"); }
}

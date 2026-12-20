package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Demo 1: AGV 调度器 - 无人搬运车调度与任务计数 */
public class DemoAgvDispatcherBlockEntity extends BlockEntity {
    private int tasks = 0;
    private int completed = 0;
    private int fleet = 4;
    private boolean online = true;
    public DemoAgvDispatcherBlockEntity(BlockPos pos, BlockState state) { super(Demo1BlockEntities.DEMO_AGV_DISPATCHER, pos, state); }
    public int getTasks() { return tasks; }
    public void setTasks(int v) { this.tasks = v; markDirty(); }
    public int getCompleted() { return completed; }
    public void setCompleted(int v) { this.completed = v; markDirty(); }
    public int getFleet() { return fleet; }
    public void setFleet(int v) { this.fleet = v; markDirty(); }
    public boolean getOnline() { return online; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean v) { this.online = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DemoAgvDispatcherBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        if (be.tasks > 0) { be.tasks--; be.completed++; }
        else be.tasks = be.fleet;
        be.online = true; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("tasks", tasks);
        nbt.putInt("completed", completed);
        nbt.putInt("fleet", fleet);
        nbt.putBoolean("online", online); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.tasks = nbt.getInt("tasks");
        this.completed = nbt.getInt("completed");
        this.fleet = nbt.getInt("fleet");
        this.online = nbt.getBoolean("online"); }
}

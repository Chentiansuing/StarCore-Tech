package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 机器人 - 执行任务队列，统计完成任务与工作效率 */
public class RobotBlockEntity extends BlockEntity {
    private int tasks = 0;
    private int completed = 0;
    private int battery = 100;
    private boolean working = false;
    public RobotBlockEntity(BlockPos pos, BlockState state) { super(P13BlockEntities.ROBOT, pos, state); }
    public int getTasks() { return tasks; }
    public void setTasks(int v) { this.tasks = v; markDirty(); }
    public int getCompleted() { return completed; }
    public void setCompleted(int v) { this.completed = v; markDirty(); }
    public int getBattery() { return battery; }
    public void setBattery(int v) { this.battery = v; markDirty(); }
    public boolean getWorking() { return working; }
    public boolean isWorking() { return working; }
    public void setWorking(boolean v) { this.working = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, RobotBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        if (be.getBattery()>0) {
            if (be.getTasks()>0) { be.setTasks(be.getTasks()-1); be.setCompleted(be.getCompleted()+1); be.setWorking(true); }
            else be.setWorking(false);
            be.setBattery(Math.max(0,be.getBattery()-1)); }
        else be.setWorking(false);
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("tasks", tasks);
        nbt.putInt("completed", completed);
        nbt.putInt("battery", battery);
        nbt.putBoolean("working", working); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.tasks = nbt.getInt("tasks");
        this.completed = nbt.getInt("completed");
        this.battery = nbt.getInt("battery");
        this.working = nbt.getBoolean("working"); }
}

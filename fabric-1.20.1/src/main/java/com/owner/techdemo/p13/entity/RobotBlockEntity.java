package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 Prototype 2: 机器人 —— 真自动挖掘。
 * 每 20 tick 用 breakBlock 挖面前一格方块（带掉落），消耗电量，
 * 统计真实挖掘次数。tasks=剩余可挖次数（0 表示不限）。
 */
public class RobotBlockEntity extends BlockEntity {
    private int tasks = 0;
    private int completed = 0;
    private int battery = 100;
    private boolean working = false;
    private int facing = 0;

    public RobotBlockEntity(BlockPos pos, BlockState state) { super(P13BlockEntities.ROBOT, pos, state); }
    public int getTasks() { return tasks; }
    public void setTasks(int v) { this.tasks = v; markDirty(); }
    public int getCompleted() { return completed; }
    public void setCompleted(int v) { this.completed = v; markDirty(); }
    public int getBattery() { return battery; }
    public void setBattery(int v) { this.battery = v; markDirty(); }
    public boolean isWorking() { return working; }
    public void setWorking(boolean v) { this.working = v; markDirty(); }
    public Direction facing() { return Direction.values()[Math.floorMod(facing, 6)]; }

    public static void tick(World world, BlockPos pos, BlockState state, RobotBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        if (be.battery <= 0) { be.setWorking(false); return; }
        if (be.tasks > 0 && be.completed >= be.tasks) { be.setWorking(false); return; }

        BlockPos target = pos.offset(be.facing());
        BlockState bs = world.getBlockState(target);
        if (bs.isAir() || bs.getHardness(world, target) < 0 || world.getBlockEntity(target) != null) {
            be.setWorking(false);
            return;
        }
        if (world instanceof ServerWorld sw) {
            boolean ok = sw.breakBlock(target, true);
            if (ok) {
                be.completed++;
                be.battery = Math.max(0, be.battery - 1);
                be.setWorking(true);
                be.markDirty();
                return;
            }
        }
        be.setWorking(false);
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("tasks", tasks); nbt.putInt("completed", completed);
        nbt.putInt("battery", battery); nbt.putBoolean("working", working);
        nbt.putInt("facing", facing);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        tasks = nbt.getInt("tasks"); completed = nbt.getInt("completed");
        battery = nbt.getInt("battery"); working = nbt.getBoolean("working");
        facing = nbt.getInt("facing");
    }
}

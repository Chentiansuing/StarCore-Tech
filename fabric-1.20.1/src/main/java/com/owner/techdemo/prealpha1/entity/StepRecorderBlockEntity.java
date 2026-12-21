package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** 1.3 build43a: 步骤记录器 —— 真检测周围玩家移动距离 + 真读红石脉冲 */
public class StepRecorderBlockEntity extends BlockEntity {
    private int steps = 0;
    private int pulses = 0;
    private int lastStep = 0;
    private boolean recording = true;
    private final Map<UUID, net.minecraft.util.math.Vec3d> lastPos = new HashMap<>();
    private int prevPower = 0;

    public StepRecorderBlockEntity(BlockPos pos, BlockState state) { super(PreAlpha1BlockEntities.STEP_RECORDER, pos, state); }
    public int getSteps() { return steps; }
    public void setSteps(int v) { this.steps = v; markDirty(); }
    public int getPulses() { return pulses; }
    public void setPulses(int v) { this.pulses = v; markDirty(); }
    public int getLastStep() { return lastStep; }
    public void setLastStep(int v) { this.lastStep = v; markDirty(); }
    public boolean getRecording() { return recording; }
    public boolean isRecording() { return recording; }
    public void setRecording(boolean v) { this.recording = v; markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, StepRecorderBlockEntity be) {
        if (world.isClient) return;
        // 红石脉冲：检测上升沿
        int power = world.getEmittedRedstonePower(pos, net.minecraft.util.math.Direction.UP);
        if (power > 0 && be.prevPower == 0) { be.pulses++; be.markDirty(); }
        be.prevPower = power;
        if (!be.recording || world.getTime() % 10 != 0) return;
        // 真检测周围 8 格玩家的移动距离
        Box box = new Box(pos).expand(8);
        for (PlayerEntity p : world.getEntitiesByClass(PlayerEntity.class, box, e -> true)) {
            net.minecraft.util.math.Vec3d now = p.getPos();
            net.minecraft.util.math.Vec3d prev = be.lastPos.get(p.getUuid());
            if (prev != null) {
                double moved = now.distanceTo(prev);
                if (moved > 0.05 && moved < 5.0) { // 过滤传送（单 tick 移动过大）
                    int s = (int) moved;
                    be.steps += s;
                    be.lastStep = s;
                    be.markDirty();
                }
            }
            be.lastPos.put(p.getUuid(), now);
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("steps", steps); nbt.putInt("pulses", pulses);
        nbt.putInt("lastStep", lastStep); nbt.putBoolean("recording", recording);
        nbt.putInt("prevPower", prevPower);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        steps = nbt.getInt("steps"); pulses = nbt.getInt("pulses");
        lastStep = nbt.getInt("lastStep"); recording = nbt.getBoolean("recording");
        prevPower = nbt.getInt("prevPower");
    }
}

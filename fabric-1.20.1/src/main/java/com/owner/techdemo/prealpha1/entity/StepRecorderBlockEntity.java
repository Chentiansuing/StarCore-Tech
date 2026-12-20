package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Pre-Alpha 1 build 11a: 步骤记录器 - 记录附近玩家行走步数与红石脉冲步骤 */
public class StepRecorderBlockEntity extends BlockEntity {
    private int steps = 0;
    private int pulses = 0;
    private int lastStep = 0;
    private boolean recording = true;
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
        if (world.getTime() % 20 != 0) return;
        if (be.isRecording()) {
            int rs = world.getEmittedRedstonePower(pos.down(), net.minecraft.util.math.Direction.DOWN);
            if (rs>0) be.setPulses(be.getPulses()+1);
            int n = world.getEntitiesByClass(net.minecraft.entity.player.PlayerEntity.class,
                net.minecraft.util.math.Box.of(pos.toCenterPos(),6,3,6), e -> true).size();
            if (n>0) { be.setSteps(be.getSteps()+n); be.setLastStep(n); }
        }
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("steps", steps);
        nbt.putInt("pulses", pulses);
        nbt.putInt("lastStep", lastStep);
        nbt.putBoolean("recording", recording); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.steps = nbt.getInt("steps");
        this.pulses = nbt.getInt("pulses");
        this.lastStep = nbt.getInt("lastStep");
        this.recording = nbt.getBoolean("recording"); }
}

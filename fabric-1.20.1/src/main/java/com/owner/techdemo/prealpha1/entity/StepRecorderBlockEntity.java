/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class StepRecorderBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int steps = 0;
    private int pulses = 0;
    private int lastStep = 0;
    private boolean recording = true;
    private final Map<UUID, net.minecraft.util.math.Vec3d> lastPos = new HashMap<UUID, net.minecraft.util.math.Vec3d>();
    private int prevPower = 0;

    public StepRecorderBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(PreAlpha1BlockEntities.STEP_RECORDER, pos, state);
    }

    public int getSteps() {
        return this.steps;
    }

    public void setSteps(int v) {
        this.steps = v;
        this.markDirty();
    }

    public int getPulses() {
        return this.pulses;
    }

    public void setPulses(int v) {
        this.pulses = v;
        this.markDirty();
    }

    public int getLastStep() {
        return this.lastStep;
    }

    public void setLastStep(int v) {
        this.lastStep = v;
        this.markDirty();
    }

    public boolean getRecording() {
        return this.recording;
    }

    public boolean isRecording() {
        return this.recording;
    }

    public void setRecording(boolean v) {
        this.recording = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, StepRecorderBlockEntity be) {
        if (world.isClient) {
            return;
        }
        int power = world.getEmittedRedstonePower(pos, net.minecraft.util.math.Direction.UP);
        if (power > 0 && be.prevPower == 0) {
            ++be.pulses;
            be.markDirty();
        }
        be.prevPower = power;
        if (!be.recording || world.getTime() % 10L != 0L) {
            return;
        }
        net.minecraft.util.math.Box box = new net.minecraft.util.math.Box(pos).expand(8.0);
        for (net.minecraft.entity.player.PlayerEntity p : world.getEntitiesByClass(net.minecraft.entity.player.PlayerEntity.class, box, e -> true)) {
            double moved;
            net.minecraft.util.math.Vec3d now = p.getPos();
            net.minecraft.util.math.Vec3d prev = be.lastPos.get(p.getUuid());
            if (prev != null && (moved = now.distanceTo(prev)) > 0.05 && moved < 5.0) {
                int s = (int)moved;
                be.steps += s;
                be.lastStep = s;
                be.markDirty();
            }
            be.lastPos.put(p.getUuid(), now);
        }
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("steps", this.steps);
        nbt.putInt("pulses", this.pulses);
        nbt.putInt("lastStep", this.lastStep);
        nbt.putBoolean("recording", this.recording);
        nbt.putInt("prevPower", this.prevPower);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.steps = nbt.getInt("steps");
        this.pulses = nbt.getInt("pulses");
        this.lastStep = nbt.getInt("lastStep");
        this.recording = nbt.getBoolean("recording");
        this.prevPower = nbt.getInt("prevPower");
    }
}


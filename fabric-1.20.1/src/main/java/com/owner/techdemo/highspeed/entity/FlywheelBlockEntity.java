/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.highspeed.entity;

import com.owner.techdemo.api.IRotarySource;
import com.owner.techdemo.highspeed.HighSpeedBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class FlywheelBlockEntity
extends net.minecraft.block.entity.BlockEntity
implements IRotarySource {
    private float rpm = 0.0f;
    private float sourceRpm = 0.0f;
    private float angle = 0.0f;
    private int stored = 0;

    public FlywheelBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(HighSpeedBlockEntities.FLYWHEEL, pos, state);
    }

    @Override
    public float getOutputRpm() {
        return this.rpm;
    }

    public float getAngle() {
        return this.angle;
    }

    public boolean isRunning() {
        return this.rpm > 0.01f;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, FlywheelBlockEntity be) {
        if (world.isClient) {
            return;
        }
        float src = 0.0f;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            net.minecraft.block.entity.BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof IRotarySource) {
                IRotarySource s = (IRotarySource)n;
                if (n != be) {
                    src = Math.max(src, s.getOutputRpm());
                }
            }
            if (!(n instanceof FlywheelBlockEntity) || n == be) continue;
            src = Math.max(src, ((FlywheelBlockEntity)n).rpm * 0.9f);
        }
        be.sourceRpm = src;
        float target = be.sourceRpm;
        if (target < be.rpm) {
            target = be.rpm * 0.97f;
        }
        be.rpm += (target - be.rpm) * 0.1f;
        be.stored = (int)(be.rpm * 100.0f);
        be.angle = (be.angle + be.rpm * 16.0f) % 360.0f;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putFloat("rpm", this.rpm);
        nbt.putFloat("angle", this.angle);
        nbt.putInt("stored", this.stored);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.rpm = nbt.getFloat("rpm");
        this.angle = nbt.getFloat("angle");
        this.stored = nbt.getInt("stored");
    }
}


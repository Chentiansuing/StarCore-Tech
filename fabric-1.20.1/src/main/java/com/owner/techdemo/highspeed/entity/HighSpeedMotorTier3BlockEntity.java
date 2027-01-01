/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.highspeed.entity;

import com.owner.techdemo.api.IRotarySource;
import com.owner.techdemo.highspeed.HighSpeedBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class HighSpeedMotorTier3BlockEntity
extends net.minecraft.block.entity.BlockEntity
implements IRotarySource {
    private float rpm = 0.0f;
    private float angle = 0.0f;
    private int runtime = 0;

    public HighSpeedMotorTier3BlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(HighSpeedBlockEntities.MOTOR_T3, pos, state);
    }

    @Override
    public float getOutputRpm() {
        return this.rpm;
    }

    public float getAngle() {
        return this.angle;
    }

    public int getRuntime() {
        return this.runtime;
    }

    public boolean isRunning() {
        return this.rpm > 0.01f;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, HighSpeedMotorTier3BlockEntity be) {
        if (world.isClient) {
            return;
        }
        int power = world.getReceivedRedstonePower(pos);
        float drive = power > 0 ? (float)power / 15.0f : 0.0f;
        float target = 4.2f * drive;
        be.rpm += (target - be.rpm) * 0.08f;
        if (be.rpm < 0.01f) {
            be.rpm = 0.0f;
        }
        be.angle = (be.angle + be.rpm * 20.0f) % 360.0f;
        if (be.rpm > 0.01f) {
            ++be.runtime;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putFloat("rpm", this.rpm);
        nbt.putFloat("angle", this.angle);
        nbt.putInt("runtime", this.runtime);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.rpm = nbt.getFloat("rpm");
        this.angle = nbt.getFloat("angle");
        this.runtime = nbt.getInt("runtime");
    }
}


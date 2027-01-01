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
package com.owner.techdemo.dev1.entity;

import com.owner.techdemo.dev1.Dev1BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class DevMotorTier3BlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int rpm = 0;
    private int torque = 60;
    private int load = 0;
    private boolean running = false;

    public DevMotorTier3BlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Dev1BlockEntities.DEV_MOTOR_TIER3, pos, state);
    }

    public int getRpm() {
        return this.rpm;
    }

    public void setRpm(int v) {
        this.rpm = v;
        this.markDirty();
    }

    public int getTorque() {
        return this.torque;
    }

    public void setTorque(int v) {
        this.torque = v;
        this.markDirty();
    }

    public int getLoad() {
        return this.load;
    }

    public void setLoad(int v) {
        this.load = v;
        this.markDirty();
    }

    public boolean getRunning() {
        return this.running;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void setRunning(boolean v) {
        this.running = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DevMotorTier3BlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.rpm = Math.min(4000, be.rpm + 200);
        be.torque = 60;
        be.load = be.rpm / 10;
        be.running = be.rpm > 0;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("rpm", this.rpm);
        nbt.putInt("torque", this.torque);
        nbt.putInt("load", this.load);
        nbt.putBoolean("running", this.running);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.rpm = nbt.getInt("rpm");
        this.torque = nbt.getInt("torque");
        this.load = nbt.getInt("load");
        this.running = nbt.getBoolean("running");
    }
}


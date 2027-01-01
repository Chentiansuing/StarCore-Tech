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
package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.api.IRotarySource;
import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class DriveShaftBlockEntity
extends net.minecraft.block.entity.BlockEntity
implements IRotarySource {
    private int rpm = 0;
    private int torque = 0;
    private int transmitted = 0;
    private boolean active = false;

    public DriveShaftBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(PreAlpha1BlockEntities.DRIVE_SHAFT, pos, state);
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

    public int getTransmitted() {
        return this.transmitted;
    }

    public void setTransmitted(int v) {
        this.transmitted = v;
        this.markDirty();
    }

    public boolean getActive() {
        return this.active;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean v) {
        this.active = v;
        this.markDirty();
    }

    @Override
    public float getOutputRpm() {
        return (float)this.rpm / 20.0f;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DriveShaftBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 4L != 0L) {
            return;
        }
        int best = 0;
        int fromDir = -1;
        for (int i = 0; i < 6; ++i) {
            DriveShaftBlockEntity ds;
            IRotarySource rs;
            net.minecraft.util.math.Direction d = net.minecraft.util.math.Direction.values()[i];
            net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.offset(d));
            float src = 0.0f;
            if (e instanceof IRotarySource && (rs = (IRotarySource)e).isOutputting() && !(e instanceof DriveShaftBlockEntity)) {
                src = rs.getOutputRpm() * 20.0f;
            } else if (e instanceof DriveShaftBlockEntity && (ds = (DriveShaftBlockEntity)e) != be) {
                src = ds.rpm - 2;
            }
            if (!(src > (float)best)) continue;
            best = (int)src;
            fromDir = i;
        }
        int newRpm = Math.max(0, best);
        if (newRpm != be.rpm) {
            be.rpm = newRpm;
            be.markDirty();
        }
        be.active = be.rpm > 0;
        int load = 0;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            DriveShaftBlockEntity ds;
            net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.offset(d));
            if (!(e instanceof DriveShaftBlockEntity) || (ds = (DriveShaftBlockEntity)e) == be || ds.rpm >= be.rpm) continue;
            ++load;
        }
        be.torque = load * 4;
        if (be.active) {
            ++be.transmitted;
        }
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("rpm", this.rpm);
        nbt.putInt("torque", this.torque);
        nbt.putInt("transmitted", this.transmitted);
        nbt.putBoolean("active", this.active);
        this.writeRotaryNbt(nbt);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.rpm = nbt.getInt("rpm");
        this.torque = nbt.getInt("torque");
        this.transmitted = nbt.getInt("transmitted");
        this.active = nbt.getBoolean("active");
        this.readRotaryNbt(nbt);
    }
}


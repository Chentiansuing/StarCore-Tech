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
package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class AltimeterBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int altitude = 0;
    private int peak = -999;
    private int samples = 0;

    public AltimeterBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(P13BlockEntities.ALTIMETER, pos, state);
    }

    public int getAltitude() {
        return this.altitude;
    }

    public void setAltitude(int v) {
        this.altitude = v;
        this.markDirty();
    }

    public int getPeak() {
        return this.peak;
    }

    public void setPeak(int v) {
        this.peak = v;
        this.markDirty();
    }

    public int getSamples() {
        return this.samples;
    }

    public void setSamples(int v) {
        this.samples = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, AltimeterBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.setAltitude(pos.getY());
        be.setPeak(Math.max(be.getPeak(), pos.getY()));
        be.setSamples(be.getSamples() + 1);
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("altitude", this.altitude);
        nbt.putInt("peak", this.peak);
        nbt.putInt("samples", this.samples);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.altitude = nbt.getInt("altitude");
        this.peak = nbt.getInt("peak");
        this.samples = nbt.getInt("samples");
    }
}


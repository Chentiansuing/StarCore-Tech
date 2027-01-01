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
package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class GridMeterBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int total = 0;
    private int current = 0;
    private int peak = 0;
    private boolean resettable = true;

    public GridMeterBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2aBlockEntities.GRID_METER, pos, state);
    }

    public int getTotal() {
        return this.total;
    }

    public void setTotal(int v) {
        this.total = v;
        this.markDirty();
    }

    public int getCurrent() {
        return this.current;
    }

    public void setCurrent(int v) {
        this.current = v;
        this.markDirty();
    }

    public int getPeak() {
        return this.peak;
    }

    public void setPeak(int v) {
        this.peak = v;
        this.markDirty();
    }

    public boolean getResettable() {
        return this.resettable;
    }

    public boolean isResettable() {
        return this.resettable;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, GridMeterBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.current = world.getReceivedRedstonePower(pos) * 16;
        be.total += be.current;
        if (be.current > be.peak) {
            be.peak = be.current;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("total", this.total);
        nbt.putInt("current", this.current);
        nbt.putInt("peak", this.peak);
        nbt.putBoolean("resettable", this.resettable);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.total = nbt.getInt("total");
        this.current = nbt.getInt("current");
        this.peak = nbt.getInt("peak");
        this.resettable = nbt.getBoolean("resettable");
    }
}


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

public class GridBreakerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int limit = 240;
    private int current = 0;
    private boolean tripped = false;
    private int trips = 0;

    public GridBreakerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2aBlockEntities.GRID_BREAKER, pos, state);
    }

    public int getLimit() {
        return this.limit;
    }

    public void setLimit(int v) {
        this.limit = v;
        this.markDirty();
    }

    public int getCurrent() {
        return this.current;
    }

    public void setCurrent(int v) {
        this.current = v;
        this.markDirty();
    }

    public boolean getTripped() {
        return this.tripped;
    }

    public boolean isTripped() {
        return this.tripped;
    }

    public void setTripped(boolean v) {
        this.tripped = v;
        this.markDirty();
    }

    public int getTrips() {
        return this.trips;
    }

    public void setTrips(int v) {
        this.trips = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, GridBreakerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        be.current = world.getReceivedRedstonePower(pos) * 16;
        if (be.current > be.limit && !be.tripped) {
            be.tripped = true;
            ++be.trips;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("limit", this.limit);
        nbt.putInt("current", this.current);
        nbt.putBoolean("tripped", this.tripped);
        nbt.putInt("trips", this.trips);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.limit = nbt.getInt("limit");
        this.current = nbt.getInt("current");
        this.tripped = nbt.getBoolean("tripped");
        this.trips = nbt.getInt("trips");
    }
}


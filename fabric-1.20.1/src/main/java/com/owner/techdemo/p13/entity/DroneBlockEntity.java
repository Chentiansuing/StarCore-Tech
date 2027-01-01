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

public class DroneBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int flightTicks = 0;
    private int distance = 0;
    private int patrols = 0;
    private boolean online = true;

    public DroneBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(P13BlockEntities.DRONE, pos, state);
    }

    public int getFlightTicks() {
        return this.flightTicks;
    }

    public void setFlightTicks(int v) {
        this.flightTicks = v;
        this.markDirty();
    }

    public int getDistance() {
        return this.distance;
    }

    public void setDistance(int v) {
        this.distance = v;
        this.markDirty();
    }

    public int getPatrols() {
        return this.patrols;
    }

    public void setPatrols(int v) {
        this.patrols = v;
        this.markDirty();
    }

    public boolean getOnline() {
        return this.online;
    }

    public boolean isOnline() {
        return this.online;
    }

    public void setOnline(boolean v) {
        this.online = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DroneBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        if (be.isOnline()) {
            be.setFlightTicks(be.getFlightTicks() + 1);
            be.setDistance(be.getDistance() + 1);
            if (be.getFlightTicks() % 100 == 0) {
                be.setPatrols(be.getPatrols() + 1);
            }
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("flightTicks", this.flightTicks);
        nbt.putInt("distance", this.distance);
        nbt.putInt("patrols", this.patrols);
        nbt.putBoolean("online", this.online);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.flightTicks = nbt.getInt("flightTicks");
        this.distance = nbt.getInt("distance");
        this.patrols = nbt.getInt("patrols");
        this.online = nbt.getBoolean("online");
    }
}


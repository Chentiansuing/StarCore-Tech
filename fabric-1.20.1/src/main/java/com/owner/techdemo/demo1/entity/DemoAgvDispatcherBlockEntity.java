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
package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class DemoAgvDispatcherBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int tasks = 0;
    private int completed = 0;
    private int fleet = 4;
    private boolean online = true;

    public DemoAgvDispatcherBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Demo1BlockEntities.DEMO_AGV_DISPATCHER, pos, state);
    }

    public int getTasks() {
        return this.tasks;
    }

    public void setTasks(int v) {
        this.tasks = v;
        this.markDirty();
    }

    public int getCompleted() {
        return this.completed;
    }

    public void setCompleted(int v) {
        this.completed = v;
        this.markDirty();
    }

    public int getFleet() {
        return this.fleet;
    }

    public void setFleet(int v) {
        this.fleet = v;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DemoAgvDispatcherBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        if (be.tasks > 0) {
            --be.tasks;
            ++be.completed;
        } else {
            be.tasks = be.fleet;
        }
        be.online = true;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("tasks", this.tasks);
        nbt.putInt("completed", this.completed);
        nbt.putInt("fleet", this.fleet);
        nbt.putBoolean("online", this.online);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.tasks = nbt.getInt("tasks");
        this.completed = nbt.getInt("completed");
        this.fleet = nbt.getInt("fleet");
        this.online = nbt.getBoolean("online");
    }
}


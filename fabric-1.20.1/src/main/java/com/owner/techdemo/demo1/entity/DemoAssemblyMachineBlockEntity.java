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

public class DemoAssemblyMachineBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int assembled = 0;
    private int speed = 20;
    private int queue = 0;
    private boolean running = false;

    public DemoAssemblyMachineBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Demo1BlockEntities.DEMO_ASSEMBLY_MACHINE, pos, state);
    }

    public int getAssembled() {
        return this.assembled;
    }

    public void setAssembled(int v) {
        this.assembled = v;
        this.markDirty();
    }

    public int getSpeed() {
        return this.speed;
    }

    public void setSpeed(int v) {
        this.speed = v;
        this.markDirty();
    }

    public int getQueue() {
        return this.queue;
    }

    public void setQueue(int v) {
        this.queue = v;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DemoAssemblyMachineBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        if (be.queue > 0) {
            --be.queue;
            ++be.assembled;
            be.running = true;
        } else {
            be.queue = be.speed;
            be.running = false;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("assembled", this.assembled);
        nbt.putInt("speed", this.speed);
        nbt.putInt("queue", this.queue);
        nbt.putBoolean("running", this.running);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.assembled = nbt.getInt("assembled");
        this.speed = nbt.getInt("speed");
        this.queue = nbt.getInt("queue");
        this.running = nbt.getBoolean("running");
    }
}


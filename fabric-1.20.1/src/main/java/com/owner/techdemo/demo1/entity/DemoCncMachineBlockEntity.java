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

public class DemoCncMachineBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int processed = 0;
    private int precision = 99;
    private int tools = 8;
    private boolean running = false;

    public DemoCncMachineBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Demo1BlockEntities.DEMO_CNC_MACHINE, pos, state);
    }

    public int getProcessed() {
        return this.processed;
    }

    public void setProcessed(int v) {
        this.processed = v;
        this.markDirty();
    }

    public int getPrecision() {
        return this.precision;
    }

    public void setPrecision(int v) {
        this.precision = v;
        this.markDirty();
    }

    public int getTools() {
        return this.tools;
    }

    public void setTools(int v) {
        this.tools = v;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DemoCncMachineBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.processed += be.tools;
        be.precision = Math.max(50, Math.min(100, be.precision));
        be.running = be.tools > 0;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("processed", this.processed);
        nbt.putInt("precision", this.precision);
        nbt.putInt("tools", this.tools);
        nbt.putBoolean("running", this.running);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.processed = nbt.getInt("processed");
        this.precision = nbt.getInt("precision");
        this.tools = nbt.getInt("tools");
        this.running = nbt.getBoolean("running");
    }
}


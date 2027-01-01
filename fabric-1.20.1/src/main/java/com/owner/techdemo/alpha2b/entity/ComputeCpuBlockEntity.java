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
package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class ComputeCpuBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int instructions = 0;
    private int temperature = 20;
    private int cores = 4;
    private boolean throttled = false;

    public ComputeCpuBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2bBlockEntities.COMPUTE_CPU, pos, state);
    }

    public int getInstructions() {
        return this.instructions;
    }

    public void setInstructions(int v) {
        this.instructions = v;
        this.markDirty();
    }

    public int getTemperature() {
        return this.temperature;
    }

    public void setTemperature(int v) {
        this.temperature = v;
        this.markDirty();
    }

    public int getCores() {
        return this.cores;
    }

    public void setCores(int v) {
        this.cores = v;
        this.markDirty();
    }

    public boolean getThrottled() {
        return this.throttled;
    }

    public boolean isThrottled() {
        return this.throttled;
    }

    public void setThrottled(boolean v) {
        this.throttled = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, ComputeCpuBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        be.instructions += be.cores * 100;
        be.temperature = Math.min(100, be.temperature + 1);
        be.throttled = be.temperature >= 90;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("instructions", this.instructions);
        nbt.putInt("temperature", this.temperature);
        nbt.putInt("cores", this.cores);
        nbt.putBoolean("throttled", this.throttled);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.instructions = nbt.getInt("instructions");
        this.temperature = nbt.getInt("temperature");
        this.cores = nbt.getInt("cores");
        this.throttled = nbt.getBoolean("throttled");
    }
}


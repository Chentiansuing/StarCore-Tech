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

public class ComputeMemoryBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int capacity = 8192;
    private int used = 0;
    private int reads = 0;
    private int writes = 0;

    public ComputeMemoryBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2bBlockEntities.COMPUTE_MEMORY, pos, state);
    }

    public int getCapacity() {
        return this.capacity;
    }

    public void setCapacity(int v) {
        this.capacity = v;
        this.markDirty();
    }

    public int getUsed() {
        return this.used;
    }

    public void setUsed(int v) {
        this.used = v;
        this.markDirty();
    }

    public int getReads() {
        return this.reads;
    }

    public void setReads(int v) {
        this.reads = v;
        this.markDirty();
    }

    public int getWrites() {
        return this.writes;
    }

    public void setWrites(int v) {
        this.writes = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, ComputeMemoryBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.reads += 32;
        be.writes += 16;
        be.used = Math.min(be.capacity, be.used + 8);
        if (be.used >= be.capacity) {
            be.used = 0;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("capacity", this.capacity);
        nbt.putInt("used", this.used);
        nbt.putInt("reads", this.reads);
        nbt.putInt("writes", this.writes);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.capacity = nbt.getInt("capacity");
        this.used = nbt.getInt("used");
        this.reads = nbt.getInt("reads");
        this.writes = nbt.getInt("writes");
    }
}


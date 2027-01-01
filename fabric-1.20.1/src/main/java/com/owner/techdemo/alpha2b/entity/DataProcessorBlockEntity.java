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

public class DataProcessorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int processed = 0;
    private int rate = 64;
    private int queued = 0;

    public DataProcessorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2bBlockEntities.DATA_PROCESSOR, pos, state);
    }

    public int getProcessed() {
        return this.processed;
    }

    public void setProcessed(int v) {
        this.processed = v;
        this.markDirty();
    }

    public int getRate() {
        return this.rate;
    }

    public void setRate(int v) {
        this.rate = v;
        this.markDirty();
    }

    public int getQueued() {
        return this.queued;
    }

    public void setQueued(int v) {
        this.queued = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DataProcessorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        be.processed += be.rate;
        if (be.queued > 0) {
            --be.queued;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("processed", this.processed);
        nbt.putInt("rate", this.rate);
        nbt.putInt("queued", this.queued);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.processed = nbt.getInt("processed");
        this.rate = nbt.getInt("rate");
        this.queued = nbt.getInt("queued");
    }
}


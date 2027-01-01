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
package com.owner.techdemo.alpha1g.entity;

import com.owner.techdemo.alpha1g.Alpha1gBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class NetCraftCoreBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int queued = 0;
    private int progress = 0;
    private int completed = 0;
    private int speed = 1;

    public NetCraftCoreBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha1gBlockEntities.NET_CRAFT_CORE, pos, state);
    }

    public int getQueued() {
        return this.queued;
    }

    public void setQueued(int v) {
        this.queued = v;
        this.markDirty();
    }

    public int getProgress() {
        return this.progress;
    }

    public void setProgress(int v) {
        this.progress = v;
        this.markDirty();
    }

    public int getCompleted() {
        return this.completed;
    }

    public void setCompleted(int v) {
        this.completed = v;
        this.markDirty();
    }

    public int getSpeed() {
        return this.speed;
    }

    public void setSpeed(int v) {
        this.speed = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NetCraftCoreBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (be.queued > 0) {
            be.progress += be.speed;
            if (be.progress >= 100) {
                be.progress = 0;
                --be.queued;
                ++be.completed;
                be.markDirty();
            }
        }
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("queued", this.queued);
        nbt.putInt("progress", this.progress);
        nbt.putInt("completed", this.completed);
        nbt.putInt("speed", this.speed);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.queued = nbt.getInt("queued");
        this.progress = nbt.getInt("progress");
        this.completed = nbt.getInt("completed");
        this.speed = nbt.getInt("speed");
    }
}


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
package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class CargoDispatcherBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int queued = 0;
    private int active = 0;
    private int completed = 0;
    private int priority = 1;

    public CargoDispatcherBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha1hBlockEntities.CARGO_DISPATCHER, pos, state);
    }

    public int getQueued() {
        return this.queued;
    }

    public void setQueued(int v) {
        this.queued = v;
        this.markDirty();
    }

    public int getActive() {
        return this.active;
    }

    public void setActive(int v) {
        this.active = v;
        this.markDirty();
    }

    public int getCompleted() {
        return this.completed;
    }

    public void setCompleted(int v) {
        this.completed = v;
        this.markDirty();
    }

    public int getPriority() {
        return this.priority;
    }

    public void setPriority(int v) {
        this.priority = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, CargoDispatcherBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (be.queued > 0 && be.active < 3) {
            --be.queued;
            ++be.active;
            if (world.getTime() % 40L == 0L) {
                --be.active;
                ++be.completed;
                be.markDirty();
            }
        }
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("queued", this.queued);
        nbt.putInt("active", this.active);
        nbt.putInt("completed", this.completed);
        nbt.putInt("priority", this.priority);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.queued = nbt.getInt("queued");
        this.active = nbt.getInt("active");
        this.completed = nbt.getInt("completed");
        this.priority = nbt.getInt("priority");
    }
}


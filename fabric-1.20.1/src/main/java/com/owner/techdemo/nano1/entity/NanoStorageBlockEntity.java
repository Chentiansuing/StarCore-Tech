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
package com.owner.techdemo.nano1.entity;

import com.owner.techdemo.nano1.Nano1BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class NanoStorageBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int stored = 0;
    private int capacity = 1000000;
    private int used = 0;
    private boolean sealed = true;

    public NanoStorageBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Nano1BlockEntities.NANO_STORAGE, pos, state);
    }

    public int getStored() {
        return this.stored;
    }

    public void setStored(int v) {
        this.stored = v;
        this.markDirty();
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

    public boolean getSealed() {
        return this.sealed;
    }

    public boolean isSealed() {
        return this.sealed;
    }

    public void setSealed(boolean v) {
        this.sealed = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NanoStorageBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.stored = Math.min(be.capacity, be.stored + 1000);
        be.used = be.stored * 100 / be.capacity;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("stored", this.stored);
        nbt.putInt("capacity", this.capacity);
        nbt.putInt("used", this.used);
        nbt.putBoolean("sealed", this.sealed);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.stored = nbt.getInt("stored");
        this.capacity = nbt.getInt("capacity");
        this.used = nbt.getInt("used");
        this.sealed = nbt.getBoolean("sealed");
    }
}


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

public class NetEnergyCellBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int energy = 0;
    private int capacity = 100000;
    private int rate = 100;
    private int discharged = 0;

    public NetEnergyCellBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha1gBlockEntities.NET_ENERGY_CELL, pos, state);
    }

    public int getEnergy() {
        return this.energy;
    }

    public void setEnergy(int v) {
        this.energy = v;
        this.markDirty();
    }

    public int getCapacity() {
        return this.capacity;
    }

    public void setCapacity(int v) {
        this.capacity = v;
        this.markDirty();
    }

    public int getRate() {
        return this.rate;
    }

    public void setRate(int v) {
        this.rate = v;
        this.markDirty();
    }

    public int getDischarged() {
        return this.discharged;
    }

    public void setDischarged(int v) {
        this.discharged = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NetEnergyCellBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.energy = Math.min(be.capacity, be.energy + be.rate);
        if (be.energy >= be.capacity) {
            ++be.discharged;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("energy", this.energy);
        nbt.putInt("capacity", this.capacity);
        nbt.putInt("rate", this.rate);
        nbt.putInt("discharged", this.discharged);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.energy = nbt.getInt("energy");
        this.capacity = nbt.getInt("capacity");
        this.rate = nbt.getInt("rate");
        this.discharged = nbt.getInt("discharged");
    }
}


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
package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class EnergyStorageCoreBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int energy = 0;
    private int capacity = 10000000;
    private int input = 5000;
    private int output = 5000;

    public EnergyStorageCoreBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2aBlockEntities.ENERGY_STORAGE_CORE, pos, state);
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

    public int getInput() {
        return this.input;
    }

    public void setInput(int v) {
        this.input = v;
        this.markDirty();
    }

    public int getOutput() {
        return this.output;
    }

    public void setOutput(int v) {
        this.output = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, EnergyStorageCoreBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.energy = Math.min(be.capacity, be.energy + be.input);
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("energy", this.energy);
        nbt.putInt("capacity", this.capacity);
        nbt.putInt("input", this.input);
        nbt.putInt("output", this.output);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.energy = nbt.getInt("energy");
        this.capacity = nbt.getInt("capacity");
        this.input = nbt.getInt("input");
        this.output = nbt.getInt("output");
    }
}


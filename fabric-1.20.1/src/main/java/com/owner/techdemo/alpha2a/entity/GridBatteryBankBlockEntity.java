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

public class GridBatteryBankBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int charge = 0;
    private int capacity = 1000000;
    private int rate = 1000;
    private int cycles = 0;

    public GridBatteryBankBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2aBlockEntities.GRID_BATTERY_BANK, pos, state);
    }

    public int getCharge() {
        return this.charge;
    }

    public void setCharge(int v) {
        this.charge = v;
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

    public int getCycles() {
        return this.cycles;
    }

    public void setCycles(int v) {
        this.cycles = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, GridBatteryBankBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.charge = world.isReceivingRedstonePower(pos) ? Math.min(be.capacity, be.charge + be.rate) : Math.max(0, be.charge - be.rate / 2);
        if (be.charge >= be.capacity) {
            ++be.cycles;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("charge", this.charge);
        nbt.putInt("capacity", this.capacity);
        nbt.putInt("rate", this.rate);
        nbt.putInt("cycles", this.cycles);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.charge = nbt.getInt("charge");
        this.capacity = nbt.getInt("capacity");
        this.rate = nbt.getInt("rate");
        this.cycles = nbt.getInt("cycles");
    }
}


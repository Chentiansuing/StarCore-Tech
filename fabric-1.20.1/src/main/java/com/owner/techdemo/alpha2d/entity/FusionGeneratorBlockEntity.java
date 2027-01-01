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
package com.owner.techdemo.alpha2d.entity;

import com.owner.techdemo.alpha2d.Alpha2dBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class FusionGeneratorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int output = 0;
    private int efficiency = 85;
    private int fuel = 1000;
    private boolean online = false;

    public FusionGeneratorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2dBlockEntities.FUSION_GENERATOR, pos, state);
    }

    public int getOutput() {
        return this.output;
    }

    public void setOutput(int v) {
        this.output = v;
        this.markDirty();
    }

    public int getEfficiency() {
        return this.efficiency;
    }

    public void setEfficiency(int v) {
        this.efficiency = v;
        this.markDirty();
    }

    public int getFuel() {
        return this.fuel;
    }

    public void setFuel(int v) {
        this.fuel = v;
        this.markDirty();
    }

    public boolean getOnline() {
        return this.online;
    }

    public boolean isOnline() {
        return this.online;
    }

    public void setOnline(boolean v) {
        this.online = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, FusionGeneratorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        if (be.fuel > 0) {
            be.output = Math.min(1000000000, be.output + be.efficiency * 10);
            be.fuel = Math.max(0, be.fuel - 1);
            be.online = true;
        } else {
            be.online = false;
            be.output = 0;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("output", this.output);
        nbt.putInt("efficiency", this.efficiency);
        nbt.putInt("fuel", this.fuel);
        nbt.putBoolean("online", this.online);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.output = nbt.getInt("output");
        this.efficiency = nbt.getInt("efficiency");
        this.fuel = nbt.getInt("fuel");
        this.online = nbt.getBoolean("online");
    }
}


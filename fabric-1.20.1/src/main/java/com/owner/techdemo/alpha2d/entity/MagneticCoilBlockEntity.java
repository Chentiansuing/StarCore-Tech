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

public class MagneticCoilBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int strength = 0;
    private int current = 100;
    private boolean superconducting = true;
    private int cycles = 0;

    public MagneticCoilBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2dBlockEntities.MAGNETIC_COIL, pos, state);
    }

    public int getStrength() {
        return this.strength;
    }

    public void setStrength(int v) {
        this.strength = v;
        this.markDirty();
    }

    public int getCurrent() {
        return this.current;
    }

    public void setCurrent(int v) {
        this.current = v;
        this.markDirty();
    }

    public boolean getSuperconducting() {
        return this.superconducting;
    }

    public boolean isSuperconducting() {
        return this.superconducting;
    }

    public void setSuperconducting(boolean v) {
        this.superconducting = v;
        this.markDirty();
    }

    public int getCycles() {
        return this.cycles;
    }

    public void setCycles(int v) {
        this.cycles = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, MagneticCoilBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        ++be.cycles;
        be.strength = be.current * 2;
        be.superconducting = be.current <= 500;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("strength", this.strength);
        nbt.putInt("current", this.current);
        nbt.putBoolean("superconducting", this.superconducting);
        nbt.putInt("cycles", this.cycles);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.strength = nbt.getInt("strength");
        this.current = nbt.getInt("current");
        this.superconducting = nbt.getBoolean("superconducting");
        this.cycles = nbt.getInt("cycles");
    }
}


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

public class ComputeCoreBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int frequency = 1000;
    private int load = 0;
    private int cycles = 0;
    private boolean online = false;

    public ComputeCoreBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2bBlockEntities.COMPUTE_CORE, pos, state);
    }

    public int getFrequency() {
        return this.frequency;
    }

    public void setFrequency(int v) {
        this.frequency = v;
        this.markDirty();
    }

    public int getLoad() {
        return this.load;
    }

    public void setLoad(int v) {
        this.load = v;
        this.markDirty();
    }

    public int getCycles() {
        return this.cycles;
    }

    public void setCycles(int v) {
        this.cycles = v;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, ComputeCoreBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = 0;
        for (int dx = -5; dx <= 5; ++dx) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -5; dz <= 5; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (e == null || !e.getClass().getName().contains("alpha2b")) continue;
                    ++n;
                }
            }
        }
        be.load = n * 5;
        be.cycles += be.frequency / 20;
        be.online = n > 0;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("frequency", this.frequency);
        nbt.putInt("load", this.load);
        nbt.putInt("cycles", this.cycles);
        nbt.putBoolean("online", this.online);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.frequency = nbt.getInt("frequency");
        this.load = nbt.getInt("load");
        this.cycles = nbt.getInt("cycles");
        this.online = nbt.getBoolean("online");
    }
}


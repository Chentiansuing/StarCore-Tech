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

public class NanoControllerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int nodes = 0;
    private int output = 0;
    private int cycles = 0;
    private boolean optimal = true;

    public NanoControllerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Nano1BlockEntities.NANO_CONTROLLER, pos, state);
    }

    public int getNodes() {
        return this.nodes;
    }

    public void setNodes(int v) {
        this.nodes = v;
        this.markDirty();
    }

    public int getOutput() {
        return this.output;
    }

    public void setOutput(int v) {
        this.output = v;
        this.markDirty();
    }

    public int getCycles() {
        return this.cycles;
    }

    public void setCycles(int v) {
        this.cycles = v;
        this.markDirty();
    }

    public boolean getOptimal() {
        return this.optimal;
    }

    public boolean isOptimal() {
        return this.optimal;
    }

    public void setOptimal(boolean v) {
        this.optimal = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NanoControllerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = 0;
        for (int dx = -6; dx <= 6; ++dx) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -6; dz <= 6; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (e == null || !e.getClass().getName().contains("nano1")) continue;
                    ++n;
                }
            }
        }
        be.nodes = n;
        be.output = n * 500;
        ++be.cycles;
        be.optimal = n > 3;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("nodes", this.nodes);
        nbt.putInt("output", this.output);
        nbt.putInt("cycles", this.cycles);
        nbt.putBoolean("optimal", this.optimal);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.nodes = nbt.getInt("nodes");
        this.output = nbt.getInt("output");
        this.cycles = nbt.getInt("cycles");
        this.optimal = nbt.getBoolean("optimal");
    }
}


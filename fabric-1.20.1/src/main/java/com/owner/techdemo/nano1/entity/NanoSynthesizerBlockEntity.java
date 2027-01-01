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

public class NanoSynthesizerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int synthesized = 0;
    private int elements = 8;
    private int energy = 100;
    private boolean running = false;

    public NanoSynthesizerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Nano1BlockEntities.NANO_SYNTHESIZER, pos, state);
    }

    public int getSynthesized() {
        return this.synthesized;
    }

    public void setSynthesized(int v) {
        this.synthesized = v;
        this.markDirty();
    }

    public int getElements() {
        return this.elements;
    }

    public void setElements(int v) {
        this.elements = v;
        this.markDirty();
    }

    public int getEnergy() {
        return this.energy;
    }

    public void setEnergy(int v) {
        this.energy = v;
        this.markDirty();
    }

    public boolean getRunning() {
        return this.running;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void setRunning(boolean v) {
        this.running = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NanoSynthesizerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        if (be.energy > 0) {
            be.energy -= 2;
            be.synthesized += be.elements;
            be.running = true;
        } else {
            be.energy = 100;
            be.running = false;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("synthesized", this.synthesized);
        nbt.putInt("elements", this.elements);
        nbt.putInt("energy", this.energy);
        nbt.putBoolean("running", this.running);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.synthesized = nbt.getInt("synthesized");
        this.elements = nbt.getInt("elements");
        this.energy = nbt.getInt("energy");
        this.running = nbt.getBoolean("running");
    }
}


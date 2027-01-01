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
package com.owner.techdemo.alpha2c.entity;

import com.owner.techdemo.alpha2c.Alpha2cBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class SingularityCoreBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int mass = 1000;
    private int output = 0;
    private boolean contained = true;
    private int events = 0;

    public SingularityCoreBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2cBlockEntities.SINGULARITY_CORE, pos, state);
    }

    public int getMass() {
        return this.mass;
    }

    public void setMass(int v) {
        this.mass = v;
        this.markDirty();
    }

    public int getOutput() {
        return this.output;
    }

    public void setOutput(int v) {
        this.output = v;
        this.markDirty();
    }

    public boolean getContained() {
        return this.contained;
    }

    public boolean isContained() {
        return this.contained;
    }

    public void setContained(boolean v) {
        this.contained = v;
        this.markDirty();
    }

    public int getEvents() {
        return this.events;
    }

    public void setEvents(int v) {
        this.events = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, SingularityCoreBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = be.output = be.contained ? be.mass / 10 : 0;
        if (!be.contained) {
            ++be.events;
        }
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("mass", this.mass);
        nbt.putInt("output", this.output);
        nbt.putBoolean("contained", this.contained);
        nbt.putInt("events", this.events);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.mass = nbt.getInt("mass");
        this.output = nbt.getInt("output");
        this.contained = nbt.getBoolean("contained");
        this.events = nbt.getInt("events");
    }
}


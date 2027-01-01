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

public class NanoReplicatorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int copies = 0;
    private int fidelity = 99;
    private int energy = 100;
    private boolean stable = true;

    public NanoReplicatorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Nano1BlockEntities.NANO_REPLICATOR, pos, state);
    }

    public int getCopies() {
        return this.copies;
    }

    public void setCopies(int v) {
        this.copies = v;
        this.markDirty();
    }

    public int getFidelity() {
        return this.fidelity;
    }

    public void setFidelity(int v) {
        this.fidelity = v;
        this.markDirty();
    }

    public int getEnergy() {
        return this.energy;
    }

    public void setEnergy(int v) {
        this.energy = v;
        this.markDirty();
    }

    public boolean getStable() {
        return this.stable;
    }

    public boolean isStable() {
        return this.stable;
    }

    public void setStable(boolean v) {
        this.stable = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NanoReplicatorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.energy = Math.max(0, be.energy - 1);
        if (be.energy > 0) {
            ++be.copies;
            be.fidelity = Math.max(80, be.fidelity - 1);
            be.stable = true;
        } else {
            be.energy = 100;
            be.stable = false;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("copies", this.copies);
        nbt.putInt("fidelity", this.fidelity);
        nbt.putInt("energy", this.energy);
        nbt.putBoolean("stable", this.stable);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.copies = nbt.getInt("copies");
        this.fidelity = nbt.getInt("fidelity");
        this.energy = nbt.getInt("energy");
        this.stable = nbt.getBoolean("stable");
    }
}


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

public class PhaseRegulatorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int phase = 0;
    private int stability = 100;
    private int adjustments = 0;
    private boolean locked = false;

    public PhaseRegulatorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2cBlockEntities.PHASE_REGULATOR, pos, state);
    }

    public int getPhase() {
        return this.phase;
    }

    public void setPhase(int v) {
        this.phase = v;
        this.markDirty();
    }

    public int getStability() {
        return this.stability;
    }

    public void setStability(int v) {
        this.stability = v;
        this.markDirty();
    }

    public int getAdjustments() {
        return this.adjustments;
    }

    public void setAdjustments(int v) {
        this.adjustments = v;
        this.markDirty();
    }

    public boolean getLocked() {
        return this.locked;
    }

    public boolean isLocked() {
        return this.locked;
    }

    public void setLocked(boolean v) {
        this.locked = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, PhaseRegulatorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        if (!be.locked) {
            be.phase = (be.phase + 1) % 360;
            ++be.adjustments;
            be.markDirty();
        }
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("phase", this.phase);
        nbt.putInt("stability", this.stability);
        nbt.putInt("adjustments", this.adjustments);
        nbt.putBoolean("locked", this.locked);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.phase = nbt.getInt("phase");
        this.stability = nbt.getInt("stability");
        this.adjustments = nbt.getInt("adjustments");
        this.locked = nbt.getBoolean("locked");
    }
}


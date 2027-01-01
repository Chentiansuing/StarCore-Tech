/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1d.Alpha1dBlockEntities
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha1d.entity;

import com.owner.techdemo.alpha1d.Alpha1dBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class PulseGeneratorBlockEntity
extends BlockEntity {
    private boolean active = false;
    private int duration = 20;
    private int remaining = 0;
    private int pulses = 0;

    public PulseGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1dBlockEntities.PULSE_GENERATOR, pos, state);
    }

    public boolean getActive() {
        return this.active;
    }

    public boolean isActive() {
        return this.active;
    }

    public int getDuration() {
        return this.duration;
    }

    public int getRemaining() {
        return this.remaining;
    }

    public int getPulses() {
        return this.pulses;
    }

    public void setDuration(int v) {
        this.duration = v;
        this.markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, PulseGeneratorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        int power = world.getReceivedRedstonePower(pos);
        if (power > 0 && !be.active) {
            be.active = true;
            be.remaining = be.duration;
            world.updateComparators(pos, state.getBlock());
        }
        if (be.active) {
            --be.remaining;
            if (be.remaining <= 0) {
                be.active = false;
                ++be.pulses;
                be.markDirty();
            }
        }
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("active", this.active);
        nbt.putInt("duration", this.duration);
        nbt.putInt("remaining", this.remaining);
        nbt.putInt("pulses", this.pulses);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.active = nbt.getBoolean("active");
        this.duration = nbt.getInt("duration");
        this.remaining = nbt.getInt("remaining");
        this.pulses = nbt.getInt("pulses");
    }
}


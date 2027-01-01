/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1e.Alpha1eBlockEntities
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha1e.entity;

import com.owner.techdemo.alpha1e.Alpha1eBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class CycleTimerBlockEntity
extends BlockEntity {
    private int period = 200;
    private int onTicks = 100;
    private int elapsed = 0;
    private int cycles = 0;

    public CycleTimerBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1eBlockEntities.CYCLE_TIMER, pos, state);
    }

    public int getPeriod() {
        return this.period;
    }

    public void setPeriod(int v) {
        this.period = Math.max(2, v);
        this.markDirty();
    }

    public int getOnTicks() {
        return this.onTicks;
    }

    public void setOnTicks(int v) {
        this.onTicks = Math.max(0, Math.min(this.period, v));
        this.markDirty();
    }

    public int getElapsed() {
        return this.elapsed;
    }

    public boolean isOn() {
        return this.elapsed < this.onTicks;
    }

    public int getCycles() {
        return this.cycles;
    }

    public static void tick(World world, BlockPos pos, BlockState state, CycleTimerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        ++be.elapsed;
        if (be.elapsed >= be.period) {
            be.elapsed = 0;
            ++be.cycles;
            be.markDirty();
        }
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("period", this.period);
        nbt.putInt("onTicks", this.onTicks);
        nbt.putInt("elapsed", this.elapsed);
        nbt.putInt("cycles", this.cycles);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.period = nbt.getInt("period");
        this.onTicks = nbt.getInt("onTicks");
        this.elapsed = nbt.getInt("elapsed");
        this.cycles = nbt.getInt("cycles");
    }
}


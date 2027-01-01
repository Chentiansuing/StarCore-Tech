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

public class RedstoneTimerBlockEntity
extends BlockEntity {
    private int delay = 100;
    private int remaining = 0;
    private boolean running = false;
    private int fired = 0;

    public RedstoneTimerBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1dBlockEntities.REDSTONE_TIMER, pos, state);
    }

    public int getDelay() {
        return this.delay;
    }

    public int getRemaining() {
        return this.remaining;
    }

    public boolean getRunning() {
        return this.running;
    }

    public boolean isRunning() {
        return this.running;
    }

    public int getFired() {
        return this.fired;
    }

    public void setDelay(int v) {
        this.delay = v;
        this.markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, RedstoneTimerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        int power = world.getReceivedRedstonePower(pos);
        if (power > 0 && !be.running) {
            be.running = true;
            be.remaining = be.delay;
        }
        if (be.running) {
            --be.remaining;
            if (be.remaining <= 0) {
                be.running = false;
                ++be.fired;
                be.markDirty();
            }
        }
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("delay", this.delay);
        nbt.putInt("remaining", this.remaining);
        nbt.putBoolean("running", this.running);
        nbt.putInt("fired", this.fired);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.delay = nbt.getInt("delay");
        this.remaining = nbt.getInt("remaining");
        this.running = nbt.getBoolean("running");
        this.fired = nbt.getInt("fired");
    }
}


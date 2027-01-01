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

public class FrequencyDividerBlockEntity
extends BlockEntity {
    private int divisor = 4;
    private int counter = 0;
    private int outputs = 0;
    private boolean wasPowered = false;

    public FrequencyDividerBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1dBlockEntities.FREQUENCY_DIVIDER, pos, state);
    }

    public int getDivisor() {
        return this.divisor;
    }

    public int getCounter() {
        return this.counter;
    }

    public int getOutputs() {
        return this.outputs;
    }

    public boolean getWasPowered() {
        return this.wasPowered;
    }

    public boolean isWasPowered() {
        return this.wasPowered;
    }

    public void setDivisor(int v) {
        this.divisor = v;
        this.markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, FrequencyDividerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        int power = world.getReceivedRedstonePower(pos);
        if (power > 0 && !be.wasPowered) {
            ++be.counter;
            if (be.counter >= be.divisor) {
                be.counter = 0;
                ++be.outputs;
            }
        }
        be.wasPowered = power > 0;
        be.markDirty();
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("divisor", this.divisor);
        nbt.putInt("counter", this.counter);
        nbt.putInt("outputs", this.outputs);
        nbt.putBoolean("wasPowered", this.wasPowered);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.divisor = nbt.getInt("divisor");
        this.counter = nbt.getInt("counter");
        this.outputs = nbt.getInt("outputs");
        this.wasPowered = nbt.getBoolean("wasPowered");
    }
}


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

public class RedstoneCounterBlockEntity
extends BlockEntity {
    private int count = 0;
    private int limit = 15;
    private boolean wasPowered = false;
    private int cycles = 0;

    public RedstoneCounterBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1dBlockEntities.REDSTONE_COUNTER, pos, state);
    }

    public int getCount() {
        return this.count;
    }

    public int getLimit() {
        return this.limit;
    }

    public boolean getWasPowered() {
        return this.wasPowered;
    }

    public boolean isWasPowered() {
        return this.wasPowered;
    }

    public int getCycles() {
        return this.cycles;
    }

    public void setLimit(int v) {
        this.limit = v;
        this.markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, RedstoneCounterBlockEntity be) {
        if (world.isClient) {
            return;
        }
        int power = world.getReceivedRedstonePower(pos);
        if (power > 0 && !be.wasPowered) {
            ++be.count;
            if (be.count > be.limit) {
                be.count = 0;
            }
        }
        be.wasPowered = power > 0;
        be.markDirty();
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("count", this.count);
        nbt.putInt("limit", this.limit);
        nbt.putBoolean("wasPowered", this.wasPowered);
        nbt.putInt("cycles", this.cycles);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.count = nbt.getInt("count");
        this.limit = nbt.getInt("limit");
        this.wasPowered = nbt.getBoolean("wasPowered");
        this.cycles = nbt.getInt("cycles");
    }
}


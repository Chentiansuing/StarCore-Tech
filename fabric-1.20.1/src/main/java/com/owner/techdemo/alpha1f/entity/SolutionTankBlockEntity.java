/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1f.Alpha1fBlockEntities
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class SolutionTankBlockEntity
extends BlockEntity {
    private int fluid = 0;
    private int capacity = 8000;
    private int transfers = 0;

    public int getFluid() {
        return this.fluid;
    }

    public int getCapacity() {
        return this.capacity;
    }

    public int getTransfers() {
        return this.transfers;
    }

    public void inject(int amount) {
        this.fluid = Math.min(this.capacity, this.fluid + Math.max(0, amount));
        ++this.transfers;
        this.markDirty();
    }

    public int extract(int amount) {
        int got = Math.min(this.fluid, Math.max(0, amount));
        this.fluid -= got;
        ++this.transfers;
        this.markDirty();
        return got;
    }

    public SolutionTankBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1fBlockEntities.SOLUTION_TANK, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, SolutionTankBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 200L == 0L && be.fluid > 0) {
            --be.fluid;
            be.markDirty();
        }
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("fluid", this.fluid);
        nbt.putInt("capacity", this.capacity);
        nbt.putInt("transfers", this.transfers);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.fluid = nbt.getInt("fluid");
        this.capacity = nbt.getInt("capacity");
        this.transfers = nbt.getInt("transfers");
    }
}


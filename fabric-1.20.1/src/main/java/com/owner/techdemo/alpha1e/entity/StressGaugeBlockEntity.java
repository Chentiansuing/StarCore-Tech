/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1e.Alpha1eBlockEntities
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha1e.entity;

import com.owner.techdemo.alpha1e.Alpha1eBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class StressGaugeBlockEntity
extends BlockEntity {
    private int neighbors = 0;
    private int speed = 0;
    private int peak = 0;

    public StressGaugeBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1eBlockEntities.STRESS_GAUGE, pos, state);
    }

    public int getNeighbors() {
        return this.neighbors;
    }

    public int getSpeed() {
        return this.speed;
    }

    public int getPeak() {
        return this.peak;
    }

    public static void tick(World world, BlockPos pos, BlockState state, StressGaugeBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = 0;
        for (Direction d : Direction.values()) {
            BlockPos p = pos.offset(d);
            String name = world.getBlockState(p).getBlock().getTranslationKey().toLowerCase();
            if (!name.contains("gear") && !name.contains("shaft") && !name.contains("axle") && !name.contains("cable")) continue;
            ++n;
        }
        be.neighbors = n;
        be.speed = Math.min(256, n * 16);
        if (be.speed > be.peak) {
            be.peak = be.speed;
        }
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("neighbors", this.neighbors);
        nbt.putInt("speed", this.speed);
        nbt.putInt("peak", this.peak);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.neighbors = nbt.getInt("neighbors");
        this.speed = nbt.getInt("speed");
        this.peak = nbt.getInt("peak");
    }
}


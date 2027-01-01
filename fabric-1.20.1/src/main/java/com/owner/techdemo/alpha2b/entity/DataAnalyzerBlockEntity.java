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
package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class DataAnalyzerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int scanned = 0;
    private int unique = 0;
    private int cycles = 0;

    public DataAnalyzerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2bBlockEntities.DATA_ANALYZER, pos, state);
    }

    public int getScanned() {
        return this.scanned;
    }

    public void setScanned(int v) {
        this.scanned = v;
        this.markDirty();
    }

    public int getUnique() {
        return this.unique;
    }

    public void setUnique(int v) {
        this.unique = v;
        this.markDirty();
    }

    public int getCycles() {
        return this.cycles;
    }

    public void setCycles(int v) {
        this.cycles = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DataAnalyzerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int c = 0;
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -4; dz <= 4; ++dz) {
                    if (world.getBlockState(pos.add(dx, dy, dz)).isAir()) continue;
                    ++c;
                }
            }
        }
        be.scanned = c;
        be.unique = c / 4;
        ++be.cycles;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("scanned", this.scanned);
        nbt.putInt("unique", this.unique);
        nbt.putInt("cycles", this.cycles);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.scanned = nbt.getInt("scanned");
        this.unique = nbt.getInt("unique");
        this.cycles = nbt.getInt("cycles");
    }
}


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

public class NanoScannerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int scanned = 0;
    private int structures = 0;
    private int precision = 99;
    private boolean active = false;

    public NanoScannerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Nano1BlockEntities.NANO_SCANNER, pos, state);
    }

    public int getScanned() {
        return this.scanned;
    }

    public void setScanned(int v) {
        this.scanned = v;
        this.markDirty();
    }

    public int getStructures() {
        return this.structures;
    }

    public void setStructures(int v) {
        this.structures = v;
        this.markDirty();
    }

    public int getPrecision() {
        return this.precision;
    }

    public void setPrecision(int v) {
        this.precision = v;
        this.markDirty();
    }

    public boolean getActive() {
        return this.active;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean v) {
        this.active = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NanoScannerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = 0;
        for (int dx = -5; dx <= 5; ++dx) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -5; dz <= 5; ++dz) {
                    if (world.getBlockState(pos.add(dx, dy, dz)).isAir()) continue;
                    ++n;
                }
            }
        }
        be.scanned = n;
        be.structures = n * be.precision / 100;
        be.active = true;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("scanned", this.scanned);
        nbt.putInt("structures", this.structures);
        nbt.putInt("precision", this.precision);
        nbt.putBoolean("active", this.active);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.scanned = nbt.getInt("scanned");
        this.structures = nbt.getInt("structures");
        this.precision = nbt.getInt("precision");
        this.active = nbt.getBoolean("active");
    }
}


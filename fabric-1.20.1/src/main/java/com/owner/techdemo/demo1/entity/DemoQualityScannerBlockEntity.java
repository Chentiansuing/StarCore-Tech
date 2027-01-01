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
package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class DemoQualityScannerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int scanned = 0;
    private int passed = 0;
    private int failed = 0;
    private int accuracy = 98;

    public DemoQualityScannerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Demo1BlockEntities.DEMO_QUALITY_SCANNER, pos, state);
    }

    public int getScanned() {
        return this.scanned;
    }

    public void setScanned(int v) {
        this.scanned = v;
        this.markDirty();
    }

    public int getPassed() {
        return this.passed;
    }

    public void setPassed(int v) {
        this.passed = v;
        this.markDirty();
    }

    public int getFailed() {
        return this.failed;
    }

    public void setFailed(int v) {
        this.failed = v;
        this.markDirty();
    }

    public int getAccuracy() {
        return this.accuracy;
    }

    public void setAccuracy(int v) {
        this.accuracy = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DemoQualityScannerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = 0;
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -4; dz <= 4; ++dz) {
                    if (world.getBlockState(pos.add(dx, dy, dz)).isAir()) continue;
                    ++n;
                }
            }
        }
        be.scanned = n;
        be.passed = n * be.accuracy / 100;
        be.failed = n - be.passed;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("scanned", this.scanned);
        nbt.putInt("passed", this.passed);
        nbt.putInt("failed", this.failed);
        nbt.putInt("accuracy", this.accuracy);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.scanned = nbt.getInt("scanned");
        this.passed = nbt.getInt("passed");
        this.failed = nbt.getInt("failed");
        this.accuracy = nbt.getInt("accuracy");
    }
}


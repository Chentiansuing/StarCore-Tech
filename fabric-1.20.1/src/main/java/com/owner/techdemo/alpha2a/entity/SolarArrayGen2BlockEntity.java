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
package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class SolarArrayGen2BlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int output = 0;
    private boolean skyVisible = true;
    private int peak = 0;

    public SolarArrayGen2BlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2aBlockEntities.SOLAR_ARRAY_GEN2, pos, state);
    }

    public int getOutput() {
        return this.output;
    }

    public void setOutput(int v) {
        this.output = v;
        this.markDirty();
    }

    public boolean getSkyVisible() {
        return this.skyVisible;
    }

    public boolean isSkyVisible() {
        return this.skyVisible;
    }

    public int getPeak() {
        return this.peak;
    }

    public void setPeak(int v) {
        this.peak = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, SolarArrayGen2BlockEntity be) {
        boolean sky;
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.skyVisible = sky = world.getDimension().hasSkyLight() && world.isDay() && !world.isRaining() && world.getLightLevel(pos.up()) > 7;
        int n = be.output = sky ? 120 : 0;
        if (be.output > be.peak) {
            be.peak = be.output;
        }
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("output", this.output);
        nbt.putBoolean("skyVisible", this.skyVisible);
        nbt.putInt("peak", this.peak);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.output = nbt.getInt("output");
        this.skyVisible = nbt.getBoolean("skyVisible");
        this.peak = nbt.getInt("peak");
    }
}


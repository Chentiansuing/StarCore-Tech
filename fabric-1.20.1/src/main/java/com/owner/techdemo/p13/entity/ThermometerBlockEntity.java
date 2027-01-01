/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 *  net.minecraft.block.Blocks
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class ThermometerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int temperature = 20;
    private int maxTemp = 20;
    private int reads = 0;

    public ThermometerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(P13BlockEntities.THERMOMETER, pos, state);
    }

    public int getTemperature() {
        return this.temperature;
    }

    public void setTemperature(int v) {
        this.temperature = v;
        this.markDirty();
    }

    public int getMaxTemp() {
        return this.maxTemp;
    }

    public void setMaxTemp(int v) {
        this.maxTemp = v;
        this.markDirty();
    }

    public int getReads() {
        return this.reads;
    }

    public void setReads(int v) {
        this.reads = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, ThermometerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int heat = 0;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -2; dz <= 2; ++dz) {
                    net.minecraft.block.BlockState st = world.getBlockState(pos.add(dx, dy, dz));
                    if (st.isOf(net.minecraft.block.Blocks.LAVA) || st.isOf(net.minecraft.block.Blocks.FIRE)) {
                        heat += 3;
                    }
                    if (st.getLuminance() <= 10) continue;
                    ++heat;
                }
            }
        }
        be.setTemperature(20 + heat);
        be.setMaxTemp(Math.max(be.getMaxTemp(), 20 + heat));
        be.setReads(be.getReads() + 1);
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("temperature", this.temperature);
        nbt.putInt("maxTemp", this.maxTemp);
        nbt.putInt("reads", this.reads);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.temperature = nbt.getInt("temperature");
        this.maxTemp = nbt.getInt("maxTemp");
        this.reads = nbt.getInt("reads");
    }
}


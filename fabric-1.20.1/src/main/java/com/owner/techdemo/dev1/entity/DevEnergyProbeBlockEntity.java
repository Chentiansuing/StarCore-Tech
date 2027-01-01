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
package com.owner.techdemo.dev1.entity;

import com.owner.techdemo.api.IEnergyHandler;
import com.owner.techdemo.dev1.Dev1BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class DevEnergyProbeBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int detected = 0;
    private int peak = 0;
    private int samples = 0;

    public DevEnergyProbeBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Dev1BlockEntities.DEV_ENERGY_PROBE, pos, state);
    }

    public int getDetected() {
        return this.detected;
    }

    public void setDetected(int v) {
        this.detected = v;
        this.markDirty();
    }

    public int getPeak() {
        return this.peak;
    }

    public void setPeak(int v) {
        this.peak = v;
        this.markDirty();
    }

    public int getSamples() {
        return this.samples;
    }

    public void setSamples(int v) {
        this.samples = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DevEnergyProbeBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int total = 0;
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -4; dz <= 4; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (!(e instanceof IEnergyHandler)) continue;
                    IEnergyHandler h = (IEnergyHandler)e;
                    total += h.getEnergy();
                }
            }
        }
        be.detected = total;
        be.peak = Math.max(be.peak, total);
        ++be.samples;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("detected", this.detected);
        nbt.putInt("peak", this.peak);
        nbt.putInt("samples", this.samples);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.detected = nbt.getInt("detected");
        this.peak = nbt.getInt("peak");
        this.samples = nbt.getInt("samples");
    }
}


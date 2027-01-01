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
package com.owner.techdemo.alpha2d.entity;

import com.owner.techdemo.alpha2d.Alpha2dBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class ParticleDetectorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int counts = 0;
    private int efficiency = 90;
    private int signals = 0;
    private boolean online = false;

    public ParticleDetectorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2dBlockEntities.PARTICLE_DETECTOR, pos, state);
    }

    public int getCounts() {
        return this.counts;
    }

    public void setCounts(int v) {
        this.counts = v;
        this.markDirty();
    }

    public int getEfficiency() {
        return this.efficiency;
    }

    public void setEfficiency(int v) {
        this.efficiency = v;
        this.markDirty();
    }

    public int getSignals() {
        return this.signals;
    }

    public void setSignals(int v) {
        this.signals = v;
        this.markDirty();
    }

    public boolean getOnline() {
        return this.online;
    }

    public boolean isOnline() {
        return this.online;
    }

    public void setOnline(boolean v) {
        this.online = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, ParticleDetectorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.signals = Math.min(1000000000, be.signals + 1);
        be.counts = Math.min(1000000000, be.counts + be.efficiency / 10);
        be.online = be.efficiency > 0;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("counts", this.counts);
        nbt.putInt("efficiency", this.efficiency);
        nbt.putInt("signals", this.signals);
        nbt.putBoolean("online", this.online);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.counts = nbt.getInt("counts");
        this.efficiency = nbt.getInt("efficiency");
        this.signals = nbt.getInt("signals");
        this.online = nbt.getBoolean("online");
    }
}


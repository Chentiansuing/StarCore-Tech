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
import com.owner.techdemo.alpha2d.entity.MagneticCoilBlockEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class TokamakReactorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int temperature = 150000000;
    private int plasma = 0;
    private int confinement = 100;
    private boolean stable = false;

    public TokamakReactorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2dBlockEntities.TOKAMAK_REACTOR, pos, state);
    }

    public int getTemperature() {
        return this.temperature;
    }

    public void setTemperature(int v) {
        this.temperature = v;
        this.markDirty();
    }

    public int getPlasma() {
        return this.plasma;
    }

    public void setPlasma(int v) {
        this.plasma = v;
        this.markDirty();
    }

    public int getConfinement() {
        return this.confinement;
    }

    public void setConfinement(int v) {
        this.confinement = v;
        this.markDirty();
    }

    public boolean getStable() {
        return this.stable;
    }

    public boolean isStable() {
        return this.stable;
    }

    public void setStable(boolean v) {
        this.stable = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, TokamakReactorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int mag = 0;
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -4; dz <= 4; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (!(e instanceof MagneticCoilBlockEntity)) continue;
                    ++mag;
                }
            }
        }
        be.plasma = mag * 12;
        be.temperature = (int)Math.min(1000000000L, 150000000L + (long)mag * 5000000L);
        be.confinement = Math.min(100, mag * 10 + 20);
        be.stable = mag >= 6;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("temperature", this.temperature);
        nbt.putInt("plasma", this.plasma);
        nbt.putInt("confinement", this.confinement);
        nbt.putBoolean("stable", this.stable);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.temperature = nbt.getInt("temperature");
        this.plasma = nbt.getInt("plasma");
        this.confinement = nbt.getInt("confinement");
        this.stable = nbt.getBoolean("stable");
    }
}


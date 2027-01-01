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

public class AntimatterContainmentBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int mass = 0;
    private int confinement = 100;
    private int annihilations = 0;
    private boolean stable = true;

    public AntimatterContainmentBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2dBlockEntities.ANTIMATTER_CONTAINMENT, pos, state);
    }

    public int getMass() {
        return this.mass;
    }

    public void setMass(int v) {
        this.mass = v;
        this.markDirty();
    }

    public int getConfinement() {
        return this.confinement;
    }

    public void setConfinement(int v) {
        this.confinement = v;
        this.markDirty();
    }

    public int getAnnihilations() {
        return this.annihilations;
    }

    public void setAnnihilations(int v) {
        this.annihilations = v;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, AntimatterContainmentBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int mag = 0;
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dy = -4; dy <= 4; ++dy) {
                for (int dz = -4; dz <= 4; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (!(e instanceof MagneticCoilBlockEntity)) continue;
                    ++mag;
                }
            }
        }
        be.mass = Math.min(1000000000, be.mass + 1);
        be.confinement = Math.max(0, Math.min(100, 100 - be.mass / 10 + mag * 5));
        boolean bl = be.stable = be.confinement > 20;
        if (!be.stable) {
            ++be.annihilations;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("mass", this.mass);
        nbt.putInt("confinement", this.confinement);
        nbt.putInt("annihilations", this.annihilations);
        nbt.putBoolean("stable", this.stable);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.mass = nbt.getInt("mass");
        this.confinement = nbt.getInt("confinement");
        this.annihilations = nbt.getInt("annihilations");
        this.stable = nbt.getBoolean("stable");
    }
}


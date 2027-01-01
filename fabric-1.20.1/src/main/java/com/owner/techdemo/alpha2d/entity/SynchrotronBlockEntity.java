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

public class SynchrotronBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int energy = 0;
    private int beam = 0;
    private int radiation = 0;
    private boolean active = false;

    public SynchrotronBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2dBlockEntities.SYNCHROTRON, pos, state);
    }

    public int getEnergy() {
        return this.energy;
    }

    public void setEnergy(int v) {
        this.energy = v;
        this.markDirty();
    }

    public int getBeam() {
        return this.beam;
    }

    public void setBeam(int v) {
        this.beam = v;
        this.markDirty();
    }

    public int getRadiation() {
        return this.radiation;
    }

    public void setRadiation(int v) {
        this.radiation = v;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, SynchrotronBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.beam = Math.min(1000000000, be.beam + 10);
        be.energy = be.beam / 2;
        be.radiation = Math.min(1000000000, be.beam * 3);
        be.active = be.beam > 0;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("energy", this.energy);
        nbt.putInt("beam", this.beam);
        nbt.putInt("radiation", this.radiation);
        nbt.putBoolean("active", this.active);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.energy = nbt.getInt("energy");
        this.beam = nbt.getInt("beam");
        this.radiation = nbt.getInt("radiation");
        this.active = nbt.getBoolean("active");
    }
}


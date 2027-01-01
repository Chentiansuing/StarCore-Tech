/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1c.Alpha1cBlockEntities
 *  com.owner.techdemo.energy.EnergyStorage
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha1c.entity;

import com.owner.techdemo.alpha1c.Alpha1cBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class DeepSpaceRadarBlockEntity
extends BlockEntity {
    private final EnergyStorage energy = new EnergyStorage(1000000, 100000);
    private int signal = 0;
    private int scans = 0;
    private int discovered = 0;

    public DeepSpaceRadarBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1cBlockEntities.DEEP_SPACE_RADAR, pos, state);
    }

    public EnergyStorage getEnergyStorage() {
        return this.energy;
    }

    public int getSignal() {
        return this.signal;
    }

    public int getScans() {
        return this.scans;
    }

    public int getDiscovered() {
        return this.discovered;
    }

    public static void tick(World world, BlockPos pos, BlockState state, DeepSpaceRadarBlockEntity be) {
        if (world.isClient || world.getTime() % 100L != 0L) {
            return;
        }
        be.energy.insert(100, false);
        if (be.energy.getEnergy() < 1000) {
            return;
        }
        be.energy.extract(1000, false);
        ++be.scans;
        be.signal = world.random.nextInt(101);
        if (be.signal > 90) {
            ++be.discovered;
        }
        be.markDirty();
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Signal", this.signal);
        nbt.putInt("Scans", this.scans);
        nbt.putInt("Discovered", this.discovered);
        this.energy.writeNbt(nbt);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.signal = nbt.getInt("Signal");
        this.scans = nbt.getInt("Scans");
        this.discovered = nbt.getInt("Discovered");
        this.energy.readNbt(nbt);
    }
}


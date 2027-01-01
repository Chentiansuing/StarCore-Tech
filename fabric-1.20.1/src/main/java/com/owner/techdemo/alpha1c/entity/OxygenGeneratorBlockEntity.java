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
import com.owner.techdemo.alpha1c.entity.SpaceStationCoreBlockEntity;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class OxygenGeneratorBlockEntity
extends BlockEntity {
    private final EnergyStorage energy = new EnergyStorage(500000, 50000);
    private int oxygen = 0;
    private int produced = 0;
    private int linkedStations = 0;

    public OxygenGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1cBlockEntities.OXYGEN_GENERATOR, pos, state);
    }

    public EnergyStorage getEnergyStorage() {
        return this.energy;
    }

    public int getOxygen() {
        return this.oxygen;
    }

    public int getProduced() {
        return this.produced;
    }

    public int getLinkedStations() {
        return this.linkedStations;
    }

    public static void tick(World world, BlockPos pos, BlockState state, OxygenGeneratorBlockEntity be) {
        if (world.isClient || world.getTime() % 20L != 0L) {
            return;
        }
        be.energy.insert(50, false);
        if (be.energy.getEnergy() >= 100 && be.oxygen < 1000) {
            be.energy.extract(100, false);
            be.oxygen += 10;
            be.produced += 10;
        }
        int linked = 0;
        for (int dx = -5; dx <= 5; ++dx) {
            for (int dz = -5; dz <= 5; ++dz) {
                if (!(world.getBlockEntity(pos.add(dx, 0, dz)) instanceof SpaceStationCoreBlockEntity)) continue;
                ++linked;
            }
        }
        be.linkedStations = linked;
        if (be.oxygen > 0 && linked > 0) {
            be.oxygen -= Math.min(be.oxygen, linked);
        }
        be.markDirty();
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Oxygen", this.oxygen);
        nbt.putInt("Produced", this.produced);
        nbt.putInt("LinkedStations", this.linkedStations);
        this.energy.writeNbt(nbt);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.oxygen = nbt.getInt("Oxygen");
        this.produced = nbt.getInt("Produced");
        this.linkedStations = nbt.getInt("LinkedStations");
        this.energy.readNbt(nbt);
    }
}


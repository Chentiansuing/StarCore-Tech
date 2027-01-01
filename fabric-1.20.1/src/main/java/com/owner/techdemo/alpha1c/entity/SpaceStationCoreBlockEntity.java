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
import com.owner.techdemo.alpha1c.entity.OxygenGeneratorBlockEntity;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class SpaceStationCoreBlockEntity
extends BlockEntity {
    private final EnergyStorage energy = new EnergyStorage(2000000, 200000);
    private int modules = 0;
    private int lifeSupport = 0;
    private boolean online = false;

    public SpaceStationCoreBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1cBlockEntities.SPACE_STATION_CORE, pos, state);
    }

    public EnergyStorage getEnergyStorage() {
        return this.energy;
    }

    public int getModules() {
        return this.modules;
    }

    public int getLifeSupport() {
        return this.lifeSupport;
    }

    public boolean isOnline() {
        return this.online;
    }

    public static void tick(World world, BlockPos pos, BlockState state, SpaceStationCoreBlockEntity be) {
        if (world.isClient || world.getTime() % 40L != 0L) {
            return;
        }
        be.energy.insert(100, false);
        int cnt = 0;
        int oxy = 0;
        for (int dx = -6; dx <= 6; ++dx) {
            for (int dz = -6; dz <= 6; ++dz) {
                OxygenGeneratorBlockEntity g;
                BlockEntity e = world.getBlockEntity(pos.add(dx, 0, dz));
                if (e instanceof OxygenGeneratorBlockEntity && (g = (OxygenGeneratorBlockEntity)e).getOxygen() > 0) {
                    oxy += g.getOxygen();
                }
                if (e == null || e == be || !e.getClass().getName().contains("alpha1c")) continue;
                ++cnt;
            }
        }
        be.modules = cnt;
        be.lifeSupport = Math.min(100, oxy);
        be.online = be.energy.getEnergy() > 10000 && be.lifeSupport > 0;
        be.markDirty();
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Modules", this.modules);
        nbt.putInt("LifeSupport", this.lifeSupport);
        nbt.putBoolean("Online", this.online);
        this.energy.writeNbt(nbt);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.modules = nbt.getInt("Modules");
        this.lifeSupport = nbt.getInt("LifeSupport");
        this.online = nbt.getBoolean("Online");
        this.energy.readNbt(nbt);
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Box
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.dev1.entity;

import com.owner.techdemo.dev1.Dev1BlockEntities;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class DevMonitorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int entities = 0;
    private int blockentities = 0;
    private int cycles = 0;

    public DevMonitorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Dev1BlockEntities.DEV_MONITOR, pos, state);
    }

    public int getEntities() {
        return this.entities;
    }

    public void setEntities(int v) {
        this.entities = v;
        this.markDirty();
    }

    public int getBlockentities() {
        return this.blockentities;
    }

    public void setBlockentities(int v) {
        this.blockentities = v;
        this.markDirty();
    }

    public int getCycles() {
        return this.cycles;
    }

    public void setCycles(int v) {
        this.cycles = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DevMonitorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        ++be.cycles;
        be.entities = world.getEntitiesByClass(net.minecraft.entity.Entity.class, new net.minecraft.util.math.Box(pos.add(-8, -3, -8), pos.add(8, 3, 8)), e -> true).size();
        be.blockentities = 0;
        for (int dx = -8; dx <= 8; dx += 2) {
            for (int dz = -8; dz <= 8; dz += 2) {
                if (world.getBlockEntity(pos.add(dx, 0, dz)) == null) continue;
                ++be.blockentities;
            }
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("entities", this.entities);
        nbt.putInt("blockentities", this.blockentities);
        nbt.putInt("cycles", this.cycles);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.entities = nbt.getInt("entities");
        this.blockentities = nbt.getInt("blockentities");
        this.cycles = nbt.getInt("cycles");
    }
}


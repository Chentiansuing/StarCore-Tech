/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.loginet.entity;

import com.owner.techdemo.loginet.LogiNetBlockEntities;
import com.owner.techdemo.loginet.entity.StorageCellBlockEntity;
import com.owner.techdemo.loginet.entity.StorageCoreBlockEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class DriveBayBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int cycles = 0;
    private int cells = 0;

    public DriveBayBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(LogiNetBlockEntities.DRIVE, pos, state);
    }

    public int getCycles() {
        return this.cycles;
    }

    public int getCells() {
        return this.cells;
    }

    public static StorageCoreBlockEntity findCore(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos) {
        for (int x = -6; x <= 6; ++x) {
            for (int y = -3; y <= 3; ++y) {
                for (int z = -6; z <= 6; ++z) {
                    net.minecraft.block.entity.BlockEntity be = world.getBlockEntity(pos.add(x, y, z));
                    if (!(be instanceof StorageCoreBlockEntity)) continue;
                    StorageCoreBlockEntity core = (StorageCoreBlockEntity)be;
                    return core;
                }
            }
        }
        return null;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DriveBayBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        int cells = 0;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            if (!(world.getBlockEntity(pos.offset(d)) instanceof StorageCellBlockEntity)) continue;
            ++cells;
        }
        be.cells = cells;
        ++be.cycles;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", this.cycles);
        nbt.putInt("cells", this.cells);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.cycles = nbt.getInt("cycles");
        this.cells = nbt.getInt("cells");
    }
}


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

import com.owner.techdemo.dev1.Dev1BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class DevDebugTerminalBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int scanned = 0;
    private int machines = 0;
    private int ticks = 0;

    public DevDebugTerminalBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Dev1BlockEntities.DEV_DEBUG_TERMINAL, pos, state);
    }

    public int getScanned() {
        return this.scanned;
    }

    public void setScanned(int v) {
        this.scanned = v;
        this.markDirty();
    }

    public int getMachines() {
        return this.machines;
    }

    public void setMachines(int v) {
        this.machines = v;
        this.markDirty();
    }

    public int getTicks() {
        return this.ticks;
    }

    public void setTicks(int v) {
        this.ticks = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DevDebugTerminalBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = 0;
        int m = 0;
        for (int dx = -6; dx <= 6; ++dx) {
            for (int dy = -3; dy <= 3; ++dy) {
                for (int dz = -6; dz <= 6; ++dz) {
                    if (!world.getBlockState(pos.add(dx, dy, dz)).isAir()) {
                        ++n;
                    }
                    if (world.getBlockEntity(pos.add(dx, dy, dz)) == null) continue;
                    ++m;
                }
            }
        }
        be.scanned = n;
        be.machines = m;
        ++be.ticks;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("scanned", this.scanned);
        nbt.putInt("machines", this.machines);
        nbt.putInt("ticks", this.ticks);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.scanned = nbt.getInt("scanned");
        this.machines = nbt.getInt("machines");
        this.ticks = nbt.getInt("ticks");
    }
}


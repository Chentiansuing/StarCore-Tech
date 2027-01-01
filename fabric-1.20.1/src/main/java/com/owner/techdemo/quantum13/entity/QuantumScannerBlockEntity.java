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
package com.owner.techdemo.quantum13.entity;

import com.owner.techdemo.quantum13.Quantum13BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class QuantumScannerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int scanned = 0;
    private int range = 24;
    private int found = 0;

    public QuantumScannerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Quantum13BlockEntities.QUANTUM_SCANNER, pos, state);
    }

    public int getScanned() {
        return this.scanned;
    }

    public void setScanned(int v) {
        this.scanned = v;
        this.markDirty();
    }

    public int getRange() {
        return this.range;
    }

    public void setRange(int v) {
        this.range = v;
        this.markDirty();
    }

    public int getFound() {
        return this.found;
    }

    public void setFound(int v) {
        this.found = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, QuantumScannerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = 0;
        for (int dx = -be.getRange(); dx <= be.getRange(); dx += 4) {
            for (int dz = -be.getRange(); dz <= be.getRange(); dz += 4) {
                net.minecraft.block.BlockState st = world.getBlockState(pos.add(dx, 0, dz));
                if (st.isAir()) continue;
                ++n;
            }
        }
        be.setScanned(n);
        be.setFound(be.getFound() + n);
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("scanned", this.scanned);
        nbt.putInt("range", this.range);
        nbt.putInt("found", this.found);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.scanned = nbt.getInt("scanned");
        this.range = nbt.getInt("range");
        this.found = nbt.getInt("found");
    }
}


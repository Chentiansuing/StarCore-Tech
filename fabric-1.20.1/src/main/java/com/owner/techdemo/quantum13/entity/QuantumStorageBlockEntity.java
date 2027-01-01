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

public class QuantumStorageBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int cells = 16;
    private int used = 0;
    private boolean stable = true;

    public QuantumStorageBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Quantum13BlockEntities.QUANTUM_STORAGE, pos, state);
    }

    public int getCells() {
        return this.cells;
    }

    public void setCells(int v) {
        this.cells = v;
        this.markDirty();
    }

    public int getUsed() {
        return this.used;
    }

    public void setUsed(int v) {
        this.used = v;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, QuantumStorageBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = 0;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                if (world.getBlockEntity(pos.add(dx, 0, dz)) == null) continue;
                ++n;
            }
        }
        be.setUsed(n);
        be.setStable(n <= be.getCells());
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cells", this.cells);
        nbt.putInt("used", this.used);
        nbt.putBoolean("stable", this.stable);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.cells = nbt.getInt("cells");
        this.used = nbt.getInt("used");
        this.stable = nbt.getBoolean("stable");
    }
}


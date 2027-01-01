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
package com.owner.techdemo.alpha2c.entity;

import com.owner.techdemo.alpha2c.Alpha2cBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class QuantumEntanglerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int link = 0;
    private int pairs = 0;
    private int syncs = 0;
    private boolean stable = true;

    public QuantumEntanglerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2cBlockEntities.QUANTUM_ENTANGLER, pos, state);
    }

    public int getLink() {
        return this.link;
    }

    public void setLink(int v) {
        this.link = v;
        this.markDirty();
    }

    public int getPairs() {
        return this.pairs;
    }

    public void setPairs(int v) {
        this.pairs = v;
        this.markDirty();
    }

    public int getSyncs() {
        return this.syncs;
    }

    public void setSyncs(int v) {
        this.syncs = v;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, QuantumEntanglerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = 0;
        for (int dx = -6; dx <= 6; ++dx) {
            for (int dy = -3; dy <= 3; ++dy) {
                for (int dz = -6; dz <= 6; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (e == null || !e.getClass().getName().contains("alpha2c")) continue;
                    ++n;
                }
            }
        }
        be.pairs = n / 2;
        be.syncs += be.pairs;
        be.stable = n > 0;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("link", this.link);
        nbt.putInt("pairs", this.pairs);
        nbt.putInt("syncs", this.syncs);
        nbt.putBoolean("stable", this.stable);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.link = nbt.getInt("link");
        this.pairs = nbt.getInt("pairs");
        this.syncs = nbt.getInt("syncs");
        this.stable = nbt.getBoolean("stable");
    }
}


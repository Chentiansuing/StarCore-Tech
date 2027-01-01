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
import com.owner.techdemo.alpha2c.entity.QuantumDriveBlockEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class QuantumStorageCoreBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int capacity = 0x100000;
    private int used = 0;
    private int cells = 0;
    private boolean online = false;

    public QuantumStorageCoreBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2cBlockEntities.QUANTUM_STORAGE_CORE, pos, state);
    }

    public int getCapacity() {
        return this.capacity;
    }

    public void setCapacity(int v) {
        this.capacity = v;
        this.markDirty();
    }

    public int getUsed() {
        return this.used;
    }

    public void setUsed(int v) {
        this.used = v;
        this.markDirty();
    }

    public int getCells() {
        return this.cells;
    }

    public void setCells(int v) {
        this.cells = v;
        this.markDirty();
    }

    public boolean getOnline() {
        return this.online;
    }

    public boolean isOnline() {
        return this.online;
    }

    public void setOnline(boolean v) {
        this.online = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, QuantumStorageCoreBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int used = 0;
        int cells = 0;
        for (int dx = -8; dx <= 8; ++dx) {
            for (int dy = -4; dy <= 4; ++dy) {
                for (int dz = -8; dz <= 8; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (!(e instanceof QuantumDriveBlockEntity)) continue;
                    QuantumDriveBlockEntity d = (QuantumDriveBlockEntity)e;
                    used += d.getStored();
                    ++cells;
                }
            }
        }
        be.used = used;
        be.cells = cells;
        be.online = cells > 0;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("capacity", this.capacity);
        nbt.putInt("used", this.used);
        nbt.putInt("cells", this.cells);
        nbt.putBoolean("online", this.online);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.capacity = nbt.getInt("capacity");
        this.used = nbt.getInt("used");
        this.cells = nbt.getInt("cells");
        this.online = nbt.getBoolean("online");
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.inventory.SimpleInventory
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.loginet.entity;

import com.owner.techdemo.loginet.LogiNetBlockEntities;
import com.owner.techdemo.loginet.entity.StorageCoreBlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class FilterBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int cycles = 0;
    private final net.minecraft.inventory.SimpleInventory filterInv = new net.minecraft.inventory.SimpleInventory(9);
    private int checked = 0;

    public FilterBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(LogiNetBlockEntities.FILTER, pos, state);
    }

    public int getCycles() {
        return this.cycles;
    }

    public net.minecraft.inventory.SimpleInventory getFilterInv() {
        return this.filterInv;
    }

    public int getChecked() {
        return this.checked;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, FilterBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        ++be.checked;
        ++be.cycles;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", this.cycles);
        nbt.putInt("checked", this.checked);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.cycles = nbt.getInt("cycles");
        this.checked = nbt.getInt("checked");
    }
}


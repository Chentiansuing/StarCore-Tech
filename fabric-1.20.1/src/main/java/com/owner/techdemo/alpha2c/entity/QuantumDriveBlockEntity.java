/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.inventory.SimpleInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.nbt.NbtElement
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha2c.entity;

import com.owner.techdemo.alpha2c.Alpha2cBlockEntities;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class QuantumDriveBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    public final net.minecraft.inventory.SimpleInventory inventory = new net.minecraft.inventory.SimpleInventory(9);
    private int tier = 1;
    private int stored = 0;
    private boolean formatted = false;
    private int cycles = 0;

    public QuantumDriveBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2cBlockEntities.QUANTUM_DRIVE, pos, state);
    }

    public int getTier() {
        return this.tier;
    }

    public void setTier(int v) {
        this.tier = v;
        this.markDirty();
    }

    public int getStored() {
        return this.stored;
    }

    public void setStored(int v) {
        this.stored = v;
        this.markDirty();
    }

    public boolean getFormatted() {
        return this.formatted;
    }

    public boolean isFormatted() {
        return this.formatted;
    }

    public void setFormatted(boolean v) {
        this.formatted = v;
        this.markDirty();
    }

    public int getCycles() {
        return this.cycles;
    }

    public void setCycles(int v) {
        this.cycles = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, QuantumDriveBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int c = 0;
        for (int i = 0; i < be.inventory.size(); ++i) {
            net.minecraft.item.ItemStack s = be.inventory.getStack(i);
            if (s.isEmpty()) continue;
            c += s.getCount();
        }
        be.stored = c * be.tier;
        ++be.cycles;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (net.minecraft.nbt.NbtElement)this.inventory.toNbtList());
        nbt.putInt("tier", this.tier);
        nbt.putInt("stored", this.stored);
        nbt.putBoolean("formatted", this.formatted);
        nbt.putInt("cycles", this.cycles);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.tier = nbt.getInt("tier");
        this.stored = nbt.getInt("stored");
        this.formatted = nbt.getBoolean("formatted");
        this.cycles = nbt.getInt("cycles");
    }
}


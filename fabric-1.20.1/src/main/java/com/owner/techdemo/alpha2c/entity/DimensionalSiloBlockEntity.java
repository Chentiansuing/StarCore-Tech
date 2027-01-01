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

public class DimensionalSiloBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    public final net.minecraft.inventory.SimpleInventory inventory = new net.minecraft.inventory.SimpleInventory(9);
    private int capacity = 10000000;
    private int stored = 0;
    private int dimensions = 1;
    private boolean sealed = true;

    public DimensionalSiloBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2cBlockEntities.DIMENSIONAL_SILO, pos, state);
    }

    public int getCapacity() {
        return this.capacity;
    }

    public void setCapacity(int v) {
        this.capacity = v;
        this.markDirty();
    }

    public int getStored() {
        return this.stored;
    }

    public void setStored(int v) {
        this.stored = v;
        this.markDirty();
    }

    public int getDimensions() {
        return this.dimensions;
    }

    public void setDimensions(int v) {
        this.dimensions = v;
        this.markDirty();
    }

    public boolean getSealed() {
        return this.sealed;
    }

    public boolean isSealed() {
        return this.sealed;
    }

    public void setSealed(boolean v) {
        this.sealed = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DimensionalSiloBlockEntity be) {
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
        be.stored = c * 1000;
        be.sealed = c < 1000;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (net.minecraft.nbt.NbtElement)this.inventory.toNbtList());
        nbt.putInt("capacity", this.capacity);
        nbt.putInt("stored", this.stored);
        nbt.putInt("dimensions", this.dimensions);
        nbt.putBoolean("sealed", this.sealed);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.capacity = nbt.getInt("capacity");
        this.stored = nbt.getInt("stored");
        this.dimensions = nbt.getInt("dimensions");
        this.sealed = nbt.getBoolean("sealed");
    }
}


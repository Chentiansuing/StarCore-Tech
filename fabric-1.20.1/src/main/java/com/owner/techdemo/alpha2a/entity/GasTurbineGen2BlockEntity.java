/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.inventory.SimpleInventory
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.nbt.NbtElement
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class GasTurbineGen2BlockEntity
extends net.minecraft.block.entity.BlockEntity {
    public final net.minecraft.inventory.SimpleInventory inventory = new net.minecraft.inventory.SimpleInventory(9);
    private int fuel = 0;
    private int output = 0;
    private int maxFuel = 1000;
    private boolean burning = false;

    public GasTurbineGen2BlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2aBlockEntities.GAS_TURBINE_GEN2, pos, state);
    }

    public int getFuel() {
        return this.fuel;
    }

    public void setFuel(int v) {
        this.fuel = v;
        this.markDirty();
    }

    public int getOutput() {
        return this.output;
    }

    public void setOutput(int v) {
        this.output = v;
        this.markDirty();
    }

    public int getMaxFuel() {
        return this.maxFuel;
    }

    public void setMaxFuel(int v) {
        this.maxFuel = v;
        this.markDirty();
    }

    public boolean getBurning() {
        return this.burning;
    }

    public boolean isBurning() {
        return this.burning;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, GasTurbineGen2BlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        if (be.fuel > 0) {
            --be.fuel;
            be.output = 240;
            be.burning = true;
        } else {
            be.output = 0;
            be.burning = false;
        }
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (net.minecraft.nbt.NbtElement)this.inventory.toNbtList());
        nbt.putInt("fuel", this.fuel);
        nbt.putInt("output", this.output);
        nbt.putInt("maxFuel", this.maxFuel);
        nbt.putBoolean("burning", this.burning);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.fuel = nbt.getInt("fuel");
        this.output = nbt.getInt("output");
        this.maxFuel = nbt.getInt("maxFuel");
        this.burning = nbt.getBoolean("burning");
    }
}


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

public class MatterCompressorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    public final net.minecraft.inventory.SimpleInventory inventory = new net.minecraft.inventory.SimpleInventory(9);
    private int factor = 8;
    private int processed = 0;
    private int energy = 0;
    private boolean running = false;

    public MatterCompressorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2cBlockEntities.MATTER_COMPRESSOR, pos, state);
    }

    public int getFactor() {
        return this.factor;
    }

    public void setFactor(int v) {
        this.factor = v;
        this.markDirty();
    }

    public int getProcessed() {
        return this.processed;
    }

    public void setProcessed(int v) {
        this.processed = v;
        this.markDirty();
    }

    public int getEnergy() {
        return this.energy;
    }

    public void setEnergy(int v) {
        this.energy = v;
        this.markDirty();
    }

    public boolean getRunning() {
        return this.running;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void setRunning(boolean v) {
        this.running = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, MatterCompressorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        int c = 0;
        for (int i = 0; i < be.inventory.size(); ++i) {
            net.minecraft.item.ItemStack s = be.inventory.getStack(i);
            if (s.isEmpty()) continue;
            c += s.getCount();
        }
        boolean bl = be.running = c > 0;
        if (be.running) {
            be.energy += c;
            be.processed += c / be.factor;
            be.markDirty();
        }
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (net.minecraft.nbt.NbtElement)this.inventory.toNbtList());
        nbt.putInt("factor", this.factor);
        nbt.putInt("processed", this.processed);
        nbt.putInt("energy", this.energy);
        nbt.putBoolean("running", this.running);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.factor = nbt.getInt("factor");
        this.processed = nbt.getInt("processed");
        this.energy = nbt.getInt("energy");
        this.running = nbt.getBoolean("running");
    }
}


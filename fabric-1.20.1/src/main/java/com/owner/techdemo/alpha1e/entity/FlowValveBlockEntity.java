/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1e.Alpha1eBlockEntities
 *  net.minecraft.inventory.SimpleInventory
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.nbt.NbtElement
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha1e.entity;

import com.owner.techdemo.alpha1e.Alpha1eBlockEntities;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class FlowValveBlockEntity
extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int interval = 20;
    private int cooldown = 0;
    private int passed = 0;

    public FlowValveBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1eBlockEntities.FLOW_VALVE, pos, state);
    }

    public int getInterval() {
        return this.interval;
    }

    public void setInterval(int v) {
        this.interval = Math.max(1, v);
        this.markDirty();
    }

    public int getPassed() {
        return this.passed;
    }

    public static void tick(World world, BlockPos pos, BlockState state, FlowValveBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (be.cooldown > 0) {
            --be.cooldown;
            return;
        }
        if (!be.inventory.getStack(0).isEmpty()) {
            be.inventory.getStack(0).decrement(1);
            be.cooldown = be.interval;
            ++be.passed;
            be.markDirty();
        }
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (NbtElement)this.inventory.toNbtList());
        nbt.putInt("interval", this.interval);
        nbt.putInt("cooldown", this.cooldown);
        nbt.putInt("passed", this.passed);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.interval = nbt.getInt("interval");
        this.cooldown = nbt.getInt("cooldown");
        this.passed = nbt.getInt("passed");
    }
}


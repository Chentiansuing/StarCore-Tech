/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.inventory.Inventories
 *  net.minecraft.inventory.SimpleInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.collection.DefaultedList
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.nbt.NbtElement
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class MidCaseBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int slots = 27;
    private int stored = 0;
    private final net.minecraft.inventory.SimpleInventory inventory = new net.minecraft.inventory.SimpleInventory(27);

    public MidCaseBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(PreAlpha1BlockEntities.MID_CASE, pos, state);
    }

    public int getSlots() {
        return this.slots;
    }

    public void setSlots(int v) {
        this.slots = v;
        this.markDirty();
    }

    public int getStored() {
        return this.stored;
    }

    public void setStored(int v) {
        this.stored = v;
        this.markDirty();
    }

    public net.minecraft.inventory.SimpleInventory getInventory() {
        return this.inventory;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, MidCaseBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = 0;
        for (int i = 0; i < be.inventory.size(); ++i) {
            net.minecraft.item.ItemStack s = be.inventory.getStack(i);
            if (s.isEmpty()) continue;
            n += s.getCount();
        }
        if (n != be.stored) {
            be.stored = n;
            be.markDirty();
        }
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("slots", this.slots);
        nbt.putInt("stored", this.stored);
        net.minecraft.nbt.NbtCompound inv = new net.minecraft.nbt.NbtCompound();
        net.minecraft.util.collection.DefaultedList list = net.minecraft.util.collection.DefaultedList.ofSize((int)this.inventory.size(), (Object)net.minecraft.item.ItemStack.EMPTY);
        for (int i = 0; i < list.size(); ++i) {
            list.set(i, (Object)this.inventory.getStack(i));
        }
        net.minecraft.inventory.Inventories.writeNbt((net.minecraft.nbt.NbtCompound)inv, (net.minecraft.util.collection.DefaultedList)list);
        nbt.put("inventory", (net.minecraft.nbt.NbtElement)inv);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.slots = nbt.getInt("slots");
        this.stored = nbt.getInt("stored");
        net.minecraft.nbt.NbtCompound inv = nbt.getCompound("inventory");
        net.minecraft.util.collection.DefaultedList list = net.minecraft.util.collection.DefaultedList.ofSize((int)this.inventory.size(), (Object)net.minecraft.item.ItemStack.EMPTY);
        net.minecraft.inventory.Inventories.readNbt((net.minecraft.nbt.NbtCompound)inv, (net.minecraft.util.collection.DefaultedList)list);
        for (int i = 0; i < list.size(); ++i) {
            this.inventory.setStack(i, (net.minecraft.item.ItemStack)list.get(i));
        }
    }
}


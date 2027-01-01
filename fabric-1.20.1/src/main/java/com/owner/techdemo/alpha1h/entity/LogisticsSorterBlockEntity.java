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
package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class LogisticsSorterBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    public final net.minecraft.inventory.SimpleInventory inventory = new net.minecraft.inventory.SimpleInventory(9);
    private int route = 0;
    private int sorted = 0;
    private int filters = 9;

    public LogisticsSorterBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha1hBlockEntities.LOGISTICS_SORTER, pos, state);
    }

    public int getRoute() {
        return this.route;
    }

    public void setRoute(int v) {
        this.route = v;
        this.markDirty();
    }

    public int getSorted() {
        return this.sorted;
    }

    public void setSorted(int v) {
        this.sorted = v;
        this.markDirty();
    }

    public int getFilters() {
        return this.filters;
    }

    public void setFilters(int v) {
        this.filters = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, LogisticsSorterBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        int routed = 0;
        for (int i = 0; i < be.inventory.size(); ++i) {
            if (be.inventory.getStack(i).isEmpty()) continue;
            ++routed;
        }
        be.sorted += routed;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (net.minecraft.nbt.NbtElement)this.inventory.toNbtList());
        nbt.putInt("route", this.route);
        nbt.putInt("sorted", this.sorted);
        nbt.putInt("filters", this.filters);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.route = nbt.getInt("route");
        this.sorted = nbt.getInt("sorted");
        this.filters = nbt.getInt("filters");
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1e.Alpha1eBlockEntities
 *  net.minecraft.inventory.SimpleInventory
 *  net.minecraft.item.ItemStack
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
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class StockMonitorBlockEntity
extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int capacity = 576;
    private int ratio = 0;

    public StockMonitorBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1eBlockEntities.STOCK_MONITOR, pos, state);
    }

    public int getCapacity() {
        return this.capacity;
    }

    public int getRatio() {
        return this.ratio;
    }

    public int getCount() {
        int c = 0;
        for (int i = 0; i < this.inventory.size(); ++i) {
            ItemStack s = this.inventory.getStack(i);
            if (s.isEmpty()) continue;
            c += s.getCount();
        }
        return c;
    }

    public static void tick(World world, BlockPos pos, BlockState state, StockMonitorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        int c = 0;
        for (int i = 0; i < be.inventory.size(); ++i) {
            ItemStack s = be.inventory.getStack(i);
            if (s.isEmpty()) continue;
            c += s.getCount();
        }
        be.ratio = (int)Math.min(15L, (long)c * 15L / (long)Math.max(1, be.capacity));
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (NbtElement)this.inventory.toNbtList());
        nbt.putInt("capacity", this.capacity);
        nbt.putInt("ratio", this.ratio);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.capacity = nbt.getInt("capacity");
        this.ratio = nbt.getInt("ratio");
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1e.Alpha1eBlockEntities
 *  net.minecraft.inventory.Inventory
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
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class ItemCounterBlockEntity
extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int total = 0;
    private int recent = 0;
    private int limit = 1000;

    public ItemCounterBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1eBlockEntities.ITEM_COUNTER, pos, state);
    }

    public int getTotal() {
        return this.total;
    }

    public int getRecent() {
        return this.recent;
    }

    public int getLimit() {
        return this.limit;
    }

    public void setLimit(int v) {
        this.limit = v;
        this.markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, ItemCounterBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        BlockEntity beAbove = world.getBlockEntity(pos.down());
        Inventory inv = beAbove instanceof Inventory ? (Inventory)beAbove : null;
        int c = 0;
        if (inv != null) {
            for (int i = 0; i < inv.size(); ++i) {
                ItemStack s = inv.getStack(i);
                if (s.isEmpty()) continue;
                c += s.getCount();
            }
        }
        if (c != be.recent) {
            be.total += Math.max(0, c - be.recent);
            be.recent = c;
            be.markDirty();
        }
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (NbtElement)this.inventory.toNbtList());
        nbt.putInt("total", this.total);
        nbt.putInt("recent", this.recent);
        nbt.putInt("limit", this.limit);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.total = nbt.getInt("total");
        this.recent = nbt.getInt("recent");
        this.limit = nbt.getInt("limit");
    }
}


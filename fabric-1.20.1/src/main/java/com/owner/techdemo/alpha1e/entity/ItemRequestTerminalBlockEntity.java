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

public class ItemRequestTerminalBlockEntity
extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int minStock = 8;
    private int requests = 0;
    private int signal = 0;

    public ItemRequestTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1eBlockEntities.ITEM_REQUEST_TERMINAL, pos, state);
    }

    public int getMinStock() {
        return this.minStock;
    }

    public void setMinStock(int v) {
        this.minStock = v;
        this.markDirty();
    }

    public int getRequests() {
        return this.requests;
    }

    public int getSignal() {
        return this.signal;
    }

    public static void tick(World world, BlockPos pos, BlockState state, ItemRequestTerminalBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int c = 0;
        for (int i = 0; i < be.inventory.size(); ++i) {
            ItemStack s = be.inventory.getStack(i);
            if (s.isEmpty()) continue;
            c += s.getCount();
        }
        int n = be.signal = c < be.minStock ? 15 : 0;
        if (be.signal > 0) {
            ++be.requests;
        }
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (NbtElement)this.inventory.toNbtList());
        nbt.putInt("minStock", this.minStock);
        nbt.putInt("requests", this.requests);
        nbt.putInt("signal", this.signal);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.minStock = nbt.getInt("minStock");
        this.requests = nbt.getInt("requests");
        this.signal = nbt.getInt("signal");
    }
}


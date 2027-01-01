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
package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class RailLoaderBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    public final net.minecraft.inventory.SimpleInventory inventory = new net.minecraft.inventory.SimpleInventory(9);
    private int loaded = 0;
    private int rate = 1;
    private boolean enabled = true;

    public RailLoaderBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha1hBlockEntities.RAIL_LOADER, pos, state);
    }

    public int getLoaded() {
        return this.loaded;
    }

    public void setLoaded(int v) {
        this.loaded = v;
        this.markDirty();
    }

    public int getRate() {
        return this.rate;
    }

    public void setRate(int v) {
        this.rate = v;
        this.markDirty();
    }

    public boolean getEnabled() {
        return this.enabled;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, RailLoaderBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        if (be.enabled) {
            int c = 0;
            for (int i = 0; i < be.inventory.size(); ++i) {
                net.minecraft.item.ItemStack s = be.inventory.getStack(i);
                if (s.isEmpty()) continue;
                c += s.getCount();
            }
            be.loaded += c;
            be.markDirty();
        }
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (net.minecraft.nbt.NbtElement)this.inventory.toNbtList());
        nbt.putInt("loaded", this.loaded);
        nbt.putInt("rate", this.rate);
        nbt.putBoolean("enabled", this.enabled);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.loaded = nbt.getInt("loaded");
        this.rate = nbt.getInt("rate");
        this.enabled = nbt.getBoolean("enabled");
    }
}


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
package com.owner.techdemo.alpha1g.entity;

import com.owner.techdemo.alpha1g.Alpha1gBlockEntities;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class StorageDriveBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    public final net.minecraft.inventory.SimpleInventory inventory = new net.minecraft.inventory.SimpleInventory(9);
    private int tier = 4;
    private boolean formatting = false;
    private int formatted = 0;

    public StorageDriveBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha1gBlockEntities.STORAGE_DRIVE, pos, state);
    }

    public int getTier() {
        return this.tier;
    }

    public void setTier(int v) {
        this.tier = v;
        this.markDirty();
    }

    public boolean getFormatting() {
        return this.formatting;
    }

    public boolean isFormatting() {
        return this.formatting;
    }

    public int getFormatted() {
        return this.formatted;
    }

    public void setFormatted(int v) {
        this.formatted = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, StorageDriveBlockEntity be) {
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
        be.formatted = c;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (net.minecraft.nbt.NbtElement)this.inventory.toNbtList());
        nbt.putInt("tier", this.tier);
        nbt.putBoolean("formatting", this.formatting);
        nbt.putInt("formatted", this.formatted);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.tier = nbt.getInt("tier");
        this.formatting = nbt.getBoolean("formatting");
        this.formatted = nbt.getInt("formatted");
    }
}


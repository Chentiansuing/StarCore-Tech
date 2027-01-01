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

public class NetItemInterfaceBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    public final net.minecraft.inventory.SimpleInventory inventory = new net.minecraft.inventory.SimpleInventory(9);
    private int transferred = 0;
    private int mode = 0;

    public NetItemInterfaceBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha1gBlockEntities.NET_ITEM_INTERFACE, pos, state);
    }

    public int getTransferred() {
        return this.transferred;
    }

    public void setTransferred(int v) {
        this.transferred = v;
        this.markDirty();
    }

    public int getMode() {
        return this.mode;
    }

    public void setMode(int v) {
        this.mode = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NetItemInterfaceBlockEntity be) {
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
        be.transferred = c;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (net.minecraft.nbt.NbtElement)this.inventory.toNbtList());
        nbt.putInt("transferred", this.transferred);
        nbt.putInt("mode", this.mode);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.transferred = nbt.getInt("transferred");
        this.mode = nbt.getInt("mode");
    }
}


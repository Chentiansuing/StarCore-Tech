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

public class VoidCompressorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    public final net.minecraft.inventory.SimpleInventory inventory = new net.minecraft.inventory.SimpleInventory(9);
    private int ratio = 64;
    private int compressed = 0;
    private int input = 0;
    private boolean active = true;

    public VoidCompressorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2cBlockEntities.VOID_COMPRESSOR, pos, state);
    }

    public int getRatio() {
        return this.ratio;
    }

    public void setRatio(int v) {
        this.ratio = v;
        this.markDirty();
    }

    public int getCompressed() {
        return this.compressed;
    }

    public void setCompressed(int v) {
        this.compressed = v;
        this.markDirty();
    }

    public int getInput() {
        return this.input;
    }

    public void setInput(int v) {
        this.input = v;
        this.markDirty();
    }

    public boolean getActive() {
        return this.active;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean v) {
        this.active = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, VoidCompressorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        if (be.active) {
            int c = 0;
            for (int i = 0; i < be.inventory.size(); ++i) {
                net.minecraft.item.ItemStack s = be.inventory.getStack(i);
                if (s.isEmpty()) continue;
                c += s.getCount();
            }
            be.input = c;
            be.compressed += c / be.ratio;
            be.markDirty();
        }
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (net.minecraft.nbt.NbtElement)this.inventory.toNbtList());
        nbt.putInt("ratio", this.ratio);
        nbt.putInt("compressed", this.compressed);
        nbt.putInt("input", this.input);
        nbt.putBoolean("active", this.active);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.ratio = nbt.getInt("ratio");
        this.compressed = nbt.getInt("compressed");
        this.input = nbt.getInt("input");
        this.active = nbt.getBoolean("active");
    }
}


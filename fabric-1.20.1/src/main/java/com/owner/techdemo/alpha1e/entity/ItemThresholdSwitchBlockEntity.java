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

public class ItemThresholdSwitchBlockEntity
extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int threshold = 32;
    private int count = 0;
    private int output = 0;

    public ItemThresholdSwitchBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1eBlockEntities.ITEM_THRESHOLD_SWITCH, pos, state);
    }

    public int getThreshold() {
        return this.threshold;
    }

    public void setThreshold(int v) {
        this.threshold = v;
        this.markDirty();
    }

    public int getCount() {
        return this.count;
    }

    public int getOutput() {
        return this.output;
    }

    public static void tick(World world, BlockPos pos, BlockState state, ItemThresholdSwitchBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        BlockEntity beAbove = world.getBlockEntity(pos.up());
        Inventory inv = beAbove instanceof Inventory ? (Inventory)beAbove : null;
        int c = 0;
        if (inv != null) {
            for (int i = 0; i < inv.size(); ++i) {
                ItemStack s = inv.getStack(i);
                if (s.isEmpty()) continue;
                c += s.getCount();
            }
        }
        be.count = c;
        be.output = c >= be.threshold ? 15 : 0;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (NbtElement)this.inventory.toNbtList());
        nbt.putInt("threshold", this.threshold);
        nbt.putInt("count", this.count);
        nbt.putInt("output", this.output);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.threshold = nbt.getInt("threshold");
        this.count = nbt.getInt("count");
        this.output = nbt.getInt("output");
    }
}


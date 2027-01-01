/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1f.Alpha1fBlockEntities
 *  net.minecraft.inventory.SimpleInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.nbt.NbtElement
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 *  net.minecraft.registry.Registries
 */
package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;

public class CrystallizerBlockEntity
extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int growth = 0;
    private int harvests = 0;

    public int getGrowth() {
        return this.growth;
    }

    public int getHarvests() {
        return this.harvests;
    }

    public CrystallizerBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1fBlockEntities.CRYSTALLIZER, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, CrystallizerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        ItemStack in = be.inventory.getStack(0);
        if (in.isEmpty() || !Registries.ITEM.getId(in.getItem()).getPath().contains("crystal")) {
            return;
        }
        be.growth += 10;
        if (be.growth >= 1000) {
            be.growth = 0;
            in.decrement(1);
            ++be.harvests;
            be.markDirty();
        }
        world.updateComparators(pos, state.getBlock());
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (NbtElement)this.inventory.toNbtList());
        nbt.putInt("growth", this.growth);
        nbt.putInt("harvests", this.harvests);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.growth = nbt.getInt("growth");
        this.harvests = nbt.getInt("harvests");
    }
}


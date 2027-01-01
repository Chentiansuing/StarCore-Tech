/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1f.Alpha1fBlockEntities
 *  net.minecraft.inventory.SimpleInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.ItemConvertible
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.nbt.NbtElement
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 *  net.minecraft.util.Identifier
 *  net.minecraft.registry.Registries
 */
package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemConvertible;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public class OreSifterBlockEntity
extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int progress = 0;
    private int sifted = 0;

    public int getProgress() {
        return this.progress;
    }

    public int getSifted() {
        return this.sifted;
    }

    public OreSifterBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1fBlockEntities.ORE_SIFTER, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, OreSifterBlockEntity be) {
        if (world.isClient) {
            return;
        }
        ItemStack in = be.inventory.getStack(0);
        if (in.isEmpty() || !Registries.ITEM.getId(in.getItem()).getPath().contains("concentrate")) {
            return;
        }
        be.progress += 50;
        if (be.progress >= 1000) {
            be.progress = 0;
            in.decrement(1);
            be.inventory.addStack(new ItemStack((ItemConvertible)Registries.ITEM.get(new Identifier("starcoretech", "crystal_shard"))));
            ++be.sifted;
            be.markDirty();
        }
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (NbtElement)this.inventory.toNbtList());
        nbt.putInt("progress", this.progress);
        nbt.putInt("sifted", this.sifted);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.progress = nbt.getInt("progress");
        this.sifted = nbt.getInt("sifted");
    }
}


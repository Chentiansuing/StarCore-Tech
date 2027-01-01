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

public class OreEnricherMk2BlockEntity
extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int progress = 0;
    private int produced = 0;
    private int energy = 0;

    public int getProgress() {
        return this.progress;
    }

    public int getProduced() {
        return this.produced;
    }

    public int getEnergy() {
        return this.energy;
    }

    public OreEnricherMk2BlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1fBlockEntities.ORE_ENRICHER_MK2, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, OreEnricherMk2BlockEntity be) {
        if (world.isClient) {
            return;
        }
        be.energy = Math.min(100000, be.energy + 500);
        ItemStack in = be.inventory.getStack(0);
        if (in.isEmpty() || !Registries.ITEM.getId(in.getItem()).getPath().contains("concentrate")) {
            return;
        }
        if (be.energy < 5000) {
            return;
        }
        be.energy -= 5000;
        be.progress += 200;
        if (be.progress >= 1000) {
            be.progress = 0;
            in.decrement(1);
            be.inventory.addStack(new ItemStack((ItemConvertible)Registries.ITEM.get(new Identifier("starcoretech", "purified_ingot"))));
            ++be.produced;
            be.markDirty();
        }
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (NbtElement)this.inventory.toNbtList());
        nbt.putInt("progress", this.progress);
        nbt.putInt("produced", this.produced);
        nbt.putInt("energy", this.energy);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.progress = nbt.getInt("progress");
        this.produced = nbt.getInt("produced");
        this.energy = nbt.getInt("energy");
    }
}


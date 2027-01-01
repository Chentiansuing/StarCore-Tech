/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1c.Alpha1cBlockEntities
 *  com.owner.techdemo.energy.EnergyStorage
 *  net.minecraft.inventory.SimpleInventory
 *  net.minecraft.item.Item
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
package com.owner.techdemo.alpha1c.entity;

import com.owner.techdemo.alpha1c.Alpha1cBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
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

public class LunarExtractorBlockEntity
extends BlockEntity {
    private final SimpleInventory inventory = new SimpleInventory(9);
    private final EnergyStorage energy = new EnergyStorage(1000000, 100000);
    private int progress = 0;
    private int produced = 0;

    public LunarExtractorBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1cBlockEntities.LUNAR_EXTRACTOR, pos, state);
    }

    public SimpleInventory getInventory() {
        return this.inventory;
    }

    public EnergyStorage getEnergyStorage() {
        return this.energy;
    }

    public int getProgress() {
        return this.progress;
    }

    public int getProduced() {
        return this.produced;
    }

    public static void tick(World world, BlockPos pos, BlockState state, LunarExtractorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        be.energy.insert(100, false);
        ItemStack input = be.inventory.getStack(0);
        if (input.isEmpty() || be.energy.getEnergy() < 1000) {
            return;
        }
        String id = Registries.ITEM.getId(input.getItem()).getPath();
        if (!id.contains("lunar")) {
            return;
        }
        be.energy.extract(1000, false);
        be.progress += 100;
        if (be.progress >= 5000) {
            be.progress = 0;
            input.decrement(1);
            Item moonstone = (Item)Registries.ITEM.get(new Identifier("starcoretech", "moonstone_ingot"));
            be.inventory.addStack(new ItemStack((ItemConvertible)moonstone));
            ++be.produced;
            be.markDirty();
        }
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (NbtElement)this.inventory.toNbtList());
        nbt.putInt("Progress", this.progress);
        nbt.putInt("Produced", this.produced);
        this.energy.writeNbt(nbt);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.progress = nbt.getInt("Progress");
        this.produced = nbt.getInt("Produced");
        this.energy.readNbt(nbt);
    }
}


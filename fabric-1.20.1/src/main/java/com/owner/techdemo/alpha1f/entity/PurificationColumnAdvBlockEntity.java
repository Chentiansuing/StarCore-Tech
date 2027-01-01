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
import com.owner.techdemo.alpha1f.entity.DistillationTowerBlockEntity;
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

public class PurificationColumnAdvBlockEntity
extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int impurity = 100;
    private int purified = 0;
    private int progress = 0;

    public int getImpurity() {
        return this.impurity;
    }

    public int getPurified() {
        return this.purified;
    }

    public int getProgress() {
        return this.progress;
    }

    public PurificationColumnAdvBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1fBlockEntities.PURIFICATION_COLUMN_ADV, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, PurificationColumnAdvBlockEntity be) {
        DistillationTowerBlockEntity tower;
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 40L != 0L) {
            return;
        }
        BlockEntity below = world.getBlockEntity(pos.down());
        if (below instanceof DistillationTowerBlockEntity && (tower = (DistillationTowerBlockEntity)below).getPurity() > 0) {
            be.impurity = Math.max(0, be.impurity - tower.getPurity());
            be.progress += 10;
            if (be.progress >= 1000) {
                be.progress = 0;
                ++be.purified;
                be.inventory.addStack(new ItemStack((ItemConvertible)Registries.ITEM.get(new Identifier("starcoretech", "purified_ingot"))));
                be.markDirty();
            }
        }
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", (NbtElement)this.inventory.toNbtList());
        nbt.putInt("impurity", this.impurity);
        nbt.putInt("purified", this.purified);
        nbt.putInt("progress", this.progress);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            this.inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.impurity = nbt.getInt("impurity");
        this.purified = nbt.getInt("purified");
        this.progress = nbt.getInt("progress");
    }
}


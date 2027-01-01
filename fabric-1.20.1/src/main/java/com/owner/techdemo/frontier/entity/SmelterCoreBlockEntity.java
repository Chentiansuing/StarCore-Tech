/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.inventory.SimpleInventory
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.item.ItemConvertible
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.nbt.NbtElement
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 *  net.minecraft.registry.Registries
 */
package com.owner.techdemo.frontier.entity;

import com.owner.techdemo.frontier.FrontierBlockEntities;
import com.owner.techdemo.frontier.FrontierBlocks;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ItemConvertible;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;

public class SmelterCoreBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    public final net.minecraft.inventory.SimpleInventory inventory = new net.minecraft.inventory.SimpleInventory(9);
    private int progress = 0;
    private static final int PROGRESS_MAX = 100;
    private boolean formed = false;
    private int fuel = 0;
    private int smelted = 0;

    public SmelterCoreBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(FrontierBlockEntities.SMELTER_CORE, pos, state);
    }

    public boolean detectMultiblock(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos) {
        int casing = 0;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dy = -1; dy <= 1; ++dy) {
                for (int dz = -1; dz <= 1; ++dz) {
                    net.minecraft.block.BlockState s;
                    if (dx == 0 && dy == 0 && dz == 0 || (s = world.getBlockState(pos.add(dx, dy, dz))).getBlock() != FrontierBlocks.SMELTER_CASING) continue;
                    ++casing;
                }
            }
        }
        return casing >= 8;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, SmelterCoreBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        be.formed = be.detectMultiblock(world, pos);
        if (!be.formed) {
            be.markDirty();
            return;
        }
        net.minecraft.item.ItemStack fuelStack = be.inventory.getStack(8);
        if (!(be.fuel > 0 || fuelStack.isEmpty() || fuelStack.getItem() != net.minecraft.item.Items.COAL && fuelStack.getItem() != net.minecraft.item.Items.CHARCOAL)) {
            fuelStack.decrement(1);
            be.fuel = 800;
        }
        net.minecraft.item.ItemStack input = SmelterCoreBlockEntity.findSmeltable(be.inventory);
        if (be.fuel > 0 && input != null) {
            be.fuel -= 10;
            be.progress += 10;
            if (be.progress >= 100) {
                be.progress = 0;
                SmelterCoreBlockEntity.outputResult(be.inventory, input);
                ++be.smelted;
            }
        } else if (be.progress > 0) {
            be.progress = Math.max(0, be.progress - 5);
        }
        be.markDirty();
    }

    private static net.minecraft.item.ItemStack findSmeltable(net.minecraft.inventory.SimpleInventory inv) {
        for (int i = 0; i < 4; ++i) {
            String id;
            net.minecraft.item.ItemStack s = inv.getStack(i);
            if (s.isEmpty() || !(id = net.minecraft.registry.Registries.ITEM.getId(s.getItem()).getPath()).contains("_ore") && !id.contains("raw_") && !id.contains("scrap")) continue;
            return s;
        }
        return null;
    }

    private static void outputResult(net.minecraft.inventory.SimpleInventory inv, net.minecraft.item.ItemStack input) {
        String id = net.minecraft.registry.Registries.ITEM.getId(input.getItem()).getPath();
        net.minecraft.item.Item result = net.minecraft.item.Items.IRON_INGOT;
        if (id.contains("gold")) {
            result = net.minecraft.item.Items.GOLD_INGOT;
        } else if (id.contains("copper")) {
            result = net.minecraft.item.Items.COPPER_INGOT;
        } else if (id.contains("diamond")) {
            result = net.minecraft.item.Items.DIAMOND;
        } else if (id.contains("redstone")) {
            result = net.minecraft.item.Items.REDSTONE;
        } else if (id.contains("coal")) {
            result = net.minecraft.item.Items.COAL;
        }
        for (int i = 4; i < 8; ++i) {
            net.minecraft.item.ItemStack out = inv.getStack(i);
            if (out.isEmpty()) {
                inv.setStack(i, new net.minecraft.item.ItemStack((net.minecraft.item.ItemConvertible)result));
                input.decrement(1);
                return;
            }
            if (out.getItem() != result || out.getCount() >= out.getMaxCount()) continue;
            out.increment(1);
            input.decrement(1);
            return;
        }
    }

    public int getProgress() {
        return this.progress;
    }

    public int getProgressMax() {
        return 100;
    }

    public boolean isFormed() {
        return this.formed;
    }

    public int getFuel() {
        return this.fuel;
    }

    public int getSmelted() {
        return this.smelted;
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Progress", this.progress);
        nbt.putBoolean("Formed", this.formed);
        nbt.putInt("Fuel", this.fuel);
        nbt.putInt("Smelted", this.smelted);
        net.minecraft.nbt.NbtCompound inv = new net.minecraft.nbt.NbtCompound();
        for (int i = 0; i < this.inventory.size(); ++i) {
            net.minecraft.item.ItemStack s = this.inventory.getStack(i);
            if (s.isEmpty()) continue;
            inv.put("slot" + i, (net.minecraft.nbt.NbtElement)s.writeNbt(new net.minecraft.nbt.NbtCompound()));
        }
        nbt.put("Inventory", (net.minecraft.nbt.NbtElement)inv);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.progress = nbt.getInt("Progress");
        this.formed = nbt.getBoolean("Formed");
        this.fuel = nbt.getInt("Fuel");
        this.smelted = nbt.getInt("Smelted");
        net.minecraft.nbt.NbtCompound inv = nbt.getCompound("Inventory");
        for (int i = 0; i < this.inventory.size(); ++i) {
            if (!inv.contains("slot" + i, 10)) continue;
            this.inventory.setStack(i, net.minecraft.item.ItemStack.fromNbt((net.minecraft.nbt.NbtCompound)inv.getCompound("slot" + i)));
        }
    }
}


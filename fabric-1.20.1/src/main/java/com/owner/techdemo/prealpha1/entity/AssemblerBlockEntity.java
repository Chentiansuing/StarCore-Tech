/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.inventory.Inventory
 *  net.minecraft.inventory.SimpleInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.item.ItemConvertible
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.nbt.NbtElement
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ItemConvertible;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class AssemblerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int parts = 0;
    private int progress = 0;
    private int assembled = 0;
    private boolean ready = false;
    private final net.minecraft.inventory.SimpleInventory buffer = new net.minecraft.inventory.SimpleInventory(9);

    public AssemblerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(PreAlpha1BlockEntities.ASSEMBLER, pos, state);
    }

    public int getParts() {
        return this.parts;
    }

    public void setParts(int v) {
        this.parts = v;
        this.markDirty();
    }

    public int getProgress() {
        return this.progress;
    }

    public void setProgress(int v) {
        this.progress = v;
        this.markDirty();
    }

    public int getAssembled() {
        return this.assembled;
    }

    public void setAssembled(int v) {
        this.assembled = v;
        this.markDirty();
    }

    public boolean getReady() {
        return this.ready;
    }

    public boolean isReady() {
        return this.ready;
    }

    public void setReady(boolean v) {
        this.ready = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, AssemblerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        int count = 0;
        for (int i = 0; i < be.buffer.size(); ++i) {
            net.minecraft.item.ItemStack s = be.buffer.getStack(i);
            if (s.isEmpty()) continue;
            count += s.getCount();
        }
        block1: for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.offset(d));
            if (!(e instanceof net.minecraft.inventory.Inventory)) continue;
            net.minecraft.inventory.Inventory inv = (net.minecraft.inventory.Inventory)e;
            for (int i = 0; i < inv.size(); ++i) {
                net.minecraft.item.ItemStack s = inv.getStack(i);
                if (s.isEmpty()) continue;
                net.minecraft.item.ItemStack one = s.copy();
                one.setCount(1);
                if (!AssemblerBlockEntity.insert((net.minecraft.inventory.Inventory)be.buffer, one)) continue;
                s.decrement(1);
                ++count;
                continue block1;
            }
        }
        be.parts = count;
        boolean bl = be.ready = count >= 3;
        if (be.ready) {
            be.progress += 10;
            if (be.progress >= 100) {
                be.progress = 0;
                ++be.assembled;
                int toConsume = 3;
                for (int i = 0; i < be.buffer.size() && toConsume > 0; ++i) {
                    net.minecraft.item.ItemStack s = be.buffer.getStack(i);
                    if (s.isEmpty()) continue;
                    int n = Math.min(s.getCount(), toConsume);
                    s.decrement(n);
                    toConsume -= n;
                }
                for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.offset(d));
                    if (!(e instanceof net.minecraft.inventory.Inventory)) continue;
                    net.minecraft.inventory.Inventory inv = (net.minecraft.inventory.Inventory)e;
                    net.minecraft.item.ItemStack out = new net.minecraft.item.ItemStack((net.minecraft.item.ItemConvertible)net.minecraft.item.Items.IRON_INGOT, 1);
                    AssemblerBlockEntity.insert(inv, out);
                    break;
                }
            }
        }
        be.markDirty();
    }

    private static boolean insert(net.minecraft.inventory.Inventory inv, net.minecraft.item.ItemStack stack) {
        for (int i = 0; i < inv.size(); ++i) {
            net.minecraft.item.ItemStack slot = inv.getStack(i);
            if (slot.isEmpty()) {
                inv.setStack(i, stack.copy());
                stack.setCount(0);
                return true;
            }
            if (slot.getItem() != stack.getItem() || slot.getCount() >= slot.getMaxCount()) continue;
            int n = Math.min(slot.getMaxCount() - slot.getCount(), stack.getCount());
            slot.increment(n);
            stack.decrement(n);
            return true;
        }
        return false;
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("parts", this.parts);
        nbt.putInt("progress", this.progress);
        nbt.putInt("assembled", this.assembled);
        nbt.putBoolean("ready", this.ready);
        net.minecraft.nbt.NbtCompound inv = new net.minecraft.nbt.NbtCompound();
        for (int i = 0; i < this.buffer.size(); ++i) {
            net.minecraft.item.ItemStack s = this.buffer.getStack(i);
            if (s.isEmpty()) continue;
            inv.put("s" + i, (net.minecraft.nbt.NbtElement)s.writeNbt(new net.minecraft.nbt.NbtCompound()));
        }
        nbt.put("buffer", (net.minecraft.nbt.NbtElement)inv);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.parts = nbt.getInt("parts");
        this.progress = nbt.getInt("progress");
        this.assembled = nbt.getInt("assembled");
        this.ready = nbt.getBoolean("ready");
        net.minecraft.nbt.NbtCompound inv = nbt.getCompound("buffer");
        for (int i = 0; i < this.buffer.size(); ++i) {
            if (!inv.contains("s" + i, 10)) continue;
            this.buffer.setStack(i, net.minecraft.item.ItemStack.fromNbt((net.minecraft.nbt.NbtCompound)inv.getCompound("s" + i)));
        }
    }
}


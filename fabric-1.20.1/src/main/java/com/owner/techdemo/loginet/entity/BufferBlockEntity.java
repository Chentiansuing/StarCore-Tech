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
package com.owner.techdemo.loginet.entity;

import com.owner.techdemo.loginet.LogiNetBlockEntities;
import com.owner.techdemo.loginet.entity.StorageCoreBlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class BufferBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int cycles = 0;
    public final net.minecraft.inventory.SimpleInventory buffer = new net.minecraft.inventory.SimpleInventory(9);

    public BufferBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(LogiNetBlockEntities.BUFFER, pos, state);
    }

    public int getCycles() {
        return this.cycles;
    }

    public int getCount() {
        int n = 0;
        for (int i = 0; i < 9; ++i) {
            n += this.buffer.getStack(i).getCount();
        }
        return n;
    }

    public static StorageCoreBlockEntity findCore(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos) {
        for (int x = -6; x <= 6; ++x) {
            for (int y = -3; y <= 3; ++y) {
                for (int z = -6; z <= 6; ++z) {
                    net.minecraft.block.entity.BlockEntity be = world.getBlockEntity(pos.add(x, y, z));
                    if (!(be instanceof StorageCoreBlockEntity)) continue;
                    StorageCoreBlockEntity core = (StorageCoreBlockEntity)be;
                    return core;
                }
            }
        }
        return null;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, BufferBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        ++be.cycles;
        ++be.cycles;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", this.cycles);
        net.minecraft.nbt.NbtCompound b = new net.minecraft.nbt.NbtCompound();
        for (int i = 0; i < 9; ++i) {
            net.minecraft.item.ItemStack s = this.buffer.getStack(i);
            if (s.isEmpty()) continue;
            b.put("s" + i, (net.minecraft.nbt.NbtElement)s.writeNbt(new net.minecraft.nbt.NbtCompound()));
        }
        nbt.put("buf", (net.minecraft.nbt.NbtElement)b);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.cycles = nbt.getInt("cycles");
        net.minecraft.nbt.NbtCompound b = nbt.getCompound("buf");
        for (int i = 0; i < 9; ++i) {
            if (!b.contains("s" + i, 10)) continue;
            this.buffer.setStack(i, net.minecraft.item.ItemStack.fromNbt((net.minecraft.nbt.NbtCompound)b.getCompound("s" + i)));
        }
    }
}


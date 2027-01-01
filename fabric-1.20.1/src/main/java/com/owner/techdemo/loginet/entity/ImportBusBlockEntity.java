/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.inventory.Inventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.loginet.entity;

import com.owner.techdemo.loginet.LogiNetBlockEntities;
import com.owner.techdemo.loginet.entity.StorageCoreBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class ImportBusBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int cycles = 0;
    private net.minecraft.util.math.Direction facing = net.minecraft.util.math.Direction.NORTH;
    private int moved = 0;

    public ImportBusBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(LogiNetBlockEntities.IMPORT, pos, state);
    }

    public int getCycles() {
        return this.cycles;
    }

    public net.minecraft.util.math.Direction getFacing() {
        return this.facing;
    }

    public void setFacing(net.minecraft.util.math.Direction d) {
        this.facing = d;
        this.markDirty();
    }

    public int getMoved() {
        return this.moved;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, ImportBusBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        net.minecraft.block.entity.BlockEntity front = world.getBlockEntity(pos.offset(be.facing));
        StorageCoreBlockEntity core = ImportBusBlockEntity.findCore(world, pos);
        if (front instanceof net.minecraft.inventory.Inventory) {
            net.minecraft.inventory.Inventory inv = (net.minecraft.inventory.Inventory)front;
            if (core != null) {
                for (int i = 0; i < inv.size(); ++i) {
                    int took;
                    net.minecraft.item.ItemStack s = inv.getStack(i);
                    if (s.isEmpty() || (took = core.insert(s, s.getCount())) <= 0) continue;
                    s.decrement(took);
                    be.moved += took;
                    be.markDirty();
                    break;
                }
            }
        }
        ++be.cycles;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", this.cycles);
        nbt.putString("facing", this.facing.getName());
        nbt.putInt("moved", this.moved);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.cycles = nbt.getInt("cycles");
        net.minecraft.util.math.Direction d = net.minecraft.util.math.Direction.byName((String)nbt.getString("facing"));
        this.facing = d == null ? net.minecraft.util.math.Direction.NORTH : d;
        this.moved = nbt.getInt("moved");
    }
}


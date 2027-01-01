/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha1g.entity;

import com.owner.techdemo.alpha1g.Alpha1gBlockEntities;
import com.owner.techdemo.alpha1g.entity.NetCraftCoreBlockEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class CraftingProcessorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int boost = 1;
    private boolean linked = false;
    private int cycles = 0;

    public CraftingProcessorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha1gBlockEntities.CRAFTING_PROCESSOR, pos, state);
    }

    public int getBoost() {
        return this.boost;
    }

    public void setBoost(int v) {
        this.boost = v;
        this.markDirty();
    }

    public boolean getLinked() {
        return this.linked;
    }

    public boolean isLinked() {
        return this.linked;
    }

    public int getCycles() {
        return this.cycles;
    }

    public void setCycles(int v) {
        this.cycles = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, CraftingProcessorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        boolean linked = false;
        for (int dx = -3; dx <= 3; ++dx) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -3; dz <= 3; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (!(e instanceof NetCraftCoreBlockEntity)) continue;
                    linked = true;
                }
            }
        }
        be.linked = linked;
        if (linked) {
            ++be.cycles;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("boost", this.boost);
        nbt.putBoolean("linked", this.linked);
        nbt.putInt("cycles", this.cycles);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.boost = nbt.getInt("boost");
        this.linked = nbt.getBoolean("linked");
        this.cycles = nbt.getInt("cycles");
    }
}


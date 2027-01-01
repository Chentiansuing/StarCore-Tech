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
package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import com.owner.techdemo.greenstone.GreenstoneNetwork;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class GreenstoneComparatorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int mode = 0;
    private int output = 0;
    private int difference = 0;

    public GreenstoneComparatorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(GreenstoneBlockEntities.GREENSTONE_COMPARATOR, pos, state);
    }

    public int getMode() {
        return this.mode;
    }

    public void setMode(int v) {
        this.mode = v;
        this.markDirty();
    }

    public int getOutput() {
        return this.output;
    }

    public void setOutput(int v) {
        this.output = v;
        this.markDirty();
    }

    public int getDifference() {
        return this.difference;
    }

    public void setDifference(int v) {
        this.difference = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, GreenstoneComparatorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int a = GreenstoneNetwork.signalAt(world, pos.west());
        int b = GreenstoneNetwork.signalAt(world, pos.east());
        be.setDifference(Math.abs(a - b));
        be.setOutput(be.getMode() == 0 ? Math.max(a, b) : Math.max(0, a - b));
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("mode", this.mode);
        nbt.putInt("output", this.output);
        nbt.putInt("difference", this.difference);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.mode = nbt.getInt("mode");
        this.output = nbt.getInt("output");
        this.difference = nbt.getInt("difference");
    }
}


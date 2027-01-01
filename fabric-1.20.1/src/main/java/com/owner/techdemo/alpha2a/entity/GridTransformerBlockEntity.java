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
package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class GridTransformerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int input = 0;
    private int output = 0;
    private int ratio = 4;
    private int losses = 0;

    public GridTransformerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2aBlockEntities.GRID_TRANSFORMER, pos, state);
    }

    public int getInput() {
        return this.input;
    }

    public void setInput(int v) {
        this.input = v;
        this.markDirty();
    }

    public int getOutput() {
        return this.output;
    }

    public void setOutput(int v) {
        this.output = v;
        this.markDirty();
    }

    public int getRatio() {
        return this.ratio;
    }

    public void setRatio(int v) {
        this.ratio = v;
        this.markDirty();
    }

    public int getLosses() {
        return this.losses;
    }

    public void setLosses(int v) {
        this.losses = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, GridTransformerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        be.input = world.getReceivedRedstonePower(pos) * 16;
        be.output = Math.max(0, be.input / Math.max(1, be.ratio) - 2);
        be.losses += 2;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("input", this.input);
        nbt.putInt("output", this.output);
        nbt.putInt("ratio", this.ratio);
        nbt.putInt("losses", this.losses);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.input = nbt.getInt("input");
        this.output = nbt.getInt("output");
        this.ratio = nbt.getInt("ratio");
        this.losses = nbt.getInt("losses");
    }
}


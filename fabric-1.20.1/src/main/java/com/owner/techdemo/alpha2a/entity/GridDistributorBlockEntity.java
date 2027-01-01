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

public class GridDistributorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int input = 0;
    private int channels = 4;
    private int perChannel = 0;
    private int distributed = 0;

    public GridDistributorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2aBlockEntities.GRID_DISTRIBUTOR, pos, state);
    }

    public int getInput() {
        return this.input;
    }

    public void setInput(int v) {
        this.input = v;
        this.markDirty();
    }

    public int getChannels() {
        return this.channels;
    }

    public void setChannels(int v) {
        this.channels = v;
        this.markDirty();
    }

    public int getPerChannel() {
        return this.perChannel;
    }

    public void setPerChannel(int v) {
        this.perChannel = v;
        this.markDirty();
    }

    public int getDistributed() {
        return this.distributed;
    }

    public void setDistributed(int v) {
        this.distributed = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, GridDistributorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        be.input = world.getReceivedRedstonePower(pos) * 16;
        be.perChannel = be.input / Math.max(1, be.channels);
        be.distributed += be.perChannel;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("input", this.input);
        nbt.putInt("channels", this.channels);
        nbt.putInt("perChannel", this.perChannel);
        nbt.putInt("distributed", this.distributed);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.input = nbt.getInt("input");
        this.channels = nbt.getInt("channels");
        this.perChannel = nbt.getInt("perChannel");
        this.distributed = nbt.getInt("distributed");
    }
}


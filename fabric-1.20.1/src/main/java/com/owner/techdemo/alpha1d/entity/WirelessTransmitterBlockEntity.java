/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1d.Alpha1dBlockEntities
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha1d.entity;

import com.owner.techdemo.alpha1d.Alpha1dBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class WirelessTransmitterBlockEntity
extends BlockEntity {
    private int channel = 1;
    private int signal = 0;
    private int txCount = 0;

    public WirelessTransmitterBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1dBlockEntities.WIRELESS_TRANSMITTER, pos, state);
    }

    public int getTxCount() {
        return this.txCount;
    }

    public void setChannel(int v) {
        this.channel = v;
        this.markDirty();
    }

    public int getChannel() {
        return this.channel;
    }

    public int getSignal() {
        return this.signal;
    }

    public static void tick(World world, BlockPos pos, BlockState state, WirelessTransmitterBlockEntity be) {
        int power;
        if (world.isClient) {
            return;
        }
        be.signal = power = world.getReceivedRedstonePower(pos);
        ++be.txCount;
        be.markDirty();
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("channel", this.channel);
        nbt.putInt("signal", this.signal);
        nbt.putInt("txCount", this.txCount);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.channel = nbt.getInt("channel");
        this.signal = nbt.getInt("signal");
        this.txCount = nbt.getInt("txCount");
    }
}


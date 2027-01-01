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
import com.owner.techdemo.alpha1d.entity.WirelessTransmitterBlockEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class WirelessReceiverBlockEntity
extends BlockEntity {
    private int channel = 1;
    private int signal = 0;
    private int rxCount = 0;

    public WirelessReceiverBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1dBlockEntities.WIRELESS_RECEIVER, pos, state);
    }

    public int getChannel() {
        return this.channel;
    }

    public int getSignal() {
        return this.signal;
    }

    public int getRxCount() {
        return this.rxCount;
    }

    public void setChannel(int v) {
        this.channel = v;
        this.markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, WirelessReceiverBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int best = 0;
        for (int dx = -16; dx <= 16; ++dx) {
            for (int dz = -16; dz <= 16; ++dz) {
                for (int dy = -4; dy <= 16; ++dy) {
                    WirelessTransmitterBlockEntity t;
                    BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (!(e instanceof WirelessTransmitterBlockEntity) || (t = (WirelessTransmitterBlockEntity)e).getChannel() != be.channel || t.getSignal() <= best) continue;
                    best = t.getSignal();
                }
            }
        }
        be.signal = best;
        if (be.signal > 0) {
            ++be.rxCount;
        }
        be.markDirty();
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("channel", this.channel);
        nbt.putInt("signal", this.signal);
        nbt.putInt("rxCount", this.rxCount);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.channel = nbt.getInt("channel");
        this.signal = nbt.getInt("signal");
        this.rxCount = nbt.getInt("rxCount");
    }
}


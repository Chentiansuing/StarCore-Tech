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
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class NetChannelRouterBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int channel = 1;
    private int capacity = 8;
    private int load = 0;

    public NetChannelRouterBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha1gBlockEntities.NET_CHANNEL_ROUTER, pos, state);
    }

    public int getChannel() {
        return this.channel;
    }

    public void setChannel(int v) {
        this.channel = v;
        this.markDirty();
    }

    public int getCapacity() {
        return this.capacity;
    }

    public void setCapacity(int v) {
        this.capacity = v;
        this.markDirty();
    }

    public int getLoad() {
        return this.load;
    }

    public void setLoad(int v) {
        this.load = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NetChannelRouterBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = 0;
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -4; dz <= 4; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (e == null || !e.getClass().getName().contains("alpha1g")) continue;
                    ++n;
                }
            }
        }
        be.load = Math.min(be.capacity, n);
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("channel", this.channel);
        nbt.putInt("capacity", this.capacity);
        nbt.putInt("load", this.load);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.channel = nbt.getInt("channel");
        this.capacity = nbt.getInt("capacity");
        this.load = nbt.getInt("load");
    }
}


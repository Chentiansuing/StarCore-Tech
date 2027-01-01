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
package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class DemoCentralSystemBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int throughput = 0;
    private int uptime = 0;
    private int nodes = 0;
    private boolean optimal = true;

    public DemoCentralSystemBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Demo1BlockEntities.DEMO_CENTRAL_SYSTEM, pos, state);
    }

    public int getThroughput() {
        return this.throughput;
    }

    public void setThroughput(int v) {
        this.throughput = v;
        this.markDirty();
    }

    public int getUptime() {
        return this.uptime;
    }

    public void setUptime(int v) {
        this.uptime = v;
        this.markDirty();
    }

    public int getNodes() {
        return this.nodes;
    }

    public void setNodes(int v) {
        this.nodes = v;
        this.markDirty();
    }

    public boolean getOptimal() {
        return this.optimal;
    }

    public boolean isOptimal() {
        return this.optimal;
    }

    public void setOptimal(boolean v) {
        this.optimal = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DemoCentralSystemBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = 0;
        for (int dx = -8; dx <= 8; dx += 2) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -8; dz <= 8; dz += 2) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (e == null || !e.getClass().getName().contains("demo1")) continue;
                    ++n;
                }
            }
        }
        be.nodes = n;
        be.throughput = n * 100;
        ++be.uptime;
        be.optimal = n > 3;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("throughput", this.throughput);
        nbt.putInt("uptime", this.uptime);
        nbt.putInt("nodes", this.nodes);
        nbt.putBoolean("optimal", this.optimal);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.throughput = nbt.getInt("throughput");
        this.uptime = nbt.getInt("uptime");
        this.nodes = nbt.getInt("nodes");
        this.optimal = nbt.getBoolean("optimal");
    }
}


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
package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
import com.owner.techdemo.alpha1h.entity.LogisticsHubBlockEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class LogisticsMonitorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int view = 0;
    private int refreshes = 0;
    private int total = 0;

    public LogisticsMonitorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha1hBlockEntities.LOGISTICS_MONITOR, pos, state);
    }

    public int getView() {
        return this.view;
    }

    public void setView(int v) {
        this.view = v;
        this.markDirty();
    }

    public int getRefreshes() {
        return this.refreshes;
    }

    public void setRefreshes(int v) {
        this.refreshes = v;
        this.markDirty();
    }

    public int getTotal() {
        return this.total;
    }

    public void setTotal(int v) {
        this.total = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, LogisticsMonitorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int t = 0;
        for (int dx = -8; dx <= 8; ++dx) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -8; dz <= 8; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (!(e instanceof LogisticsHubBlockEntity)) continue;
                    LogisticsHubBlockEntity h = (LogisticsHubBlockEntity)e;
                    t += h.getThroughput();
                }
            }
        }
        be.total = t;
        ++be.refreshes;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("view", this.view);
        nbt.putInt("refreshes", this.refreshes);
        nbt.putInt("total", this.total);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.view = nbt.getInt("view");
        this.refreshes = nbt.getInt("refreshes");
        this.total = nbt.getInt("total");
    }
}


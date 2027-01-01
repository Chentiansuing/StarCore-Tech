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
import com.owner.techdemo.alpha2a.entity.GridControllerBlockEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class GridMonitorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int view = 0;
    private int refreshes = 0;
    private boolean online = false;

    public GridMonitorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2aBlockEntities.GRID_MONITOR, pos, state);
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

    public boolean getOnline() {
        return this.online;
    }

    public boolean isOnline() {
        return this.online;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, GridMonitorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        boolean any = false;
        for (int dx = -10; dx <= 10; ++dx) {
            for (int dy = -4; dy <= 4; ++dy) {
                for (int dz = -10; dz <= 10; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (!(e instanceof GridControllerBlockEntity)) continue;
                    any = true;
                }
            }
        }
        be.online = any;
        ++be.refreshes;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("view", this.view);
        nbt.putInt("refreshes", this.refreshes);
        nbt.putBoolean("online", this.online);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.view = nbt.getInt("view");
        this.refreshes = nbt.getInt("refreshes");
        this.online = nbt.getBoolean("online");
    }
}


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
package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class ScreenBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int lines = 0;
    private int page = 0;
    private int refresh = 0;
    private boolean online = true;

    public ScreenBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(P13BlockEntities.SCREEN, pos, state);
    }

    public int getLines() {
        return this.lines;
    }

    public void setLines(int v) {
        this.lines = v;
        this.markDirty();
    }

    public int getPage() {
        return this.page;
    }

    public void setPage(int v) {
        this.page = v;
        this.markDirty();
    }

    public int getRefresh() {
        return this.refresh;
    }

    public void setRefresh(int v) {
        this.refresh = v;
        this.markDirty();
    }

    public boolean getOnline() {
        return this.online;
    }

    public boolean isOnline() {
        return this.online;
    }

    public void setOnline(boolean v) {
        this.online = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, ScreenBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = 0;
        for (int dx = -6; dx <= 6; dx += 2) {
            for (int dz = -6; dz <= 6; dz += 2) {
                if (world.getBlockEntity(pos.add(dx, 0, dz)) == null) continue;
                ++n;
            }
        }
        be.setLines(n);
        be.setRefresh(be.getRefresh() + 1);
        be.setOnline(n > 0);
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("lines", this.lines);
        nbt.putInt("page", this.page);
        nbt.putInt("refresh", this.refresh);
        nbt.putBoolean("online", this.online);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.lines = nbt.getInt("lines");
        this.page = nbt.getInt("page");
        this.refresh = nbt.getInt("refresh");
        this.online = nbt.getBoolean("online");
    }
}


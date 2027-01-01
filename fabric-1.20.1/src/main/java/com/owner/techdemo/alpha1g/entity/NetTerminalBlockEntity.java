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
import com.owner.techdemo.alpha1g.entity.NetStorageCoreBlockEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class NetTerminalBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int view = 0;
    private int refreshes = 0;
    private boolean online = false;

    public NetTerminalBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha1gBlockEntities.NET_TERMINAL, pos, state);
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NetTerminalBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        boolean any = false;
        int total = 0;
        for (int dx = -8; dx <= 8; ++dx) {
            for (int dy = -4; dy <= 4; ++dy) {
                for (int dz = -8; dz <= 8; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (!(e instanceof NetStorageCoreBlockEntity)) continue;
                    NetStorageCoreBlockEntity s = (NetStorageCoreBlockEntity)e;
                    total += s.getUsed();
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


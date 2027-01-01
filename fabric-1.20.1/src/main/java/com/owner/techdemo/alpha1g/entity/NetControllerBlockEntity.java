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

public class NetControllerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int channels = 32;
    private int power = 0;
    private boolean online = false;
    private int devices = 0;

    public NetControllerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha1gBlockEntities.NET_CONTROLLER, pos, state);
    }

    public int getChannels() {
        return this.channels;
    }

    public void setChannels(int v) {
        this.channels = v;
        this.markDirty();
    }

    public int getPower() {
        return this.power;
    }

    public void setPower(int v) {
        this.power = v;
        this.markDirty();
    }

    public boolean getOnline() {
        return this.online;
    }

    public boolean isOnline() {
        return this.online;
    }

    public int getDevices() {
        return this.devices;
    }

    public void setDevices(int v) {
        this.devices = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NetControllerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.power = Math.min(100000, be.power + 100);
        int cnt = 0;
        for (int dx = -6; dx <= 6; ++dx) {
            for (int dy = -3; dy <= 3; ++dy) {
                for (int dz = -6; dz <= 6; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (e == null || !e.getClass().getName().contains("alpha1g")) continue;
                    ++cnt;
                }
            }
        }
        be.devices = cnt;
        be.online = be.power > 0 && cnt > 0;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("channels", this.channels);
        nbt.putInt("power", this.power);
        nbt.putBoolean("online", this.online);
        nbt.putInt("devices", this.devices);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.channels = nbt.getInt("channels");
        this.power = nbt.getInt("power");
        this.online = nbt.getBoolean("online");
        this.devices = nbt.getInt("devices");
    }
}


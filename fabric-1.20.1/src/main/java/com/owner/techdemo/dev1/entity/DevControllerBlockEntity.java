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
package com.owner.techdemo.dev1.entity;

import com.owner.techdemo.dev1.Dev1BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class DevControllerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int power = 100;
    private boolean active = true;
    private int links = 0;
    private int cycles = 0;

    public DevControllerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Dev1BlockEntities.DEV_CONTROLLER, pos, state);
    }

    public int getPower() {
        return this.power;
    }

    public void setPower(int v) {
        this.power = v;
        this.markDirty();
    }

    public boolean getActive() {
        return this.active;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean v) {
        this.active = v;
        this.markDirty();
    }

    public int getLinks() {
        return this.links;
    }

    public void setLinks(int v) {
        this.links = v;
        this.markDirty();
    }

    public int getCycles() {
        return this.cycles;
    }

    public void setCycles(int v) {
        this.cycles = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DevControllerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        ++be.cycles;
        int n = 0;
        for (int dx = -5; dx <= 5; ++dx) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -5; dz <= 5; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (e == null || !e.getClass().getName().contains("dev1")) continue;
                    ++n;
                }
            }
        }
        be.links = n;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("power", this.power);
        nbt.putBoolean("active", this.active);
        nbt.putInt("links", this.links);
        nbt.putInt("cycles", this.cycles);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.power = nbt.getInt("power");
        this.active = nbt.getBoolean("active");
        this.links = nbt.getInt("links");
        this.cycles = nbt.getInt("cycles");
    }
}


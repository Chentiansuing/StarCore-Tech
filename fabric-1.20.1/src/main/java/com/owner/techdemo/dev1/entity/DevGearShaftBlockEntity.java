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

public class DevGearShaftBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int speed = 0;
    private int links = 0;
    private int cycles = 0;

    public DevGearShaftBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Dev1BlockEntities.DEV_GEAR_SHAFT, pos, state);
    }

    public int getSpeed() {
        return this.speed;
    }

    public void setSpeed(int v) {
        this.speed = v;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DevGearShaftBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        ++be.cycles;
        be.links = 2;
        be.speed = Math.min(4000, be.speed + 10);
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("speed", this.speed);
        nbt.putInt("links", this.links);
        nbt.putInt("cycles", this.cycles);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.speed = nbt.getInt("speed");
        this.links = nbt.getInt("links");
        this.cycles = nbt.getInt("cycles");
    }
}


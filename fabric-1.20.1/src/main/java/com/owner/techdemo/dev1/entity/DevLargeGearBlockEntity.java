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

public class DevLargeGearBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int teeth = 32;
    private int torque = 0;
    private int links = 0;
    private boolean spinning = false;

    public DevLargeGearBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Dev1BlockEntities.DEV_LARGE_GEAR, pos, state);
    }

    public int getTeeth() {
        return this.teeth;
    }

    public void setTeeth(int v) {
        this.teeth = v;
        this.markDirty();
    }

    public int getTorque() {
        return this.torque;
    }

    public void setTorque(int v) {
        this.torque = v;
        this.markDirty();
    }

    public int getLinks() {
        return this.links;
    }

    public void setLinks(int v) {
        this.links = v;
        this.markDirty();
    }

    public boolean getSpinning() {
        return this.spinning;
    }

    public boolean isSpinning() {
        return this.spinning;
    }

    public void setSpinning(boolean v) {
        this.spinning = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DevLargeGearBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = 0;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dy = -1; dy <= 1; ++dy) {
                for (int dz = -2; dz <= 2; ++dz) {
                    net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                    if (e == null || !e.getClass().getName().contains("dev1")) continue;
                    ++n;
                }
            }
        }
        be.links = n;
        be.torque = n * 15;
        be.spinning = n > 0;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("teeth", this.teeth);
        nbt.putInt("torque", this.torque);
        nbt.putInt("links", this.links);
        nbt.putBoolean("spinning", this.spinning);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.teeth = nbt.getInt("teeth");
        this.torque = nbt.getInt("torque");
        this.links = nbt.getInt("links");
        this.spinning = nbt.getBoolean("spinning");
    }
}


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

public class DemoLaserCutterBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int power = 100;
    private int cuts = 0;
    private int heat = 0;
    private boolean active = false;

    public DemoLaserCutterBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Demo1BlockEntities.DEMO_LASER_CUTTER, pos, state);
    }

    public int getPower() {
        return this.power;
    }

    public void setPower(int v) {
        this.power = v;
        this.markDirty();
    }

    public int getCuts() {
        return this.cuts;
    }

    public void setCuts(int v) {
        this.cuts = v;
        this.markDirty();
    }

    public int getHeat() {
        return this.heat;
    }

    public void setHeat(int v) {
        this.heat = v;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DemoLaserCutterBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.cuts += be.power / 10;
        be.heat = Math.min(100, be.heat + 2);
        be.active = be.power > 0;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("power", this.power);
        nbt.putInt("cuts", this.cuts);
        nbt.putInt("heat", this.heat);
        nbt.putBoolean("active", this.active);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.power = nbt.getInt("power");
        this.cuts = nbt.getInt("cuts");
        this.heat = nbt.getInt("heat");
        this.active = nbt.getBoolean("active");
    }
}


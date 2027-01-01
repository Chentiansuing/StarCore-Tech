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

public class DevGearHousingBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int integrity = 100;
    private int damping = 20;
    private boolean sealed = true;

    public DevGearHousingBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Dev1BlockEntities.DEV_GEAR_HOUSING, pos, state);
    }

    public int getIntegrity() {
        return this.integrity;
    }

    public void setIntegrity(int v) {
        this.integrity = v;
        this.markDirty();
    }

    public int getDamping() {
        return this.damping;
    }

    public void setDamping(int v) {
        this.damping = v;
        this.markDirty();
    }

    public boolean getSealed() {
        return this.sealed;
    }

    public boolean isSealed() {
        return this.sealed;
    }

    public void setSealed(boolean v) {
        this.sealed = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DevGearHousingBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.integrity = Math.min(100, be.integrity + 1);
        be.damping = 20;
        be.sealed = true;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("integrity", this.integrity);
        nbt.putInt("damping", this.damping);
        nbt.putBoolean("sealed", this.sealed);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.integrity = nbt.getInt("integrity");
        this.damping = nbt.getInt("damping");
        this.sealed = nbt.getBoolean("sealed");
    }
}


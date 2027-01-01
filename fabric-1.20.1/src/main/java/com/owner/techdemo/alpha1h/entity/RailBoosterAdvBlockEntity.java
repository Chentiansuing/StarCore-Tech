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
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class RailBoosterAdvBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int power = 100;
    private int boosts = 0;
    private boolean active = true;

    public RailBoosterAdvBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha1hBlockEntities.RAIL_BOOSTER_ADV, pos, state);
    }

    public int getPower() {
        return this.power;
    }

    public void setPower(int v) {
        this.power = v;
        this.markDirty();
    }

    public int getBoosts() {
        return this.boosts;
    }

    public void setBoosts(int v) {
        this.boosts = v;
        this.markDirty();
    }

    public boolean getActive() {
        return this.active;
    }

    public boolean isActive() {
        return this.active;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, RailBoosterAdvBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 5L != 0L) {
            return;
        }
        if (be.active) {
            ++be.boosts;
            be.markDirty();
        }
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("power", this.power);
        nbt.putInt("boosts", this.boosts);
        nbt.putBoolean("active", this.active);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.power = nbt.getInt("power");
        this.boosts = nbt.getInt("boosts");
        this.active = nbt.getBoolean("active");
    }
}


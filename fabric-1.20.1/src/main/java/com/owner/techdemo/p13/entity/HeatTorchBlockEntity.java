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

public class HeatTorchBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int heat = 0;
    private int burnTicks = 0;
    private boolean active = true;

    public HeatTorchBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(P13BlockEntities.HEAT_TORCH, pos, state);
    }

    public int getHeat() {
        return this.heat;
    }

    public void setHeat(int v) {
        this.heat = v;
        this.markDirty();
    }

    public int getBurnTicks() {
        return this.burnTicks;
    }

    public void setBurnTicks(int v) {
        this.burnTicks = v;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, HeatTorchBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        if (be.isActive()) {
            be.setHeat(Math.min(100, be.getHeat() + 1));
            be.setBurnTicks(be.getBurnTicks() + 1);
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("heat", this.heat);
        nbt.putInt("burnTicks", this.burnTicks);
        nbt.putBoolean("active", this.active);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.heat = nbt.getInt("heat");
        this.burnTicks = nbt.getInt("burnTicks");
        this.active = nbt.getBoolean("active");
    }
}


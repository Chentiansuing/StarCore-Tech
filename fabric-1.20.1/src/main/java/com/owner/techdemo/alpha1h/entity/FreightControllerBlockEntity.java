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

public class FreightControllerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int route = 1;
    private boolean signal = false;
    private int cycles = 0;

    public FreightControllerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha1hBlockEntities.FREIGHT_CONTROLLER, pos, state);
    }

    public int getRoute() {
        return this.route;
    }

    public void setRoute(int v) {
        this.route = v;
        this.markDirty();
    }

    public boolean getSignal() {
        return this.signal;
    }

    public boolean isSignal() {
        return this.signal;
    }

    public int getCycles() {
        return this.cycles;
    }

    public void setCycles(int v) {
        this.cycles = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, FreightControllerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        ++be.cycles;
        be.signal = be.cycles % 20 < 10;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("route", this.route);
        nbt.putBoolean("signal", this.signal);
        nbt.putInt("cycles", this.cycles);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.route = nbt.getInt("route");
        this.signal = nbt.getBoolean("signal");
        this.cycles = nbt.getInt("cycles");
    }
}


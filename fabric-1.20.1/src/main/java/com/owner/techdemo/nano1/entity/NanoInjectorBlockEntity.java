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
package com.owner.techdemo.nano1.entity;

import com.owner.techdemo.nano1.Nano1BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class NanoInjectorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int dose = 0;
    private int injected = 0;
    private int pressure = 50;
    private boolean active = false;

    public NanoInjectorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Nano1BlockEntities.NANO_INJECTOR, pos, state);
    }

    public int getDose() {
        return this.dose;
    }

    public void setDose(int v) {
        this.dose = v;
        this.markDirty();
    }

    public int getInjected() {
        return this.injected;
    }

    public void setInjected(int v) {
        this.injected = v;
        this.markDirty();
    }

    public int getPressure() {
        return this.pressure;
    }

    public void setPressure(int v) {
        this.pressure = v;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NanoInjectorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.dose += be.pressure / 10;
        be.injected += be.dose;
        be.active = true;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("dose", this.dose);
        nbt.putInt("injected", this.injected);
        nbt.putInt("pressure", this.pressure);
        nbt.putBoolean("active", this.active);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.dose = nbt.getInt("dose");
        this.injected = nbt.getInt("injected");
        this.pressure = nbt.getInt("pressure");
        this.active = nbt.getBoolean("active");
    }
}


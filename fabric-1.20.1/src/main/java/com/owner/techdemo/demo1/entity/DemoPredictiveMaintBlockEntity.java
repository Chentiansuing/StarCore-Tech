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

public class DemoPredictiveMaintBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int health = 100;
    private int predicted = 0;
    private int maintained = 0;
    private boolean alert = false;

    public DemoPredictiveMaintBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Demo1BlockEntities.DEMO_PREDICTIVE_MAINT, pos, state);
    }

    public int getHealth() {
        return this.health;
    }

    public void setHealth(int v) {
        this.health = v;
        this.markDirty();
    }

    public int getPredicted() {
        return this.predicted;
    }

    public void setPredicted(int v) {
        this.predicted = v;
        this.markDirty();
    }

    public int getMaintained() {
        return this.maintained;
    }

    public void setMaintained(int v) {
        this.maintained = v;
        this.markDirty();
    }

    public boolean getAlert() {
        return this.alert;
    }

    public boolean isAlert() {
        return this.alert;
    }

    public void setAlert(boolean v) {
        this.alert = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, DemoPredictiveMaintBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.health = Math.max(0, be.health - 1);
        be.predicted = 100 - be.health;
        boolean bl = be.alert = be.health < 30;
        if (be.health < 20) {
            be.health = 100;
            ++be.maintained;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("health", this.health);
        nbt.putInt("predicted", this.predicted);
        nbt.putInt("maintained", this.maintained);
        nbt.putBoolean("alert", this.alert);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.health = nbt.getInt("health");
        this.predicted = nbt.getInt("predicted");
        this.maintained = nbt.getInt("maintained");
        this.alert = nbt.getBoolean("alert");
    }
}


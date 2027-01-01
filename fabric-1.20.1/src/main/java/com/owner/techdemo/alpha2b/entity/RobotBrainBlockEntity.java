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
package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class RobotBrainBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int decisions = 0;
    private int learning = 0;
    private int iq = 100;
    private boolean awake = true;

    public RobotBrainBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2bBlockEntities.ROBOT_BRAIN, pos, state);
    }

    public int getDecisions() {
        return this.decisions;
    }

    public void setDecisions(int v) {
        this.decisions = v;
        this.markDirty();
    }

    public int getLearning() {
        return this.learning;
    }

    public void setLearning(int v) {
        this.learning = v;
        this.markDirty();
    }

    public int getIq() {
        return this.iq;
    }

    public void setIq(int v) {
        this.iq = v;
        this.markDirty();
    }

    public boolean getAwake() {
        return this.awake;
    }

    public boolean isAwake() {
        return this.awake;
    }

    public void setAwake(boolean v) {
        this.awake = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, RobotBrainBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        if (be.awake) {
            be.decisions += 2;
            ++be.learning;
            be.markDirty();
        }
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("decisions", this.decisions);
        nbt.putInt("learning", this.learning);
        nbt.putInt("iq", this.iq);
        nbt.putBoolean("awake", this.awake);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.decisions = nbt.getInt("decisions");
        this.learning = nbt.getInt("learning");
        this.iq = nbt.getInt("iq");
        this.awake = nbt.getBoolean("awake");
    }
}


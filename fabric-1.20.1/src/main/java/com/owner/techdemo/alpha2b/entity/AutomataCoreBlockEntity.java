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

public class AutomataCoreBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int tasks = 0;
    private int completed = 0;
    private boolean active = false;
    private int efficiency = 100;

    public AutomataCoreBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2bBlockEntities.AUTOMATA_CORE, pos, state);
    }

    public int getTasks() {
        return this.tasks;
    }

    public void setTasks(int v) {
        this.tasks = v;
        this.markDirty();
    }

    public int getCompleted() {
        return this.completed;
    }

    public void setCompleted(int v) {
        this.completed = v;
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

    public int getEfficiency() {
        return this.efficiency;
    }

    public void setEfficiency(int v) {
        this.efficiency = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, AutomataCoreBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        if (be.tasks > 0) {
            --be.tasks;
            ++be.completed;
            be.active = true;
        } else {
            be.active = false;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("tasks", this.tasks);
        nbt.putInt("completed", this.completed);
        nbt.putBoolean("active", this.active);
        nbt.putInt("efficiency", this.efficiency);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.tasks = nbt.getInt("tasks");
        this.completed = nbt.getInt("completed");
        this.active = nbt.getBoolean("active");
        this.efficiency = nbt.getInt("efficiency");
    }
}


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

public class ComputeGpuBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int shaders = 0;
    private int vram = 4096;
    private int rendered = 0;
    private boolean active = true;

    public ComputeGpuBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2bBlockEntities.COMPUTE_GPU, pos, state);
    }

    public int getShaders() {
        return this.shaders;
    }

    public void setShaders(int v) {
        this.shaders = v;
        this.markDirty();
    }

    public int getVram() {
        return this.vram;
    }

    public void setVram(int v) {
        this.vram = v;
        this.markDirty();
    }

    public int getRendered() {
        return this.rendered;
    }

    public void setRendered(int v) {
        this.rendered = v;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, ComputeGpuBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        if (be.active) {
            be.shaders += 8;
            be.rendered += 16;
            be.markDirty();
        }
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("shaders", this.shaders);
        nbt.putInt("vram", this.vram);
        nbt.putInt("rendered", this.rendered);
        nbt.putBoolean("active", this.active);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.shaders = nbt.getInt("shaders");
        this.vram = nbt.getInt("vram");
        this.rendered = nbt.getInt("rendered");
        this.active = nbt.getBoolean("active");
    }
}


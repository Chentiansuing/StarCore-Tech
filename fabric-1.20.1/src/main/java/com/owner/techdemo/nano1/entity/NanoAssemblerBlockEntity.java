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

public class NanoAssemblerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int atoms = 0;
    private int progress = 0;
    private int cycles = 0;
    private boolean running = false;

    public NanoAssemblerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Nano1BlockEntities.NANO_ASSEMBLER, pos, state);
    }

    public int getAtoms() {
        return this.atoms;
    }

    public void setAtoms(int v) {
        this.atoms = v;
        this.markDirty();
    }

    public int getProgress() {
        return this.progress;
    }

    public void setProgress(int v) {
        this.progress = v;
        this.markDirty();
    }

    public int getCycles() {
        return this.cycles;
    }

    public void setCycles(int v) {
        this.cycles = v;
        this.markDirty();
    }

    public boolean getRunning() {
        return this.running;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void setRunning(boolean v) {
        this.running = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NanoAssemblerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.atoms += 64;
        be.progress = (be.progress + 5) % 100;
        ++be.cycles;
        be.running = true;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("atoms", this.atoms);
        nbt.putInt("progress", this.progress);
        nbt.putInt("cycles", this.cycles);
        nbt.putBoolean("running", this.running);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.atoms = nbt.getInt("atoms");
        this.progress = nbt.getInt("progress");
        this.cycles = nbt.getInt("cycles");
        this.running = nbt.getBoolean("running");
    }
}


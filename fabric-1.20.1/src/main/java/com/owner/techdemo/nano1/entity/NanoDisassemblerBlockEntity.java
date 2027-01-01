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

public class NanoDisassemblerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int atoms = 0;
    private int stored = 0;
    private int cycles = 0;
    private boolean active = false;

    public NanoDisassemblerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Nano1BlockEntities.NANO_DISASSEMBLER, pos, state);
    }

    public int getAtoms() {
        return this.atoms;
    }

    public void setAtoms(int v) {
        this.atoms = v;
        this.markDirty();
    }

    public int getStored() {
        return this.stored;
    }

    public void setStored(int v) {
        this.stored = v;
        this.markDirty();
    }

    public int getCycles() {
        return this.cycles;
    }

    public void setCycles(int v) {
        this.cycles = v;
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

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NanoDisassemblerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.atoms += 32;
        be.stored = Math.min(1000000, be.stored + 32);
        ++be.cycles;
        be.active = true;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("atoms", this.atoms);
        nbt.putInt("stored", this.stored);
        nbt.putInt("cycles", this.cycles);
        nbt.putBoolean("active", this.active);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.atoms = nbt.getInt("atoms");
        this.stored = nbt.getInt("stored");
        this.cycles = nbt.getInt("cycles");
        this.active = nbt.getBoolean("active");
    }
}


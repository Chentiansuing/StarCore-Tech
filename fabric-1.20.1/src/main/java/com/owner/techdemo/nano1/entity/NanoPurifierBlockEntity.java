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

public class NanoPurifierBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int purity = 100;
    private int processed = 0;
    private int cycles = 0;
    private boolean clean = true;

    public NanoPurifierBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Nano1BlockEntities.NANO_PURIFIER, pos, state);
    }

    public int getPurity() {
        return this.purity;
    }

    public void setPurity(int v) {
        this.purity = v;
        this.markDirty();
    }

    public int getProcessed() {
        return this.processed;
    }

    public void setProcessed(int v) {
        this.processed = v;
        this.markDirty();
    }

    public int getCycles() {
        return this.cycles;
    }

    public void setCycles(int v) {
        this.cycles = v;
        this.markDirty();
    }

    public boolean getClean() {
        return this.clean;
    }

    public boolean isClean() {
        return this.clean;
    }

    public void setClean(boolean v) {
        this.clean = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, NanoPurifierBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.processed += 16;
        ++be.cycles;
        be.purity = Math.min(100, be.purity + 1);
        be.clean = be.purity >= 95;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("purity", this.purity);
        nbt.putInt("processed", this.processed);
        nbt.putInt("cycles", this.cycles);
        nbt.putBoolean("clean", this.clean);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.purity = nbt.getInt("purity");
        this.processed = nbt.getInt("processed");
        this.cycles = nbt.getInt("cycles");
        this.clean = nbt.getBoolean("clean");
    }
}


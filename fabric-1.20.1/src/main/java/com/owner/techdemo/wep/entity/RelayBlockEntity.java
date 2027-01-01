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
package com.owner.techdemo.wep.entity;

import com.owner.techdemo.wep.WepBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class RelayBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int cycles = 0;
    public static final int CAPACITY = 8000;
    private int frequency = 1;

    public RelayBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(WepBlockEntities.RELAY, pos, state);
    }

    public int getCycles() {
        return this.cycles;
    }

    public int getFrequency() {
        return this.frequency;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, RelayBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        ++be.cycles;
        ++be.cycles;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", this.cycles);
        nbt.putInt("freq", this.frequency);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.cycles = nbt.getInt("cycles");
        this.frequency = nbt.getInt("freq");
        if (this.frequency == 0) {
            this.frequency = 1;
        }
    }
}


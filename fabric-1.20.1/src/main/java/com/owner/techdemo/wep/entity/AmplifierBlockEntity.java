/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.wep.entity;

import com.owner.techdemo.wep.WepBlockEntities;
import com.owner.techdemo.wep.entity.TransmitterBlockEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class AmplifierBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int cycles = 0;
    public static final int CAPACITY = 8000;
    private int energy = 0;
    private int amplified = 0;

    public AmplifierBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(WepBlockEntities.AMPLIFIER, pos, state);
    }

    public int getCycles() {
        return this.cycles;
    }

    public int getEnergy() {
        return this.energy;
    }

    public int getAmplified() {
        return this.amplified;
    }

    public int receiveEnergy(int a, boolean s) {
        int x = Math.min(a, 8000 - this.energy);
        if (!s) {
            this.energy += x;
            this.markDirty();
        }
        return x;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, AmplifierBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            net.minecraft.block.entity.BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (!(n instanceof TransmitterBlockEntity)) continue;
            TransmitterBlockEntity t = (TransmitterBlockEntity)n;
            if (be.energy <= 0) continue;
            int give = Math.min(50, be.energy);
            t.receiveEnergy(give, false);
            be.energy -= give;
            be.amplified += give;
            be.markDirty();
            break;
        }
        ++be.cycles;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", this.cycles);
        nbt.putInt("energy", this.energy);
        nbt.putInt("amp", this.amplified);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.cycles = nbt.getInt("cycles");
        this.energy = nbt.getInt("energy");
        this.amplified = nbt.getInt("amp");
    }
}


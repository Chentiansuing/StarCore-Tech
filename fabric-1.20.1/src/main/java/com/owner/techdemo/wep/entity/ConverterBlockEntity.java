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

import com.owner.techdemo.steampower.ISteamHandler;
import com.owner.techdemo.wep.WepBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class ConverterBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int cycles = 0;
    private int energy = 0;
    private int converted = 0;
    public static final int CAPACITY = 8000;

    public ConverterBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(WepBlockEntities.CONVERTER, pos, state);
    }

    public int getCycles() {
        return this.cycles;
    }

    public int getEnergy() {
        return this.energy;
    }

    public int getConverted() {
        return this.converted;
    }

    public int extractEnergy(int a, boolean s) {
        int x = Math.min(a, this.energy);
        if (!s) {
            this.energy -= x;
            this.markDirty();
        }
        return x;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, ConverterBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            ISteamHandler s;
            net.minecraft.block.entity.BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (!(n instanceof ISteamHandler) || (s = (ISteamHandler)n).getSteam() < 20) continue;
            s.extractSteam(20, false);
            be.energy = Math.min(8000, be.energy + 80);
            be.converted += 80;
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
        nbt.putInt("conv", this.converted);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.cycles = nbt.getInt("cycles");
        this.energy = nbt.getInt("energy");
        this.converted = nbt.getInt("conv");
    }
}


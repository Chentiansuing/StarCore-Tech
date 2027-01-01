/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1f.Alpha1fBlockEntities
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class GasLiquefierBlockEntity
extends BlockEntity {
    private int pressure = 0;
    private int liquid = 0;
    private int cycles = 0;

    public int getPressure() {
        return this.pressure;
    }

    public int getLiquid() {
        return this.liquid;
    }

    public int getCycles() {
        return this.cycles;
    }

    public GasLiquefierBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1fBlockEntities.GAS_LIQUEFIER, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, GasLiquefierBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int power = world.getReceivedRedstonePower(pos);
        be.pressure = Math.min(100, be.pressure + power);
        if (be.pressure >= 50) {
            be.pressure -= 50;
            be.liquid += 100;
            ++be.cycles;
            be.markDirty();
        }
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("pressure", this.pressure);
        nbt.putInt("liquid", this.liquid);
        nbt.putInt("cycles", this.cycles);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.pressure = nbt.getInt("pressure");
        this.liquid = nbt.getInt("liquid");
        this.cycles = nbt.getInt("cycles");
    }
}


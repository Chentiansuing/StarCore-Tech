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

public class FluidMixerBlockEntity
extends BlockEntity {
    private int ratioA = 50;
    private int mix = 0;
    private int batches = 0;

    public int getRatioA() {
        return this.ratioA;
    }

    public void setRatioA(int v) {
        this.ratioA = Math.max(0, Math.min(100, v));
        this.markDirty();
    }

    public int getMix() {
        return this.mix;
    }

    public int getBatches() {
        return this.batches;
    }

    public FluidMixerBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1fBlockEntities.FLUID_MIXER, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, FluidMixerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 40L != 0L) {
            return;
        }
        be.mix = Math.min(100, be.mix + 5);
        if (be.mix >= 100) {
            be.mix = 0;
            ++be.batches;
            be.markDirty();
        }
        world.updateComparators(pos, state.getBlock());
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("ratioA", this.ratioA);
        nbt.putInt("mix", this.mix);
        nbt.putInt("batches", this.batches);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.ratioA = nbt.getInt("ratioA");
        this.mix = nbt.getInt("mix");
        this.batches = nbt.getInt("batches");
    }
}


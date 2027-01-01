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
package com.owner.techdemo.quantum13.entity;

import com.owner.techdemo.quantum13.Quantum13BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class MatterCompressorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int compressed = 0;
    private int ratio = 4;
    private int saved = 0;

    public MatterCompressorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Quantum13BlockEntities.MATTER_COMPRESSOR, pos, state);
    }

    public int getCompressed() {
        return this.compressed;
    }

    public void setCompressed(int v) {
        this.compressed = v;
        this.markDirty();
    }

    public int getRatio() {
        return this.ratio;
    }

    public void setRatio(int v) {
        this.ratio = v;
        this.markDirty();
    }

    public int getSaved() {
        return this.saved;
    }

    public void setSaved(int v) {
        this.saved = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, MatterCompressorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.setCompressed(be.getCompressed() + be.getRatio());
        be.setSaved(be.getCompressed() - be.getCompressed() / be.getRatio());
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("compressed", this.compressed);
        nbt.putInt("ratio", this.ratio);
        nbt.putInt("saved", this.saved);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.compressed = nbt.getInt("compressed");
        this.ratio = nbt.getInt("ratio");
        this.saved = nbt.getInt("saved");
    }
}


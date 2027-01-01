/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1e.Alpha1eBlockEntities
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha1e.entity;

import com.owner.techdemo.alpha1e.Alpha1eBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class PulseEncoderBlockEntity
extends BlockEntity {
    private int input = 0;
    private int encoded = 0;
    private int emitted = 0;

    public PulseEncoderBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1eBlockEntities.PULSE_ENCODER, pos, state);
    }

    public int getInput() {
        return this.input;
    }

    public int getEncoded() {
        return this.encoded;
    }

    public int getEmitted() {
        return this.emitted;
    }

    public static void tick(World world, BlockPos pos, BlockState state, PulseEncoderBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.input = world.getReceivedRedstonePower(pos);
        int v = Math.max(0, Math.min(15, be.input));
        be.encoded = v / 8 % 2 * 1000 + v / 4 % 2 * 100 + v / 2 % 2 * 10 + v % 2;
        if (be.input > 0) {
            ++be.emitted;
        }
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("input", this.input);
        nbt.putInt("encoded", this.encoded);
        nbt.putInt("emitted", this.emitted);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.input = nbt.getInt("input");
        this.encoded = nbt.getInt("encoded");
        this.emitted = nbt.getInt("emitted");
    }
}


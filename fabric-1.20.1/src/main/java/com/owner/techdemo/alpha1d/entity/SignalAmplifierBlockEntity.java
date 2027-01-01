/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.owner.techdemo.alpha1d.Alpha1dBlockEntities
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.alpha1d.entity;

import com.owner.techdemo.alpha1d.Alpha1dBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class SignalAmplifierBlockEntity
extends BlockEntity {
    private int input = 0;
    private int output = 0;
    private int gain = 2;
    private int lastOutput = 0;
    private int amplified = 0;

    public SignalAmplifierBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1dBlockEntities.SIGNAL_AMPLIFIER, pos, state);
    }

    public int getInput() {
        return this.input;
    }

    public int getOutput() {
        return this.output;
    }

    public int getGain() {
        return this.gain;
    }

    public int getLastOutput() {
        return this.lastOutput;
    }

    public int getAmplified() {
        return this.amplified;
    }

    public void setGain(int v) {
        this.gain = v;
        this.markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, SignalAmplifierBlockEntity be) {
        int power;
        if (world.isClient) {
            return;
        }
        be.input = power = world.getReceivedRedstonePower(pos);
        be.output = Math.min(15, power * be.gain);
        be.amplified = be.amplified + (be.output > power ? 1 : 0);
        if (be.output != be.lastOutput) {
            be.lastOutput = be.output;
            world.updateComparators(pos, state.getBlock());
            be.markDirty();
        }
    }

    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("input", this.input);
        nbt.putInt("output", this.output);
        nbt.putInt("gain", this.gain);
        nbt.putInt("lastOutput", this.lastOutput);
        nbt.putInt("amplified", this.amplified);
    }

    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.input = nbt.getInt("input");
        this.output = nbt.getInt("output");
        this.gain = nbt.getInt("gain");
        this.lastOutput = nbt.getInt("lastOutput");
        this.amplified = nbt.getInt("amplified");
    }
}


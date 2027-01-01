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
package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import com.owner.techdemo.greenstone.GreenstoneNetwork;
import com.owner.techdemo.greenstone.IGreenstoneOutput;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class GreenstoneLatchBlockEntity
extends net.minecraft.block.entity.BlockEntity
implements IGreenstoneOutput {
    private int output = 0;
    private boolean latched = false;

    public GreenstoneLatchBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(GreenstoneBlockEntities.GREENSTONE_LATCH, pos, state);
    }

    @Override
    public int getOutput() {
        return this.output;
    }

    public void setOutput(int v) {
        this.output = v;
        this.markDirty();
    }

    public boolean getLatched() {
        return this.latched;
    }

    public boolean isLatched() {
        return this.latched;
    }

    public void setLatched(boolean v) {
        this.latched = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, GreenstoneLatchBlockEntity be) {
        int rst;
        if (world.isClient) {
            return;
        }
        int in = GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.NORTH);
        if (in > 0) {
            be.setLatched(true);
        }
        if ((rst = GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.SOUTH)) > 0) {
            be.setLatched(false);
        }
        be.setOutput(be.isLatched() ? 15 : 0);
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("output", this.output);
        nbt.putBoolean("latched", this.latched);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.output = nbt.getInt("output");
        this.latched = nbt.getBoolean("latched");
    }
}


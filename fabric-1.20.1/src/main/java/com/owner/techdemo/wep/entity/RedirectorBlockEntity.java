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
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class RedirectorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int cycles = 0;
    public static final int CAPACITY = 8000;
    private net.minecraft.util.math.Direction facing = net.minecraft.util.math.Direction.NORTH;

    public RedirectorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(WepBlockEntities.REDIRECTOR, pos, state);
    }

    public int getCycles() {
        return this.cycles;
    }

    public net.minecraft.util.math.Direction getFacing() {
        return this.facing;
    }

    public void setFacing(net.minecraft.util.math.Direction d) {
        this.facing = d;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, RedirectorBlockEntity be) {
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
        nbt.putString("facing", this.facing.getName());
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.cycles = nbt.getInt("cycles");
        net.minecraft.util.math.Direction d = net.minecraft.util.math.Direction.byName((String)nbt.getString("facing"));
        this.facing = d == null ? net.minecraft.util.math.Direction.NORTH : d;
    }
}


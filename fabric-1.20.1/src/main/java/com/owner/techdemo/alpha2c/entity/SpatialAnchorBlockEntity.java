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
package com.owner.techdemo.alpha2c.entity;

import com.owner.techdemo.alpha2c.Alpha2cBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class SpatialAnchorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int x = 0;
    private int y = 0;
    private int z = 0;
    private boolean anchored = false;

    public SpatialAnchorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2cBlockEntities.SPATIAL_ANCHOR, pos, state);
    }

    public int getX() {
        return this.x;
    }

    public void setX(int v) {
        this.x = v;
        this.markDirty();
    }

    public int getY() {
        return this.y;
    }

    public void setY(int v) {
        this.y = v;
        this.markDirty();
    }

    public int getZ() {
        return this.z;
    }

    public void setZ(int v) {
        this.z = v;
        this.markDirty();
    }

    public boolean getAnchored() {
        return this.anchored;
    }

    public boolean isAnchored() {
        return this.anchored;
    }

    public void setAnchored(boolean v) {
        this.anchored = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, SpatialAnchorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (be.anchored) {
            return;
        }
        be.x = pos.getX();
        be.y = pos.getY();
        be.z = pos.getZ();
        be.anchored = true;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("x", this.x);
        nbt.putInt("y", this.y);
        nbt.putInt("z", this.z);
        nbt.putBoolean("anchored", this.anchored);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.x = nbt.getInt("x");
        this.y = nbt.getInt("y");
        this.z = nbt.getInt("z");
        this.anchored = nbt.getBoolean("anchored");
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class GreenstonePlateBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private boolean pressed = false;
    private int count = 0;

    public GreenstonePlateBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(GreenstoneBlockEntities.GREENSTONE_PLATE, pos, state);
    }

    public boolean getPressed() {
        return this.pressed;
    }

    public boolean isPressed() {
        return this.pressed;
    }

    public void setPressed(boolean v) {
        this.pressed = v;
        this.markDirty();
    }

    public int getCount() {
        return this.count;
    }

    public void setCount(int v) {
        this.count = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, GreenstonePlateBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int n = world.getEntitiesByClass(net.minecraft.entity.Entity.class, net.minecraft.util.math.Box.of((net.minecraft.util.math.Vec3d)pos.up().toCenterPos(), (double)1.0, (double)1.0, (double)1.0), e -> true).size();
        be.setPressed(n > 0);
        be.setCount(n);
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("pressed", this.pressed);
        nbt.putInt("count", this.count);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.pressed = nbt.getBoolean("pressed");
        this.count = nbt.getInt("count");
    }
}


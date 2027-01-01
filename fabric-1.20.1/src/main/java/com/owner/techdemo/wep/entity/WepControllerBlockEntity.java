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
package com.owner.techdemo.wep.entity;

import com.owner.techdemo.wep.WepBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class WepControllerBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int cycles = 0;
    public static final int CAPACITY = 8000;
    private boolean enabled = false;

    public WepControllerBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(WepBlockEntities.CONTROLLER, pos, state);
    }

    public int getCycles() {
        return this.cycles;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, WepControllerBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        be.enabled = world.getReceivedRedstonePower(pos) > 0;
        ++be.cycles;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", this.cycles);
        nbt.putBoolean("enabled", this.enabled);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.cycles = nbt.getInt("cycles");
        this.enabled = nbt.getBoolean("enabled");
    }
}


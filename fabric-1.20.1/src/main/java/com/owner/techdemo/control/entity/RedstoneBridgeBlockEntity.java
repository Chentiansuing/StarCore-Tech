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
package com.owner.techdemo.control.entity;

import com.owner.techdemo.control.ControlBlockEntities;
import com.owner.techdemo.control.entity.PowerMeterBlockEntity;
import com.owner.techdemo.control.entity.SensorNodeBlockEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class RedstoneBridgeBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int value = 0;

    public RedstoneBridgeBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(ControlBlockEntities.BRIDGE, pos, state);
    }

    public int getValue() {
        return this.value;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, RedstoneBridgeBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        int v = 0;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            net.minecraft.block.entity.BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof SensorNodeBlockEntity) {
                SensorNodeBlockEntity s = (SensorNodeBlockEntity)n;
                v = Math.max(v, s.getValue());
            }
            if (!(n instanceof PowerMeterBlockEntity)) continue;
            PowerMeterBlockEntity m = (PowerMeterBlockEntity)n;
            v = Math.max(v, m.getValue());
        }
        be.value = Math.min(15, v / 100);
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("value", this.value);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.value = nbt.getInt("value");
    }
}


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

import com.owner.techdemo.api.IRotarySource;
import com.owner.techdemo.control.ControlBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class RpmMeterBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int value = 0;

    public RpmMeterBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(ControlBlockEntities.RPM_METER, pos, state);
    }

    public int getValue() {
        return this.value;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, RpmMeterBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        float peak = 0.0f;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            net.minecraft.block.entity.BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (!(n instanceof IRotarySource)) continue;
            IRotarySource r = (IRotarySource)n;
            peak = Math.max(peak, r.getOutputRpm());
        }
        be.value = (int)(peak * 100.0f);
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


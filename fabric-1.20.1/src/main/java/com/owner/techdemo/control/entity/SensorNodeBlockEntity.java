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

import com.owner.techdemo.api.IEnergyHandler;
import com.owner.techdemo.api.IRotarySource;
import com.owner.techdemo.control.ControlBlockEntities;
import com.owner.techdemo.steampower.ISteamHandler;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class SensorNodeBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int value = 0;
    private int kind = 0;

    public SensorNodeBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(ControlBlockEntities.SENSOR, pos, state);
    }

    public int getValue() {
        return this.value;
    }

    public int getKind() {
        return this.kind;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, SensorNodeBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        int val = 0;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            net.minecraft.block.entity.BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof IEnergyHandler) {
                IEnergyHandler e = (IEnergyHandler)n;
                val = e.getEnergy();
                be.kind = 0;
                break;
            }
            if (n instanceof ISteamHandler) {
                ISteamHandler s = (ISteamHandler)n;
                val = s.getSteam();
                be.kind = 1;
                break;
            }
            if (!(n instanceof IRotarySource)) continue;
            IRotarySource r = (IRotarySource)n;
            val = (int)(r.getOutputRpm() * 100.0f);
            be.kind = 2;
            break;
        }
        be.value = val;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("value", this.value);
        nbt.putInt("kind", this.kind);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.value = nbt.getInt("value");
        this.kind = nbt.getInt("kind");
    }
}


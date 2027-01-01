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
import com.owner.techdemo.control.ControlBlockEntities;
import com.owner.techdemo.control.entity.SensorNodeBlockEntity;
import com.owner.techdemo.steampower.ISteamHandler;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class StatusDisplayBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int value = 0;

    public StatusDisplayBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(ControlBlockEntities.DISPLAY, pos, state);
    }

    public int getValue() {
        return this.value;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, StatusDisplayBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        int v = 0;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            Object s;
            net.minecraft.block.entity.BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof SensorNodeBlockEntity) {
                s = (SensorNodeBlockEntity)n;
                v = Math.max(v, ((SensorNodeBlockEntity)((Object)s)).getValue());
            }
            if (n instanceof IEnergyHandler) {
                IEnergyHandler e = (IEnergyHandler)n;
                v = Math.max(v, e.getEnergy());
            }
            if (!(n instanceof ISteamHandler)) continue;
            ISteamHandler sh = (ISteamHandler)n;
            v = Math.max(v, sh.getSteam());
        }
        be.value = v;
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


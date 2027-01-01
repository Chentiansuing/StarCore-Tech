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

public class AlarmBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int value = 0;
    private boolean alerting = false;
    private int alerts = 0;

    public AlarmBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(ControlBlockEntities.ALARM, pos, state);
    }

    public int getValue() {
        return this.value;
    }

    public boolean isAlerting() {
        return this.alerting;
    }

    public int getAlerts() {
        return this.alerts;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, AlarmBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        boolean alert = false;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            IRotarySource r;
            ISteamHandler s;
            IEnergyHandler e;
            net.minecraft.block.entity.BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof IEnergyHandler && (e = (IEnergyHandler)n).getCapacity() > 0 && e.getEnergy() * 100 / e.getCapacity() < 10) {
                alert = true;
            }
            if (n instanceof ISteamHandler && (s = (ISteamHandler)n).getCapacity() > 0 && s.getSteam() * 100 / s.getCapacity() < 10) {
                alert = true;
            }
            if (!(n instanceof IRotarySource) || !((r = (IRotarySource)n).getOutputRpm() > 4.5f)) continue;
            alert = true;
        }
        be.alerting = alert;
        if (alert) {
            ++be.alerts;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("value", this.value);
        nbt.putBoolean("alert", this.alerting);
        nbt.putInt("alerts", this.alerts);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.value = nbt.getInt("value");
        this.alerting = nbt.getBoolean("alert");
        this.alerts = nbt.getInt("alerts");
    }
}


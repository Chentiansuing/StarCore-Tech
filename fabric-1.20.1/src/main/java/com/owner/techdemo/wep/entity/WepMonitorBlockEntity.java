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
import com.owner.techdemo.wep.entity.ReceiverBlockEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class WepMonitorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int cycles = 0;
    public static final int CAPACITY = 8000;
    private int linkedCount = 0;
    private float peakEff = 0.0f;

    public WepMonitorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(WepBlockEntities.MONITOR, pos, state);
    }

    public int getCycles() {
        return this.cycles;
    }

    public int getLinkedCount() {
        return this.linkedCount;
    }

    public float getPeakEff() {
        return this.peakEff;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, WepMonitorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        int linked = 0;
        float eff = 0.0f;
        for (int x = -8; x <= 8; x += 2) {
            for (int y = -4; y <= 4; y += 2) {
                for (int z = -8; z <= 8; z += 2) {
                    ReceiverBlockEntity r;
                    net.minecraft.block.entity.BlockEntity n = world.getBlockEntity(pos.add(x, y, z));
                    if (!(n instanceof ReceiverBlockEntity) || !(r = (ReceiverBlockEntity)n).isLinked()) continue;
                    ++linked;
                    eff = Math.max(eff, r.getEfficiency());
                }
            }
        }
        be.linkedCount = linked;
        be.peakEff = eff;
        ++be.cycles;
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", this.cycles);
        nbt.putInt("linked", this.linkedCount);
        nbt.putFloat("eff", this.peakEff);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.cycles = nbt.getInt("cycles");
        this.linkedCount = nbt.getInt("linked");
        this.peakEff = nbt.getFloat("eff");
    }
}


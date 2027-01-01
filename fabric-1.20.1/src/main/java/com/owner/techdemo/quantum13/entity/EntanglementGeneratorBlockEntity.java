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
package com.owner.techdemo.quantum13.entity;

import com.owner.techdemo.quantum13.Quantum13BlockEntities;
import com.owner.techdemo.quantum13.QuantumSim;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class EntanglementGeneratorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int fidelity = 100;
    private int distance = 0;
    private boolean paired = false;

    public EntanglementGeneratorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Quantum13BlockEntities.ENTANGLEMENT_GENERATOR, pos, state);
    }

    public int getFidelity() {
        return this.fidelity;
    }

    public void setFidelity(int v) {
        this.fidelity = v;
        this.markDirty();
    }

    public int getDistance() {
        return this.distance;
    }

    public void setDistance(int v) {
        this.distance = v;
        this.markDirty();
    }

    public boolean getPaired() {
        return this.paired;
    }

    public boolean isPaired() {
        return this.paired;
    }

    public void setPaired(boolean v) {
        this.paired = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, EntanglementGeneratorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        int best = 0;
        int bestDist = 0;
        for (int dx = -32; dx <= 32; dx += 4) {
            for (int dz = -32; dz <= 32; dz += 4) {
                int d;
                EntanglementGeneratorBlockEntity other;
                net.minecraft.block.entity.BlockEntity e;
                net.minecraft.util.math.BlockPos p = pos.add(dx, 0, dz);
                if (p.equals((Object)pos) || !((e = world.getBlockEntity(p)) instanceof EntanglementGeneratorBlockEntity) || (other = (EntanglementGeneratorBlockEntity)e) == be || (d = (int)Math.sqrt(dx * dx + dz * dz)) <= bestDist) continue;
                bestDist = d;
                best = (int)(QuantumSim.entanglementFidelity(d) * 100.0);
            }
        }
        be.setDistance(bestDist);
        be.setFidelity(best);
        be.setPaired(best > 0);
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("fidelity", this.fidelity);
        nbt.putInt("distance", this.distance);
        nbt.putBoolean("paired", this.paired);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.fidelity = nbt.getInt("fidelity");
        this.distance = nbt.getInt("distance");
        this.paired = nbt.getBoolean("paired");
    }
}


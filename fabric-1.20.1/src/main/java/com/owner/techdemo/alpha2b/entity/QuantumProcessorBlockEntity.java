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
package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class QuantumProcessorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int qubits = 16;
    private int operations = 0;
    private int coherence = 100;
    private boolean stable = true;

    public QuantumProcessorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Alpha2bBlockEntities.QUANTUM_PROCESSOR, pos, state);
    }

    public int getQubits() {
        return this.qubits;
    }

    public void setQubits(int v) {
        this.qubits = v;
        this.markDirty();
    }

    public int getOperations() {
        return this.operations;
    }

    public void setOperations(int v) {
        this.operations = v;
        this.markDirty();
    }

    public int getCoherence() {
        return this.coherence;
    }

    public void setCoherence(int v) {
        this.coherence = v;
        this.markDirty();
    }

    public boolean getStable() {
        return this.stable;
    }

    public boolean isStable() {
        return this.stable;
    }

    public void setStable(boolean v) {
        this.stable = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, QuantumProcessorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 10L != 0L) {
            return;
        }
        if (be.stable) {
            be.operations += be.qubits * be.qubits;
            be.coherence = Math.max(0, be.coherence - 1);
        }
        if (be.coherence <= 0) {
            be.coherence = 100;
            be.stable = true;
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("qubits", this.qubits);
        nbt.putInt("operations", this.operations);
        nbt.putInt("coherence", this.coherence);
        nbt.putBoolean("stable", this.stable);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.qubits = nbt.getInt("qubits");
        this.operations = nbt.getInt("operations");
        this.coherence = nbt.getInt("coherence");
        this.stable = nbt.getBoolean("stable");
    }
}


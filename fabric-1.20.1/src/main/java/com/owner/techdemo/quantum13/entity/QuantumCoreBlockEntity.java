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
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class QuantumCoreBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int coherence = 1000;
    private int qubits = 1;
    private int gates = 0;

    public QuantumCoreBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Quantum13BlockEntities.QUANTUM_CORE, pos, state);
    }

    public int getCoherence() {
        return this.coherence;
    }

    public void setCoherence(int v) {
        this.coherence = v;
        this.markDirty();
    }

    public int getQubits() {
        return this.qubits;
    }

    public void setQubits(int v) {
        this.qubits = v;
        this.markDirty();
    }

    public int getGates() {
        return this.gates;
    }

    public void setGates(int v) {
        this.gates = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, QuantumCoreBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        be.setCoherence(Math.max(0, be.getCoherence() - 5));
        if (be.getCoherence() < 100) {
            be.setQubits(1);
        }
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("coherence", this.coherence);
        nbt.putInt("qubits", this.qubits);
        nbt.putInt("gates", this.gates);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.coherence = nbt.getInt("coherence");
        this.qubits = nbt.getInt("qubits");
        this.gates = nbt.getInt("gates");
    }
}


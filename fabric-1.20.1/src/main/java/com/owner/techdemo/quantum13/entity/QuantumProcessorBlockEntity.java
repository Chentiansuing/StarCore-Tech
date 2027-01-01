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

public class QuantumProcessorBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int operations = 0;
    private int fidelity = 100;
    private int mode = 0;

    public QuantumProcessorBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(Quantum13BlockEntities.QUANTUM_PROCESSOR, pos, state);
    }

    public int getOperations() {
        return this.operations;
    }

    public void setOperations(int v) {
        this.operations = v;
        this.markDirty();
    }

    public int getFidelity() {
        return this.fidelity;
    }

    public void setFidelity(int v) {
        this.fidelity = v;
        this.markDirty();
    }

    public int getMode() {
        return this.mode;
    }

    public void setMode(int v) {
        this.mode = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, QuantumProcessorBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 20L != 0L) {
            return;
        }
        QuantumSim.Qubit q = new QuantumSim.Qubit();
        for (int i = 0; i < 4; ++i) {
            if (be.getMode() == 0) {
                QuantumSim.hadamard(q);
                continue;
            }
            if (be.getMode() == 1) {
                QuantumSim.pauliX(q);
                continue;
            }
            QuantumSim.pauliZ(q);
        }
        be.setOperations(be.getOperations() + 4);
        be.setFidelity((int)(q.coherence * 100.0));
        be.markDirty();
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("operations", this.operations);
        nbt.putInt("fidelity", this.fidelity);
        nbt.putInt("mode", this.mode);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.operations = nbt.getInt("operations");
        this.fidelity = nbt.getInt("fidelity");
        this.mode = nbt.getInt("mode");
    }
}


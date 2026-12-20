package com.owner.techdemo.quantum13.entity;

import com.owner.techdemo.quantum13.Quantum13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 2: 量子核心 - 维持量子比特，相干性随时间衰减，需稳定器维持 */
public class QuantumCoreBlockEntity extends BlockEntity {
    private int coherence = 1000;
    private int qubits = 1;
    private int gates = 0;
    public QuantumCoreBlockEntity(BlockPos pos, BlockState state) { super(Quantum13BlockEntities.QUANTUM_CORE, pos, state); }
    public int getCoherence() { return coherence; }
    public void setCoherence(int v) { this.coherence = v; markDirty(); }
    public int getQubits() { return qubits; }
    public void setQubits(int v) { this.qubits = v; markDirty(); }
    public int getGates() { return gates; }
    public void setGates(int v) { this.gates = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, QuantumCoreBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        // 相干性衰减（每 20 tick）；越高保真度越好
        be.setCoherence(Math.max(0, be.getCoherence() - 5));
        if (be.getCoherence() < 100) { be.setQubits(1); }
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("coherence", coherence);
        nbt.putInt("qubits", qubits);
        nbt.putInt("gates", gates); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.coherence = nbt.getInt("coherence");
        this.qubits = nbt.getInt("qubits");
        this.gates = nbt.getInt("gates"); }
}

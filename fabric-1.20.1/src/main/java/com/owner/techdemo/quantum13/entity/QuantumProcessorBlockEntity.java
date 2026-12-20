package com.owner.techdemo.quantum13.entity;

import com.owner.techdemo.quantum13.Quantum13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 2: 量子处理器 - 执行 Hadamard/X/Z 门序列，统计门操作数 */
public class QuantumProcessorBlockEntity extends BlockEntity {
    private int operations = 0;
    private int fidelity = 100;
    private int mode = 0;
    public QuantumProcessorBlockEntity(BlockPos pos, BlockState state) { super(Quantum13BlockEntities.QUANTUM_PROCESSOR, pos, state); }
    public int getOperations() { return operations; }
    public void setOperations(int v) { this.operations = v; markDirty(); }
    public int getFidelity() { return fidelity; }
    public void setFidelity(int v) { this.fidelity = v; markDirty(); }
    public int getMode() { return mode; }
    public void setMode(int v) { this.mode = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, QuantumProcessorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        com.owner.techdemo.quantum13.QuantumSim.Qubit q = new com.owner.techdemo.quantum13.QuantumSim.Qubit();
        for (int i=0;i<4;i++) {
            if (be.getMode()==0) com.owner.techdemo.quantum13.QuantumSim.hadamard(q);
            else if (be.getMode()==1) com.owner.techdemo.quantum13.QuantumSim.pauliX(q);
            else com.owner.techdemo.quantum13.QuantumSim.pauliZ(q);
        }
        be.setOperations(be.getOperations()+4);
        be.setFidelity((int)(q.coherence*100));
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("operations", operations);
        nbt.putInt("fidelity", fidelity);
        nbt.putInt("mode", mode); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.operations = nbt.getInt("operations");
        this.fidelity = nbt.getInt("fidelity");
        this.mode = nbt.getInt("mode"); }
}

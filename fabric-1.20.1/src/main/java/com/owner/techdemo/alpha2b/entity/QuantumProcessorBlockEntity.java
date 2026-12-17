package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build51a: 量子处理器 - 量子比特叠加计算 */
public class QuantumProcessorBlockEntity extends BlockEntity {
    private int qubits = 16;
    private int operations = 0;
    private int coherence = 100;
    private boolean stable = true;
    public QuantumProcessorBlockEntity(BlockPos pos, BlockState state) { super(Alpha2bBlockEntities.QUANTUM_PROCESSOR, pos, state); }
    public int getQubits() { return qubits; }
    public void setQubits(int v) { this.qubits = v; markDirty(); }
    public int getOperations() { return operations; }
    public void setOperations(int v) { this.operations = v; markDirty(); }
    public int getCoherence() { return coherence; }
    public void setCoherence(int v) { this.coherence = v; markDirty(); }
    public boolean getStable() { return stable; }
    public boolean isStable() { return stable; }
    public void setStable(boolean v) { this.stable = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, QuantumProcessorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        if (be.stable) { be.operations += be.qubits * be.qubits; be.coherence = Math.max(0, be.coherence - 1); }
        if (be.coherence <= 0) { be.coherence = 100; be.stable = true; }
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("qubits", qubits);
        nbt.putInt("operations", operations);
        nbt.putInt("coherence", coherence);
        nbt.putBoolean("stable", stable);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.qubits = nbt.getInt("qubits");
        this.operations = nbt.getInt("operations");
        this.coherence = nbt.getInt("coherence");
        this.stable = nbt.getBoolean("stable");
    }
}

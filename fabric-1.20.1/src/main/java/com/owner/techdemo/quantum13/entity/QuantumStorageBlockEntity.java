package com.owner.techdemo.quantum13.entity;

import com.owner.techdemo.quantum13.Quantum13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 2: 量子存储阵列 - 叠加态存储，统计存储单元与占用率 */
public class QuantumStorageBlockEntity extends BlockEntity {
    private int cells = 16;
    private int used = 0;
    private boolean stable = true;
    public QuantumStorageBlockEntity(BlockPos pos, BlockState state) { super(Quantum13BlockEntities.QUANTUM_STORAGE, pos, state); }
    public int getCells() { return cells; }
    public void setCells(int v) { this.cells = v; markDirty(); }
    public int getUsed() { return used; }
    public void setUsed(int v) { this.used = v; markDirty(); }
    public boolean getStable() { return stable; }
    public boolean isStable() { return stable; }
    public void setStable(boolean v) { this.stable = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, QuantumStorageBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-2;dx<=2;dx++) for (int dz=-2;dz<=2;dz++) {
            if (world.getBlockEntity(pos.add(dx,0,dz))!=null) n++; }
        be.setUsed(n); be.setStable(n <= be.getCells());
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("cells", cells);
        nbt.putInt("used", used);
        nbt.putBoolean("stable", stable); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.cells = nbt.getInt("cells");
        this.used = nbt.getInt("used");
        this.stable = nbt.getBoolean("stable"); }
}

package com.owner.techdemo.quantum13.entity;

import com.owner.techdemo.quantum13.Quantum13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 2: 量子隧道扫描仪 - 无视遮挡扫描远处方块，统计发现数 */
public class QuantumScannerBlockEntity extends BlockEntity {
    private int scanned = 0;
    private int range = 24;
    private int found = 0;
    public QuantumScannerBlockEntity(BlockPos pos, BlockState state) { super(Quantum13BlockEntities.QUANTUM_SCANNER, pos, state); }
    public int getScanned() { return scanned; }
    public void setScanned(int v) { this.scanned = v; markDirty(); }
    public int getRange() { return range; }
    public void setRange(int v) { this.range = v; markDirty(); }
    public int getFound() { return found; }
    public void setFound(int v) { this.found = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, QuantumScannerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-be.getRange();dx<=be.getRange();dx+=4)
            for (int dz=-be.getRange();dz<=be.getRange();dz+=4) {
                net.minecraft.block.BlockState st = world.getBlockState(pos.add(dx,0,dz));
                if (!st.isAir()) n++;
            }
        be.setScanned(n); be.setFound(be.getFound()+n); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("scanned", scanned);
        nbt.putInt("range", range);
        nbt.putInt("found", found); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.scanned = nbt.getInt("scanned");
        this.range = nbt.getInt("range");
        this.found = nbt.getInt("found"); }
}

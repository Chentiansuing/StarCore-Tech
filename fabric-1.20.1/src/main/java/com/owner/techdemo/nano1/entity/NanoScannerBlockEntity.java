package com.owner.techdemo.nano1.entity;

import com.owner.techdemo.nano1.Nano1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Alpha 1: 纳米扫描仪 - 扫描周围方块并分析分子结构 */
public class NanoScannerBlockEntity extends BlockEntity {
    private int scanned = 0;
    private int structures = 0;
    private int precision = 99;
    private boolean active = false;
    public NanoScannerBlockEntity(BlockPos pos, BlockState state) { super(Nano1BlockEntities.NANO_SCANNER, pos, state); }
    public int getScanned() { return scanned; }
    public void setScanned(int v) { this.scanned = v; markDirty(); }
    public int getStructures() { return structures; }
    public void setStructures(int v) { this.structures = v; markDirty(); }
    public int getPrecision() { return precision; }
    public void setPrecision(int v) { this.precision = v; markDirty(); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NanoScannerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-5;dx<=5;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-5;dz<=5;dz++) {
            if (!world.getBlockState(pos.add(dx,dy,dz)).isAir()) n++;
        }
        be.scanned = n; be.structures = n * be.precision / 100; be.active = true; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("scanned", scanned);
        nbt.putInt("structures", structures);
        nbt.putInt("precision", precision);
        nbt.putBoolean("active", active); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.scanned = nbt.getInt("scanned");
        this.structures = nbt.getInt("structures");
        this.precision = nbt.getInt("precision");
        this.active = nbt.getBoolean("active"); }
}

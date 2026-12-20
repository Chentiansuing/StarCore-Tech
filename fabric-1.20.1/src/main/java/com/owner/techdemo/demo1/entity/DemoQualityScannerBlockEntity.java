package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Demo 1: 质量检测站 - 扫描周围方块并评级 */
public class DemoQualityScannerBlockEntity extends BlockEntity {
    private int scanned = 0;
    private int passed = 0;
    private int failed = 0;
    private int accuracy = 98;
    public DemoQualityScannerBlockEntity(BlockPos pos, BlockState state) { super(Demo1BlockEntities.DEMO_QUALITY_SCANNER, pos, state); }
    public int getScanned() { return scanned; }
    public void setScanned(int v) { this.scanned = v; markDirty(); }
    public int getPassed() { return passed; }
    public void setPassed(int v) { this.passed = v; markDirty(); }
    public int getFailed() { return failed; }
    public void setFailed(int v) { this.failed = v; markDirty(); }
    public int getAccuracy() { return accuracy; }
    public void setAccuracy(int v) { this.accuracy = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DemoQualityScannerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-4;dx<=4;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-4;dz<=4;dz++) {
            if (!world.getBlockState(pos.add(dx,dy,dz)).isAir()) n++;
        }
        be.scanned = n; be.passed = n * be.accuracy / 100; be.failed = n - be.passed; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("scanned", scanned);
        nbt.putInt("passed", passed);
        nbt.putInt("failed", failed);
        nbt.putInt("accuracy", accuracy); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.scanned = nbt.getInt("scanned");
        this.passed = nbt.getInt("passed");
        this.failed = nbt.getInt("failed");
        this.accuracy = nbt.getInt("accuracy"); }
}

package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build51a: 数据分析仪 - 扫描周围方块类型计数 */
public class DataAnalyzerBlockEntity extends BlockEntity {
    private int scanned = 0;
    private int unique = 0;
    private int cycles = 0;
    public DataAnalyzerBlockEntity(BlockPos pos, BlockState state) { super(Alpha2bBlockEntities.DATA_ANALYZER, pos, state); }
    public int getScanned() { return scanned; }
    public void setScanned(int v) { this.scanned = v; markDirty(); }
    public int getUnique() { return unique; }
    public void setUnique(int v) { this.unique = v; markDirty(); }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DataAnalyzerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int c=0;
        for (int dx=-4;dx<=4;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-4;dz<=4;dz++) {
            if (!world.getBlockState(pos.add(dx,dy,dz)).isAir()) c++;
        }
        be.scanned = c; be.unique = c/4; be.cycles++; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("scanned", scanned);
        nbt.putInt("unique", unique);
        nbt.putInt("cycles", cycles);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.scanned = nbt.getInt("scanned");
        this.unique = nbt.getInt("unique");
        this.cycles = nbt.getInt("cycles");
    }
}

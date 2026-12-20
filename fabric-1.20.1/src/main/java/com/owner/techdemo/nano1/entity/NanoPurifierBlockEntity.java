package com.owner.techdemo.nano1.entity;

import com.owner.techdemo.nano1.Nano1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Alpha 1: 纳米净化器 - 提纯物质，纯度/处理量 */
public class NanoPurifierBlockEntity extends BlockEntity {
    private int purity = 100;
    private int processed = 0;
    private int cycles = 0;
    private boolean clean = true;
    public NanoPurifierBlockEntity(BlockPos pos, BlockState state) { super(Nano1BlockEntities.NANO_PURIFIER, pos, state); }
    public int getPurity() { return purity; }
    public void setPurity(int v) { this.purity = v; markDirty(); }
    public int getProcessed() { return processed; }
    public void setProcessed(int v) { this.processed = v; markDirty(); }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public boolean getClean() { return clean; }
    public boolean isClean() { return clean; }
    public void setClean(boolean v) { this.clean = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NanoPurifierBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.processed += 16; be.cycles++; be.purity = Math.min(100, be.purity + 1);
        be.clean = be.purity >= 95; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("purity", purity);
        nbt.putInt("processed", processed);
        nbt.putInt("cycles", cycles);
        nbt.putBoolean("clean", clean); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.purity = nbt.getInt("purity");
        this.processed = nbt.getInt("processed");
        this.cycles = nbt.getInt("cycles");
        this.clean = nbt.getBoolean("clean"); }
}

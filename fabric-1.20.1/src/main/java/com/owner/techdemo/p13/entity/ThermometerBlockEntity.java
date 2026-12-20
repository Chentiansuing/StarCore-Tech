package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 温度计 - 根据周边热源方块数量估算环境温度 */
public class ThermometerBlockEntity extends BlockEntity {
    private int temperature = 20;
    private int maxTemp = 20;
    private int reads = 0;
    public ThermometerBlockEntity(BlockPos pos, BlockState state) { super(P13BlockEntities.THERMOMETER, pos, state); }
    public int getTemperature() { return temperature; }
    public void setTemperature(int v) { this.temperature = v; markDirty(); }
    public int getMaxTemp() { return maxTemp; }
    public void setMaxTemp(int v) { this.maxTemp = v; markDirty(); }
    public int getReads() { return reads; }
    public void setReads(int v) { this.reads = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, ThermometerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int heat=0;
        for (int dx=-2;dx<=2;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-2;dz<=2;dz++) {
            BlockState st = world.getBlockState(pos.add(dx,dy,dz));
            if (st.isOf(net.minecraft.block.Blocks.LAVA) || st.isOf(net.minecraft.block.Blocks.FIRE)) heat+=3;
            if (st.getLuminance() > 10) heat+=1;
        }
        be.setTemperature(20+heat); be.setMaxTemp(Math.max(be.getMaxTemp(),20+heat));
        be.setReads(be.getReads()+1); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("temperature", temperature);
        nbt.putInt("maxTemp", maxTemp);
        nbt.putInt("reads", reads); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.temperature = nbt.getInt("temperature");
        this.maxTemp = nbt.getInt("maxTemp");
        this.reads = nbt.getInt("reads"); }
}

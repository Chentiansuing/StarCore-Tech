package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Demo 1: 智能工厂核心 - 统管整条产线的中枢，统计在线设备与总产能 */
public class DemoFactoryCoreBlockEntity extends BlockEntity {
    private int output = 0;
    private int efficiency = 100;
    private boolean online = true;
    private int cycles = 0;
    public DemoFactoryCoreBlockEntity(BlockPos pos, BlockState state) { super(Demo1BlockEntities.DEMO_FACTORY_CORE, pos, state); }
    public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public int getEfficiency() { return efficiency; }
    public void setEfficiency(int v) { this.efficiency = v; markDirty(); }
    public boolean getOnline() { return online; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean v) { this.online = v; markDirty(); }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DemoFactoryCoreBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-6;dx<=6;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-6;dz<=6;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e != null && e.getClass().getName().contains("demo1")) n++;
        }
        be.cycles++; be.output = n * be.efficiency; be.online = n > 0; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("output", output);
        nbt.putInt("efficiency", efficiency);
        nbt.putBoolean("online", online);
        nbt.putInt("cycles", cycles); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.output = nbt.getInt("output");
        this.efficiency = nbt.getInt("efficiency");
        this.online = nbt.getBoolean("online");
        this.cycles = nbt.getInt("cycles"); }
}

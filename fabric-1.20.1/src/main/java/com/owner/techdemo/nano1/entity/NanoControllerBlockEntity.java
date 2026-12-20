package com.owner.techdemo.nano1.entity;

import com.owner.techdemo.nano1.Nano1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Alpha 1: 纳米主机 - 统管纳米设备网络，统计节点与总产能 */
public class NanoControllerBlockEntity extends BlockEntity {
    private int nodes = 0;
    private int output = 0;
    private int cycles = 0;
    private boolean optimal = true;
    public NanoControllerBlockEntity(BlockPos pos, BlockState state) { super(Nano1BlockEntities.NANO_CONTROLLER, pos, state); }
    public int getNodes() { return nodes; }
    public void setNodes(int v) { this.nodes = v; markDirty(); }
    public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public boolean getOptimal() { return optimal; }
    public boolean isOptimal() { return optimal; }
    public void setOptimal(boolean v) { this.optimal = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NanoControllerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-6;dx<=6;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-6;dz<=6;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e != null && e.getClass().getName().contains("nano1")) n++;
        }
        be.nodes = n; be.output = n * 500; be.cycles++; be.optimal = n > 3; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("nodes", nodes);
        nbt.putInt("output", output);
        nbt.putInt("cycles", cycles);
        nbt.putBoolean("optimal", optimal); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.nodes = nbt.getInt("nodes");
        this.output = nbt.getInt("output");
        this.cycles = nbt.getInt("cycles");
        this.optimal = nbt.getBoolean("optimal"); }
}

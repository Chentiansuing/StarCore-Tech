package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Demo 1: 中央控制系统 - 汇总全厂状态与效率 */
public class DemoCentralSystemBlockEntity extends BlockEntity {
    private int throughput = 0;
    private int uptime = 0;
    private int nodes = 0;
    private boolean optimal = true;
    public DemoCentralSystemBlockEntity(BlockPos pos, BlockState state) { super(Demo1BlockEntities.DEMO_CENTRAL_SYSTEM, pos, state); }
    public int getThroughput() { return throughput; }
    public void setThroughput(int v) { this.throughput = v; markDirty(); }
    public int getUptime() { return uptime; }
    public void setUptime(int v) { this.uptime = v; markDirty(); }
    public int getNodes() { return nodes; }
    public void setNodes(int v) { this.nodes = v; markDirty(); }
    public boolean getOptimal() { return optimal; }
    public boolean isOptimal() { return optimal; }
    public void setOptimal(boolean v) { this.optimal = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DemoCentralSystemBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-8;dx<=8;dx+=2) for (int dy=-2;dy<=2;dy++) for (int dz=-8;dz<=8;dz+=2) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e != null && e.getClass().getName().contains("demo1")) n++;
        }
        be.nodes = n; be.throughput = n * 100; be.uptime++; be.optimal = n > 3; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("throughput", throughput);
        nbt.putInt("uptime", uptime);
        nbt.putInt("nodes", nodes);
        nbt.putBoolean("optimal", optimal); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.throughput = nbt.getInt("throughput");
        this.uptime = nbt.getInt("uptime");
        this.nodes = nbt.getInt("nodes");
        this.optimal = nbt.getBoolean("optimal"); }
}

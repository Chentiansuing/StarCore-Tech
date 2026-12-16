package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build473b: 物流枢纽 - 统计连接的分拣/合流设备与吞吐 */
public class LogisticsHubBlockEntity extends BlockEntity {
    private int links = 0;
    private int throughput = 0;
    private boolean online = false;
    public LogisticsHubBlockEntity(BlockPos pos, BlockState state) { super(Alpha1hBlockEntities.LOGISTICS_HUB, pos, state); }
    public int getLinks() { return links; }
    public void setLinks(int v) { this.links = v; markDirty(); }
    public int getThroughput() { return throughput; }
    public void setThroughput(int v) { this.throughput = v; markDirty(); }
    public boolean getOnline() { return online; }
    public boolean isOnline() { return online; }
    public static void tick(World world, BlockPos pos, BlockState state, LogisticsHubBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-8;dx<=8;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-8;dz<=8;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e != null && e.getClass().getName().contains("alpha1h")) n++;
        }
        be.links=n; be.online=n>0; be.throughput+=n; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("links", links);
        nbt.putInt("throughput", throughput);
        nbt.putBoolean("online", online);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.links = nbt.getInt("links");
        this.throughput = nbt.getInt("throughput");
        this.online = nbt.getBoolean("online");
    }
}

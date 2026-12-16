package com.owner.techdemo.alpha1g.entity;

import com.owner.techdemo.alpha1g.Alpha1gBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build379a: 频道路由器 - 分配网络频道，统计负载 */
public class NetChannelRouterBlockEntity extends BlockEntity {
    private int channel = 1;
    private int capacity = 8;
    private int load = 0;
    public NetChannelRouterBlockEntity(BlockPos pos, BlockState state) { super(Alpha1gBlockEntities.NET_CHANNEL_ROUTER, pos, state); }
    public int getChannel() { return channel; }
    public void setChannel(int v) { this.channel = v; markDirty(); }
    public int getCapacity() { return capacity; }
    public void setCapacity(int v) { this.capacity = v; markDirty(); }
    public int getLoad() { return load; }
    public void setLoad(int v) { this.load = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NetChannelRouterBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-4;dx<=4;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-4;dz<=4;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e != null && e.getClass().getName().contains("alpha1g")) n++;
        }
        be.load = Math.min(be.capacity, n); be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("channel", channel);
        nbt.putInt("capacity", capacity);
        nbt.putInt("load", load);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.channel = nbt.getInt("channel");
        this.capacity = nbt.getInt("capacity");
        this.load = nbt.getInt("load");
    }
}

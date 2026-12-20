package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build473b: 物流监视器 - 显示物流枢纽吞吐与在线状态 */
public class LogisticsMonitorBlockEntity extends BlockEntity {
    private int view = 0;
    private int refreshes = 0;
    private int total = 0;
    public LogisticsMonitorBlockEntity(BlockPos pos, BlockState state) { super(Alpha1hBlockEntities.LOGISTICS_MONITOR, pos, state); }
    public int getView() { return view; }
    public void setView(int v) { this.view = v; markDirty(); }
    public int getRefreshes() { return refreshes; }
    public void setRefreshes(int v) { this.refreshes = v; markDirty(); }
    public int getTotal() { return total; }
    public void setTotal(int v) { this.total = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, LogisticsMonitorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int t=0;
        for (int dx=-8;dx<=8;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-8;dz<=8;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof LogisticsHubBlockEntity h) t += h.getThroughput();
        }
        be.total=t; be.refreshes++; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("view", view);
        nbt.putInt("refreshes", refreshes);
        nbt.putInt("total", total);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.view = nbt.getInt("view");
        this.refreshes = nbt.getInt("refreshes");
        this.total = nbt.getInt("total");
    }
}

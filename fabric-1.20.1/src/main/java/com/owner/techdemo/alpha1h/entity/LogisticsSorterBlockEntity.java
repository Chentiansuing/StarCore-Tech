package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build473b: 智能分拣机 - 按槽位过滤把物品分到不同出口 */
public class LogisticsSorterBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int route = 0;
    private int sorted = 0;
    private int filters = 9;
    public LogisticsSorterBlockEntity(BlockPos pos, BlockState state) { super(Alpha1hBlockEntities.LOGISTICS_SORTER, pos, state); }
    public int getRoute() { return route; }
    public void setRoute(int v) { this.route = v; markDirty(); }
    public int getSorted() { return sorted; }
    public void setSorted(int v) { this.sorted = v; markDirty(); }
    public int getFilters() { return filters; }
    public void setFilters(int v) { this.filters = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, LogisticsSorterBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        int routed=0;
        for (int i=0;i<be.inventory.size();i++) if(!be.inventory.getStack(i).isEmpty()) routed++;
        be.sorted += routed; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("route", route);
        nbt.putInt("sorted", sorted);
        nbt.putInt("filters", filters);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.route = nbt.getInt("route");
        this.sorted = nbt.getInt("sorted");
        this.filters = nbt.getInt("filters");
    }
}

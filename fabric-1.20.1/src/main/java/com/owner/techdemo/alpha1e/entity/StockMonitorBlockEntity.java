package com.owner.techdemo.alpha1e.entity;

import com.owner.techdemo.alpha1e.Alpha1eBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** build203a: 库存监视器 - 按库存占比输出 0-15 红石（Create 阈值开关思路） */
public class StockMonitorBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int capacity = 576;
    private int ratio = 0;
    public StockMonitorBlockEntity(BlockPos pos, BlockState state) { super(Alpha1eBlockEntities.STOCK_MONITOR, pos, state); }
    public int getCapacity() { return capacity; }
    public int getRatio() { return ratio; }
    public int getCount() { int c=0; for (int i=0;i<inventory.size();i++){ItemStack s=inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount();} return c; }
    public static void tick(World world, BlockPos pos, BlockState state, StockMonitorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        int c = 0;
        for (int i = 0; i < be.inventory.size(); i++) { ItemStack s = be.inventory.getStack(i); if (!s.isEmpty()) c += s.getCount(); }
        be.ratio = (int) Math.min(15L, (long) c * 15 / Math.max(1, be.capacity));
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("capacity", capacity);
        nbt.putInt("ratio", ratio);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.capacity = nbt.getInt("capacity");
        this.ratio = nbt.getInt("ratio");
    }
}

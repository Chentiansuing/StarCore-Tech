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

/** build203a: 物品计数器 - 统计漏斗/管道送入的物品总件数 */
public class ItemCounterBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int total = 0;
    private int recent = 0;
    private int limit = 1000;
    public ItemCounterBlockEntity(BlockPos pos, BlockState state) { super(Alpha1eBlockEntities.ITEM_COUNTER, pos, state); }
    public int getTotal() { return total; }
    public int getRecent() { return recent; }
    public int getLimit() { return limit; }
    public void setLimit(int v) { this.limit = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, ItemCounterBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        BlockEntity beAbove = world.getBlockEntity(pos.down());
        Inventory inv = beAbove instanceof Inventory ? (Inventory) beAbove : null;
        int c = 0;
        if (inv != null) for (int i = 0; i < inv.size(); i++) { ItemStack s = inv.getStack(i); if (!s.isEmpty()) c += s.getCount(); }
        if (c != be.recent) { be.total += Math.max(0, c - be.recent); be.recent = c; be.markDirty(); }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("total", total);
        nbt.putInt("recent", recent);
        nbt.putInt("limit", limit);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.total = nbt.getInt("total");
        this.recent = nbt.getInt("recent");
        this.limit = nbt.getInt("limit");
    }
}

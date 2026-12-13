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

/** build203a: 物品请求终端 - 库存低于阈值时累计请求次数并输出信号 */
public class ItemRequestTerminalBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int minStock = 8;
    private int requests = 0;
    private int signal = 0;
    public ItemRequestTerminalBlockEntity(BlockPos pos, BlockState state) { super(Alpha1eBlockEntities.ITEM_REQUEST_TERMINAL, pos, state); }
    public int getMinStock() { return minStock; }
    public void setMinStock(int v) { this.minStock = v; markDirty(); }
    public int getRequests() { return requests; }
    public int getSignal() { return signal; }
    public static void tick(World world, BlockPos pos, BlockState state, ItemRequestTerminalBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int c = 0;
        for (int i = 0; i < be.inventory.size(); i++) { ItemStack s = be.inventory.getStack(i); if (!s.isEmpty()) c += s.getCount(); }
        be.signal = c < be.minStock ? 15 : 0;
        if (be.signal > 0) be.requests++;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("minStock", minStock);
        nbt.putInt("requests", requests);
        nbt.putInt("signal", signal);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.minStock = nbt.getInt("minStock");
        this.requests = nbt.getInt("requests");
        this.signal = nbt.getInt("signal");
    }
}

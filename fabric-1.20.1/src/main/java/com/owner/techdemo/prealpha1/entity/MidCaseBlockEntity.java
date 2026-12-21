package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 build43a: 中级机箱 —— 真 27 槽 Inventory（可存取物品，NBT 持久化） */
public class MidCaseBlockEntity extends BlockEntity {
    private int slots = 27;
    private int stored = 0;
    private final SimpleInventory inventory = new SimpleInventory(27);

    public MidCaseBlockEntity(BlockPos pos, BlockState state) { super(PreAlpha1BlockEntities.MID_CASE, pos, state); }
    public int getSlots() { return slots; }
    public void setSlots(int v) { this.slots = v; markDirty(); }
    public int getStored() { return stored; }
    public void setStored(int v) { this.stored = v; markDirty(); }
    public SimpleInventory getInventory() { return inventory; }

    public static void tick(World world, BlockPos pos, BlockState state, MidCaseBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n = 0;
        for (int i = 0; i < be.inventory.size(); i++) {
            ItemStack s = be.inventory.getStack(i);
            if (!s.isEmpty()) n += s.getCount();
        }
        if (n != be.stored) { be.stored = n; be.markDirty(); }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("slots", slots); nbt.putInt("stored", stored);
        NbtCompound inv = new NbtCompound();
        DefaultedList<ItemStack> list = DefaultedList.ofSize(inventory.size(), ItemStack.EMPTY);
        for (int i = 0; i < list.size(); i++) list.set(i, inventory.getStack(i));
        Inventories.writeNbt(inv, list);
        nbt.put("inventory", inv);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        slots = nbt.getInt("slots"); stored = nbt.getInt("stored");
        NbtCompound inv = nbt.getCompound("inventory");
        DefaultedList<ItemStack> list = DefaultedList.ofSize(inventory.size(), ItemStack.EMPTY);
        Inventories.readNbt(inv, list);
        for (int i = 0; i < list.size(); i++) inventory.setStack(i, list.get(i));
    }
}

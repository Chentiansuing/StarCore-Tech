package com.owner.techdemo.computer.entity;

import com.owner.techdemo.computer.ComputerBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 build101b — 高级机箱：54 槽真库存（中级机箱 27 槽的升级版）+ 数字显示 */
public class AdvancedCaseBlockEntity extends BlockEntity {
    private int slots = 54;
    private int stored = 0;
    private int types = 0;
    private final SimpleInventory inventory = new SimpleInventory(54);

    public AdvancedCaseBlockEntity(BlockPos pos, BlockState state) { super(ComputerBlockEntities.ADVANCED_CASE, pos, state); }
    public int getSlots() { return slots; }
    public void setSlots(int v) { this.slots = v; markDirty(); }
    public int getStored() { return stored; }
    public void setStored(int v) { this.stored = v; markDirty(); }
    public int getTypes() { return types; }
    public void setTypes(int v) { this.types = v; markDirty(); }
    public SimpleInventory getInventory() { return inventory; }

    public static void tick(World world, BlockPos pos, BlockState state, AdvancedCaseBlockEntity be) {
        if (world.isClient || world.getTime() % 20 != 0) return;
        int total = 0, kinds = 0;
        for (int i = 0; i < be.inventory.size(); i++) {
            ItemStack s = be.inventory.getStack(i);
            if (!s.isEmpty()) { total += s.getCount(); kinds++; }
        }
        if (total != be.stored || kinds != be.types) { be.stored = total; be.types = kinds; be.markDirty(); }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("slots", slots); nbt.putInt("stored", stored); nbt.putInt("types", types);
        DefaultedList<ItemStack> list = DefaultedList.ofSize(inventory.size(), ItemStack.EMPTY);
        for (int i = 0; i < list.size(); i++) list.set(i, inventory.getStack(i));
        NbtCompound inv = new NbtCompound();
        Inventories.writeNbt(inv, list);
        nbt.put("inventory", inv);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        slots = nbt.getInt("slots"); stored = nbt.getInt("stored"); types = nbt.getInt("types");
        DefaultedList<ItemStack> list = DefaultedList.ofSize(inventory.size(), ItemStack.EMPTY);
        Inventories.readNbt(nbt.getCompound("inventory"), list);
        for (int i = 0; i < list.size(); i++) inventory.setStack(i, list.get(i));
    }
}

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

/** build203a: 物品阈值开关 - 数上方容器物品，达阈值输出红石 */
public class ItemThresholdSwitchBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int threshold = 32;
    private int count = 0;
    private int output = 0;
    public ItemThresholdSwitchBlockEntity(BlockPos pos, BlockState state) { super(Alpha1eBlockEntities.ITEM_THRESHOLD_SWITCH, pos, state); }
    public int getThreshold() { return threshold; }
    public void setThreshold(int v) { this.threshold = v; markDirty(); }
    public int getCount() { return count; }
    public int getOutput() { return output; }
    public static void tick(World world, BlockPos pos, BlockState state, ItemThresholdSwitchBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        BlockEntity beAbove = world.getBlockEntity(pos.up());
        Inventory inv = beAbove instanceof Inventory ? (Inventory) beAbove : null;
        int c = 0;
        if (inv != null) for (int i = 0; i < inv.size(); i++) { ItemStack s = inv.getStack(i); if (!s.isEmpty()) c += s.getCount(); }
        be.count = c;
        be.output = c >= be.threshold ? 15 : 0;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("threshold", threshold);
        nbt.putInt("count", count);
        nbt.putInt("output", output);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.threshold = nbt.getInt("threshold");
        this.count = nbt.getInt("count");
        this.output = nbt.getInt("output");
    }
}

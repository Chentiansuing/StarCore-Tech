package com.owner.techdemo.alpha1xb.entity;

import com.owner.techdemo.alpha1xb.Alpha1xbBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;

/** build110a: 铁箱子 - 54 格大容量存储 */
public class IronChestBlockEntity extends BlockEntity {
    public static final int SLOTS = 54;
    private final SimpleInventory inventory = new SimpleInventory(SLOTS);

    public IronChestBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1xbBlockEntities.IRON_CHEST, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public int usedSlots() {
        int n = 0;
        for (int i = 0; i < SLOTS; i++) if (!inventory.getStack(i).isEmpty()) n++;
        return n;
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.put("Inventory", inventory.toNbtList());
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
    }
}

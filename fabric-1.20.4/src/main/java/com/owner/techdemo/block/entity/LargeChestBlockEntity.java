package com.owner.techdemo.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;

/**
 * 大箱子方块实体 - 54 格容量（共享箱的 2 倍）。
 */
public class LargeChestBlockEntity extends BlockEntity {

    public static final int SLOT_COUNT = 54;
    private final SimpleInventory inventory = new SimpleInventory(SLOT_COUNT);

    public LargeChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LARGE_CHEST, pos, state);
    }

    public SimpleInventory getInventory() {
        return inventory;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            inventory.readNbtList(nbt.getList("Inventory", 10));
        }
    }
}

package com.owner.techdemo.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;

/**
 * 共享箱方块实体 - 27 格大容量存储。
 */
public class SharedChestBlockEntity extends BlockEntity {

    public static final int SLOT_COUNT = 27;
    private final SimpleInventory inventory = new SimpleInventory(SLOT_COUNT);

    public SharedChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SHARED_CHEST, pos, state);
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
            NbtList list = nbt.getList("Inventory", 10);
            inventory.readNbtList(list);
        }
    }
}

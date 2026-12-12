package com.owner.techdemo.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;

/**
 * 高级漏斗方块实体 - 9 格物品缓存。
 * 物品序列化复用 SimpleInventory 官方提供的 toNbtList / readNbtList。
 */
public class AdvancedHopperBlockEntity extends BlockEntity {

    public static final int SLOT_COUNT = 9;
    private final SimpleInventory inventory = new SimpleInventory(SLOT_COUNT);

    public AdvancedHopperBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ADVANCED_HOPPER, pos, state);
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
        if (nbt.contains("Inventory", 9)) {  // 9 = NBT list type
            NbtList list = nbt.getList("Inventory", 10);  // 10 = compound
            inventory.readNbtList(list);
        }
    }
}

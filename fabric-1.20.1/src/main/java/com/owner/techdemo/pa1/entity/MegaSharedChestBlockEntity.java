package com.owner.techdemo.pa1.entity;

import com.owner.techdemo.pa1.PA1BlockEntities;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

/** 超大型共享箱子 - 108 格（6×9），NBT 持久化 */
public class MegaSharedChestBlockEntity extends BlockEntity {
    public static final int SLOT_COUNT = 108;
    private final SimpleInventory inventory = new SimpleInventory(SLOT_COUNT);
    private String owner = "";

    public MegaSharedChestBlockEntity(BlockPos pos, BlockState state) {
        super(PA1BlockEntities.MEGA_CHEST, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; markDirty(); }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putString("Owner", owner);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.owner = nbt.getString("Owner");
    }
}

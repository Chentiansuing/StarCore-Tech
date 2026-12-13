package com.owner.techdemo.beta1.entity;

import com.owner.techdemo.beta1.Beta1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;

/** 量子存储 - 108 格超大容量 + 能量字段 */
public class QuantumStorageBlockEntity extends BlockEntity {
    public static final int SLOTS = 108;
    private final SimpleInventory inventory = new SimpleInventory(SLOTS);
    private int stored = 0;

    public QuantumStorageBlockEntity(BlockPos pos, BlockState state) {
        super(Beta1BlockEntities.QUANTUM_STORAGE, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public int getStored() {
        int n = 0;
        for (int i = 0; i < SLOTS; i++) if (!inventory.getStack(i).isEmpty()) n++;
        return n;
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.put("Inventory", inventory.toNbtList()); nbt.putInt("Stored", getStored());
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
    }
}

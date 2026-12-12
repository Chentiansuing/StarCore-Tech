package com.owner.techdemo.storage;

import net.minecraft.nbt.NbtCompound;

/**
 * 通用流体存储容器 - Demo 4 新增。
 * 用流体标识字符串 + 毫桶(mB)计量，支持插入、提取与 NBT 持久化。
 */
public class FluidStorage {

    public static final int BUCKET = 1000;

    private String fluidId = "minecraft:empty";
    private int amount;
    private final int capacity;

    public FluidStorage(int capacity) {
        this.capacity = capacity;
    }

    public String getFluidId() {
        return fluidId;
    }

    public int getAmount() {
        return amount;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isEmpty() {
        return amount <= 0;
    }

    /** 插入流体，返回实际插入量 */
    public int insert(String id, int millibuckets, boolean simulate) {
        if (millibuckets <= 0) return 0;
        if (!isEmpty() && !fluidId.equals(id)) return 0;
        int inserted = Math.min(millibuckets, capacity - amount);
        if (!simulate) {
            if (isEmpty()) fluidId = id;
            amount += inserted;
        }
        return inserted;
    }

    /** 提取流体，返回实际提取量 */
    public int extract(String id, int millibuckets, boolean simulate) {
        if (millibuckets <= 0 || isEmpty()) return 0;
        if (!id.equals(fluidId)) return 0;
        int extracted = Math.min(millibuckets, amount);
        if (!simulate) {
            amount -= extracted;
            if (amount == 0) fluidId = "minecraft:empty";
        }
        return extracted;
    }

    public void writeNbt(NbtCompound nbt) {
        nbt.putString("FluidId", fluidId);
        nbt.putInt("Amount", amount);
    }

    public void readNbt(NbtCompound nbt) {
        this.fluidId = nbt.getString("FluidId");
        this.amount = Math.max(0, Math.min(capacity, nbt.getInt("Amount")));
    }
}

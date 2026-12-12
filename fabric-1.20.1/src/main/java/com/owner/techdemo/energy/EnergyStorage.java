package com.owner.techdemo.energy;

import net.minecraft.nbt.NbtCompound;

/**
 * 通用能量容器 - Demo 2 核心系统。
 * 支持插入、提取与 NBT 持久化，为后续所有机器方块提供统一能量接口。
 */
public class EnergyStorage {

    private final int capacity;
    private final int maxTransfer;
    private int energy;

    public EnergyStorage(int capacity, int maxTransfer) {
        this(capacity, maxTransfer, 0);
    }

    public EnergyStorage(int capacity, int maxTransfer, int initialEnergy) {
        this.capacity = capacity;
        this.maxTransfer = maxTransfer;
        this.energy = clamp(initialEnergy);
    }

    public int getEnergy() {
        return energy;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getMaxTransfer() {
        return maxTransfer;
    }

    /** 插入能量，返回实际插入的量 */
    public int insert(int amount, boolean simulate) {
        if (amount <= 0 || maxTransfer <= 0) {
            return 0;
        }
        int inserted = Math.min(Math.min(amount, maxTransfer), capacity - energy);
        if (!simulate) {
            energy += inserted;
        }
        return inserted;
    }

    /** 提取能量，返回实际提取的量 */
    public int extract(int amount, boolean simulate) {
        if (amount <= 0 || maxTransfer <= 0) {
            return 0;
        }
        int extracted = Math.min(Math.min(amount, maxTransfer), energy);
        if (!simulate) {
            energy -= extracted;
        }
        return extracted;
    }

    public void setEnergy(int value) {
        this.energy = clamp(value);
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(capacity, value));
    }

    public void writeNbt(NbtCompound nbt) {
        nbt.putInt("Energy", energy);
    }

    public void readNbt(NbtCompound nbt) {
        this.energy = clamp(nbt.getInt("Energy"));
    }
}

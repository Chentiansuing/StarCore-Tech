package com.owner.techdemo.block.entity;

import com.owner.techdemo.energy.EnergyStorage;
import com.owner.techdemo.storage.StorageTier;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 能量电池方块实体 - 三级容量，可充放电、自发微量电能。
 * 容量 = 基础 100,000 × 等级倍率（1/4/16）。
 */
public class BatteryBlockEntity extends BlockEntity {

    private final StorageTier tier;
    private final EnergyStorage energy;

    public BatteryBlockEntity(BlockPos pos, BlockState state, StorageTier tier) {
        super(tier == StorageTier.BASIC ? ModBlockEntities.BATTERY_BASIC
                : tier == StorageTier.ADVANCED ? ModBlockEntities.BATTERY_ADVANCED
                : ModBlockEntities.BATTERY_ULTIMATE, pos, state);
        this.tier = tier;
        this.energy = new EnergyStorage(tier.scale(100_000), tier.scale(2_000));
    }

    public EnergyStorage getEnergyStorage() {
        return energy;
    }

    public StorageTier getTier() {
        return tier;
    }

    /** 每 20 tick 自发少量电能（基础 20/t × 倍率） */
    public static void tick(World world, BlockPos pos, BlockState state, BatteryBlockEntity be) {
        if (!world.isClient) {
            be.energy.insert(be.tier.scale(20), false);
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Tier", tier.ordinal());
        energy.writeNbt(nbt);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        energy.readNbt(nbt);
    }
}

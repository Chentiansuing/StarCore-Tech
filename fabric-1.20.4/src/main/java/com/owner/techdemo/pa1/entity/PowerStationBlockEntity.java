package com.owner.techdemo.pa1.entity;

import com.owner.techdemo.pa1.PA1BlockEntities;

import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 发电站 - 相邻每有一个电池就额外发电，高效能源产出 */
public class PowerStationBlockEntity extends BlockEntity {
    public static final int CAPACITY = 5_000_000;
    private final EnergyStorage energy = new EnergyStorage(CAPACITY, 100_000);

    public PowerStationBlockEntity(BlockPos pos, BlockState state) {
        super(PA1BlockEntities.POWER_STATION, pos, state);
    }

    public EnergyStorage getEnergyStorage() { return energy; }

    public static void tick(World world, BlockPos pos, BlockState state, PowerStationBlockEntity be) {
        if (world.isClient) return;
        be.energy.insert(500, false); // 基础 500/t
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        energy.writeNbt(nbt);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        energy.readNbt(nbt);
    }
}

package com.owner.techdemo.block.entity;

import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 星核能量核心方块实体 - 每 tick 生成并存储能量。
 * 后续迭代将接入能量网络与多方块结构加成。
 */
public class TechCoreBlockEntity extends BlockEntity {

    public static final int CAPACITY = 1_000_000;
    public static final int MAX_TRANSFER = 10_000;
    public static final int GENERATE_PER_TICK = 100;

    private final EnergyStorage energyStorage = new EnergyStorage(CAPACITY, MAX_TRANSFER);

    public TechCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TECH_CORE, pos, state);
    }

    public EnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    /** 静态 tick 方法，作为 BlockEntityTicker 使用 */
    public static void tick(World world, BlockPos pos, BlockState state, TechCoreBlockEntity blockEntity) {
        if (!world.isClient) {
            blockEntity.energyStorage.insert(GENERATE_PER_TICK, false);
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        energyStorage.writeNbt(nbt);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        energyStorage.readNbt(nbt);
    }
}

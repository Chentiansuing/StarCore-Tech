package com.owner.techdemo.block.entity;

import com.owner.techdemo.storage.FluidStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

/**
 * 流体储罐方块实体 - 8 桶容量，支持流体存储与 NBT 持久化。
 */
public class FluidTankBlockEntity extends BlockEntity {

    public static final int CAPACITY = FluidStorage.BUCKET * 8;
    private final FluidStorage fluid = new FluidStorage(CAPACITY);

    public FluidTankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_TANK, pos, state);
    }

    public FluidStorage getFluidStorage() {
        return fluid;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        fluid.writeNbt(nbt);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        fluid.readNbt(nbt);
    }
}

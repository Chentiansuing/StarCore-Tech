package com.owner.techdemo.block;

import com.owner.techdemo.block.entity.FluidTankBlockEntity;
import com.owner.techdemo.block.entity.ModBlockEntities;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * 流体储罐 - 8 桶容量（Demo 4）。
 */
public class FluidTankBlock extends MachineBlock<FluidTankBlockEntity> {

    public FluidTankBlock() {
        super(FabricBlockSettings.create().hardness(3.5F).resistance(7.0F).mapColor(MapColor.LIGHT_BLUE));
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new FluidTankBlockEntity(pos, state);
    }

    @Override
    protected BlockEntityType<FluidTankBlockEntity> getBlockEntityType() {
        return ModBlockEntities.FLUID_TANK;
    }

    @Override
    protected BlockEntityTicker<FluidTankBlockEntity> getServerTicker() {
        return null;
    }
}

package com.owner.techdemo.block;

import com.owner.techdemo.block.entity.AutoFurnaceBlockEntity;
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
 * 自动熔炉 - 用电能驱动烧炼（Demo 4）。
 */
public class AutoFurnaceBlock extends MachineBlock<AutoFurnaceBlockEntity> {

    public AutoFurnaceBlock() {
        super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).luminance(10).mapColor(MapColor.STONE_GRAY));
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new AutoFurnaceBlockEntity(pos, state);
    }

    @Override
    protected BlockEntityType<AutoFurnaceBlockEntity> getBlockEntityType() {
        return ModBlockEntities.AUTO_FURNACE;
    }

    @Override
    protected BlockEntityTicker<AutoFurnaceBlockEntity> getServerTicker() {
        return AutoFurnaceBlockEntity::tick;
    }
}

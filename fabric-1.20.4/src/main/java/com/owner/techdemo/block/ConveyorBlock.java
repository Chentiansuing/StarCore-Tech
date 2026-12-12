package com.owner.techdemo.block;

import com.owner.techdemo.block.entity.ModBlockEntities;
import com.owner.techdemo.block.entity.ConveyorBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * 传送带 - 带 BlockEntity 记录朝向与推进状态。
 */
public class ConveyorBlock extends Block implements BlockEntityProvider {

    public ConveyorBlock() {
        super(FabricBlockSettings.create().hardness(2.5F).resistance(5.0F).mapColor(MapColor.IRON_GRAY));
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new ConveyorBlockEntity(pos, state);
    }
}

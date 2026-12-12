package com.owner.techdemo.block;

import com.owner.techdemo.block.entity.ModBlockEntities;
import com.owner.techdemo.block.entity.TechCoreBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * 星核能量核心 - 科技主题方块，带方块实体（Demo 2）。
 */
public class TechCoreBlock extends Block implements BlockEntityProvider {

    public TechCoreBlock() {
        super(FabricBlockSettings.create()
                .hardness(3.0F)
                .resistance(6.0F)
                .luminance(12)
                .mapColor(MapColor.IRON_GRAY));
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new TechCoreBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient || type != ModBlockEntities.TECH_CORE) {
            return null;
        }
        return (world1, pos, state1, blockEntity) ->
                TechCoreBlockEntity.tick(world1, pos, state1, (TechCoreBlockEntity) blockEntity);
    }
}

package com.owner.techdemo.block;

import com.owner.techdemo.block.entity.LargeChestBlockEntity;
import com.owner.techdemo.block.entity.ModBlockEntities;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * 大箱子 - 54 格存储（Demo 4）。
 */
public class LargeChestBlock extends MachineBlock<LargeChestBlockEntity> {

    public LargeChestBlock() {
        super(FabricBlockSettings.create().hardness(3.0F).resistance(6.0F).mapColor(MapColor.BROWN));
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new LargeChestBlockEntity(pos, state);
    }

    @Override
    protected BlockEntityType<LargeChestBlockEntity> getBlockEntityType() {
        return ModBlockEntities.LARGE_CHEST;
    }

    @Override
    protected net.minecraft.block.entity.BlockEntityTicker<LargeChestBlockEntity> getServerTicker() {
        return null;
    }
}

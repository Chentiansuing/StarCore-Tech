package com.owner.techdemo.block;

import com.owner.techdemo.block.entity.SharedChestBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * 共享箱 - 27 格大容量存储箱。
 */
public class SharedChestBlock extends Block implements BlockEntityProvider {

    public SharedChestBlock() {
        super(FabricBlockSettings.create().hardness(3.0F).resistance(6.0F).mapColor(MapColor.BROWN));
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new SharedChestBlockEntity(pos, state);
    }
}

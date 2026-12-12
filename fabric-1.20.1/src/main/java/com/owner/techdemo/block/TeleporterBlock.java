package com.owner.techdemo.block;

import com.owner.techdemo.block.entity.TeleporterBlockEntity;
import com.owner.techdemo.block.entity.ModBlockEntities;
import com.owner.techdemo.logic.MachineLogic;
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
 * 传送器 - 存储目标坐标的传送锚点方块。
 */
public class TeleporterBlock extends Block implements BlockEntityProvider {

    public TeleporterBlock() {
        super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).luminance(8).mapColor(MapColor.CYAN));
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new TeleporterBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (!world.isClient && type == ModBlockEntities.TELEPORTER) {
            return (w, p, s, be) -> MachineLogic.teleporterTick(w, p, (TeleporterBlockEntity) be);
        }
        return null;
    }
}

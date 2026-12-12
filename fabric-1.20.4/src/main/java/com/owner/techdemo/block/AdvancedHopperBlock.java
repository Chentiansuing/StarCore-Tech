package com.owner.techdemo.block;

import com.owner.techdemo.block.entity.ModBlockEntities;
import com.owner.techdemo.block.entity.AdvancedHopperBlockEntity;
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
 * 高级漏斗 - 9 格缓存，可暂存比普通漏斗更多的物品。
 */
public class AdvancedHopperBlock extends Block implements BlockEntityProvider {

    public AdvancedHopperBlock() {
        super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.IRON_GRAY));
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new AdvancedHopperBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (!world.isClient && type == ModBlockEntities.ADVANCED_HOPPER) {
            return (w, p, s, be) -> MachineLogic.hopperTick(w, p, (AdvancedHopperBlockEntity) be);
        }
        return null;
    }
}

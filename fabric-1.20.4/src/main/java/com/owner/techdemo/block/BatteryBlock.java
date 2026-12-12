package com.owner.techdemo.block;

import com.owner.techdemo.block.entity.BatteryBlockEntity;
import com.owner.techdemo.block.entity.ModBlockEntities;
import com.owner.techdemo.storage.StorageTier;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * 能量电池方块 - 三级容量，带自发充电 ticker（Demo 4）。
 */
public class BatteryBlock extends MachineBlock<BatteryBlockEntity> {

    private final StorageTier tier;

    public BatteryBlock(StorageTier tier) {
        super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).luminance(6).mapColor(MapColor.CYAN));
        this.tier = tier;
    }

    public StorageTier getTier() {
        return tier;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new BatteryBlockEntity(pos, state, tier);
    }

    @Override
    protected BlockEntityType<BatteryBlockEntity> getBlockEntityType() {
        return switch (tier) {
            case BASIC -> ModBlockEntities.BATTERY_BASIC;
            case ADVANCED -> ModBlockEntities.BATTERY_ADVANCED;
            case ULTIMATE -> ModBlockEntities.BATTERY_ULTIMATE;
        };
    }

    @Override
    protected BlockEntityTicker<BatteryBlockEntity> getServerTicker() {
        return BatteryBlockEntity::tick;
    }
}

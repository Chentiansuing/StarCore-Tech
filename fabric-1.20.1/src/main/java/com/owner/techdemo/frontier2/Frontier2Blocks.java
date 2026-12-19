package com.owner.techdemo.frontier2;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.frontier2.entity.*;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * 1.2 Beta 1 build20a — 动态机械：传送带 / 能量管道 / 旋转轴 / 提取器。
 * 看得见的动态效果 + 机器间真实联动。
 */
public final class Frontier2Blocks {

    public static final Block CONVEYOR = new MachineBlock<ConveyorBlockEntity>(
            FabricBlockSettings.create().hardness(4F).luminance(4).mapColor(MapColor.IRON_GRAY)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ConveyorBlockEntity(p, s); }
        @Override protected BlockEntityType<ConveyorBlockEntity> getBlockEntityType() { return Frontier2BlockEntities.CONVEYOR; }
        @Nullable @Override protected BlockEntityTicker<ConveyorBlockEntity> getServerTicker() { return ConveyorBlockEntity::tick; }
    };

    public static final Block ENERGY_PIPE = new MachineBlock<EnergyPipeBlockEntity>(
            FabricBlockSettings.create().hardness(3F).luminance(7).mapColor(MapColor.LIGHT_BLUE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new EnergyPipeBlockEntity(p, s); }
        @Override protected BlockEntityType<EnergyPipeBlockEntity> getBlockEntityType() { return Frontier2BlockEntities.ENERGY_PIPE; }
        @Nullable @Override protected BlockEntityTicker<EnergyPipeBlockEntity> getServerTicker() { return EnergyPipeBlockEntity::tick; }
    };

    public static final Block SHAFT = new MachineBlock<RotaryShaftBlockEntity>(
            FabricBlockSettings.create().hardness(5F).luminance(2).mapColor(MapColor.GOLD)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RotaryShaftBlockEntity(p, s); }
        @Override protected BlockEntityType<RotaryShaftBlockEntity> getBlockEntityType() { return Frontier2BlockEntities.SHAFT; }
        @Nullable @Override protected BlockEntityTicker<RotaryShaftBlockEntity> getServerTicker() { return RotaryShaftBlockEntity::tick; }
    };

    public static final Block EXTRACTOR = new MachineBlock<ExtractorBlockEntity>(
            FabricBlockSettings.create().hardness(5F).luminance(6).mapColor(MapColor.ORANGE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ExtractorBlockEntity(p, s); }
        @Override protected BlockEntityType<ExtractorBlockEntity> getBlockEntityType() { return Frontier2BlockEntities.EXTRACTOR; }
        @Nullable @Override protected BlockEntityTicker<ExtractorBlockEntity> getServerTicker() { return ExtractorBlockEntity::tick; }
    };

    public static void register() {
        reg("frontier_conveyor", CONVEYOR);
        reg("frontier_energy_pipe", ENERGY_PIPE);
        reg("frontier_rotary_shaft", SHAFT);
        reg("frontier_extractor", EXTRACTOR);
    }

    private static void reg(String id, net.minecraft.block.Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id),
                new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private Frontier2Blocks() {}
}

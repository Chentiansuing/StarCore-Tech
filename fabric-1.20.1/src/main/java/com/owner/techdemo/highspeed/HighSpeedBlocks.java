package com.owner.techdemo.highspeed;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.highspeed.entity.*;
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
 * 1.2 Beta 1 build109a — 高速马达与传动系统。
 * 三级高速马达 + 涡轮马达（红石驱动，转速远超普通），飞轮/齿轮箱/离合器/调速器等传动部件。
 * 通过 IRotarySource 接入 20a 传动轴链。
 */
public final class HighSpeedBlocks {

    public static final Block MOTOR_T1 = new MachineBlock<HighSpeedMotorTier1BlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(9).mapColor(MapColor.RED)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new HighSpeedMotorTier1BlockEntity(p, s); }
        @Override protected BlockEntityType<HighSpeedMotorTier1BlockEntity> getBlockEntityType() { return HighSpeedBlockEntities.MOTOR_T1; }
        @Nullable @Override protected BlockEntityTicker<HighSpeedMotorTier1BlockEntity> getServerTicker() { return HighSpeedMotorTier1BlockEntity::tick; }
    };

    public static final Block MOTOR_T2 = new MachineBlock<HighSpeedMotorTier2BlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(10).mapColor(MapColor.ORANGE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new HighSpeedMotorTier2BlockEntity(p, s); }
        @Override protected BlockEntityType<HighSpeedMotorTier2BlockEntity> getBlockEntityType() { return HighSpeedBlockEntities.MOTOR_T2; }
        @Nullable @Override protected BlockEntityTicker<HighSpeedMotorTier2BlockEntity> getServerTicker() { return HighSpeedMotorTier2BlockEntity::tick; }
    };

    public static final Block MOTOR_T3 = new MachineBlock<HighSpeedMotorTier3BlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(12).mapColor(MapColor.GOLD)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new HighSpeedMotorTier3BlockEntity(p, s); }
        @Override protected BlockEntityType<HighSpeedMotorTier3BlockEntity> getBlockEntityType() { return HighSpeedBlockEntities.MOTOR_T3; }
        @Nullable @Override protected BlockEntityTicker<HighSpeedMotorTier3BlockEntity> getServerTicker() { return HighSpeedMotorTier3BlockEntity::tick; }
    };

    public static final Block TURBO = new MachineBlock<TurboMotorBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(14).mapColor(MapColor.LIGHT_BLUE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new TurboMotorBlockEntity(p, s); }
        @Override protected BlockEntityType<TurboMotorBlockEntity> getBlockEntityType() { return HighSpeedBlockEntities.TURBO; }
        @Nullable @Override protected BlockEntityTicker<TurboMotorBlockEntity> getServerTicker() { return TurboMotorBlockEntity::tick; }
    };

    public static final Block FLYWHEEL = new MachineBlock<FlywheelBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(2).mapColor(MapColor.IRON_GRAY)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new FlywheelBlockEntity(p, s); }
        @Override protected BlockEntityType<FlywheelBlockEntity> getBlockEntityType() { return HighSpeedBlockEntities.FLYWHEEL; }
        @Nullable @Override protected BlockEntityTicker<FlywheelBlockEntity> getServerTicker() { return FlywheelBlockEntity::tick; }
    };

    public static final Block GEARBOX = new MachineBlock<GearboxBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(3).mapColor(MapColor.STONE_GRAY)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GearboxBlockEntity(p, s); }
        @Override protected BlockEntityType<GearboxBlockEntity> getBlockEntityType() { return HighSpeedBlockEntities.GEARBOX; }
        @Nullable @Override protected BlockEntityTicker<GearboxBlockEntity> getServerTicker() { return GearboxBlockEntity::tick; }
    };

    public static final Block CLUTCH = new MachineBlock<ClutchBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(4).mapColor(MapColor.BLUE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ClutchBlockEntity(p, s); }
        @Override protected BlockEntityType<ClutchBlockEntity> getBlockEntityType() { return HighSpeedBlockEntities.CLUTCH; }
        @Nullable @Override protected BlockEntityTicker<ClutchBlockEntity> getServerTicker() { return ClutchBlockEntity::tick; }
    };

    public static final Block GOVERNOR = new MachineBlock<GovernorBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(4).mapColor(MapColor.GREEN)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GovernorBlockEntity(p, s); }
        @Override protected BlockEntityType<GovernorBlockEntity> getBlockEntityType() { return HighSpeedBlockEntities.GOVERNOR; }
        @Nullable @Override protected BlockEntityTicker<GovernorBlockEntity> getServerTicker() { return GovernorBlockEntity::tick; }
    };

    public static final Block COUPLING = new MachineBlock<CouplingBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(2).mapColor(MapColor.IRON_GRAY)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new CouplingBlockEntity(p, s); }
        @Override protected BlockEntityType<CouplingBlockEntity> getBlockEntityType() { return HighSpeedBlockEntities.COUPLING; }
        @Nullable @Override protected BlockEntityTicker<CouplingBlockEntity> getServerTicker() { return CouplingBlockEntity::tick; }
    };

    public static final Block TACHOMETER = new MachineBlock<TachometerBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(7).mapColor(MapColor.CYAN)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new TachometerBlockEntity(p, s); }
        @Override protected BlockEntityType<TachometerBlockEntity> getBlockEntityType() { return HighSpeedBlockEntities.TACHOMETER; }
        @Nullable @Override protected BlockEntityTicker<TachometerBlockEntity> getServerTicker() { return TachometerBlockEntity::tick; }
    };

    public static final Block BEARING = new MachineBlock<PrecisionBearingBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(2).mapColor(MapColor.IRON_GRAY)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PrecisionBearingBlockEntity(p, s); }
        @Override protected BlockEntityType<PrecisionBearingBlockEntity> getBlockEntityType() { return HighSpeedBlockEntities.BEARING; }
        @Nullable @Override protected BlockEntityTicker<PrecisionBearingBlockEntity> getServerTicker() { return PrecisionBearingBlockEntity::tick; }
    };

    public static final Block ROTOR = new MachineBlock<HighSpeedRotorBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(5).mapColor(MapColor.LIGHT_BLUE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new HighSpeedRotorBlockEntity(p, s); }
        @Override protected BlockEntityType<HighSpeedRotorBlockEntity> getBlockEntityType() { return HighSpeedBlockEntities.ROTOR; }
        @Nullable @Override protected BlockEntityTicker<HighSpeedRotorBlockEntity> getServerTicker() { return HighSpeedRotorBlockEntity::tick; }
    };

    public static void register() {
        reg("spd_motor_tier1", MOTOR_T1);
        reg("spd_motor_tier2", MOTOR_T2);
        reg("spd_motor_tier3", MOTOR_T3);
        reg("spd_motor_turbo", TURBO);
        reg("spd_flywheel", FLYWHEEL);
        reg("spd_gearbox", GEARBOX);
        reg("spd_clutch", CLUTCH);
        reg("spd_governor", GOVERNOR);
        reg("spd_coupling", COUPLING);
        reg("spd_tachometer", TACHOMETER);
        reg("spd_bearing", BEARING);
        reg("spd_rotor", ROTOR);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id),
                new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private HighSpeedBlocks() {}
}

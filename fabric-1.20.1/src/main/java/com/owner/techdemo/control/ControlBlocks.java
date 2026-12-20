package com.owner.techdemo.control;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.control.entity.*;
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
 * 1.2 Beta 1.1 build30a — 中央监控台 + 传感器网络。
 * 把能量网/蒸汽网/传动链/冶炼厂/采矿机汇总成一个可查看的管理系统。
 */
public final class ControlBlocks {

    public static final Block CONSOLE = new MachineBlock<MasterConsoleBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(12).mapColor(MapColor.CYAN)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new MasterConsoleBlockEntity(p, s); }
        @Override protected BlockEntityType<MasterConsoleBlockEntity> getBlockEntityType() { return ControlBlockEntities.CONSOLE; }
        @Nullable @Override protected BlockEntityTicker<MasterConsoleBlockEntity> getServerTicker() { return MasterConsoleBlockEntity::tick; }
    };

    public static final Block SENSOR = new MachineBlock<SensorNodeBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(7).mapColor(MapColor.LIGHT_BLUE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SensorNodeBlockEntity(p, s); }
        @Override protected BlockEntityType<SensorNodeBlockEntity> getBlockEntityType() { return ControlBlockEntities.SENSOR; }
        @Nullable @Override protected BlockEntityTicker<SensorNodeBlockEntity> getServerTicker() { return SensorNodeBlockEntity::tick; }
    };

    public static final Block DISPLAY = new MachineBlock<StatusDisplayBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(9).mapColor(MapColor.BLUE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new StatusDisplayBlockEntity(p, s); }
        @Override protected BlockEntityType<StatusDisplayBlockEntity> getBlockEntityType() { return ControlBlockEntities.DISPLAY; }
        @Nullable @Override protected BlockEntityTicker<StatusDisplayBlockEntity> getServerTicker() { return StatusDisplayBlockEntity::tick; }
    };

    public static final Block ALARM = new MachineBlock<AlarmBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(10).mapColor(MapColor.RED)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AlarmBlockEntity(p, s); }
        @Override protected BlockEntityType<AlarmBlockEntity> getBlockEntityType() { return ControlBlockEntities.ALARM; }
        @Nullable @Override protected BlockEntityTicker<AlarmBlockEntity> getServerTicker() { return AlarmBlockEntity::tick; }
    };

    public static final Block POWER_METER = new MachineBlock<PowerMeterBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(6).mapColor(MapColor.GREEN)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PowerMeterBlockEntity(p, s); }
        @Override protected BlockEntityType<PowerMeterBlockEntity> getBlockEntityType() { return ControlBlockEntities.POWER_METER; }
        @Nullable @Override protected BlockEntityTicker<PowerMeterBlockEntity> getServerTicker() { return PowerMeterBlockEntity::tick; }
    };

    public static final Block STEAM_GAUGE = new MachineBlock<SteamGaugeBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(6).mapColor(MapColor.LIGHT_BLUE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SteamGaugeBlockEntity(p, s); }
        @Override protected BlockEntityType<SteamGaugeBlockEntity> getBlockEntityType() { return ControlBlockEntities.STEAM_GAUGE; }
        @Nullable @Override protected BlockEntityTicker<SteamGaugeBlockEntity> getServerTicker() { return SteamGaugeBlockEntity::tick; }
    };

    public static final Block RPM_METER = new MachineBlock<RpmMeterBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(6).mapColor(MapColor.GOLD)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RpmMeterBlockEntity(p, s); }
        @Override protected BlockEntityType<RpmMeterBlockEntity> getBlockEntityType() { return ControlBlockEntities.RPM_METER; }
        @Nullable @Override protected BlockEntityTicker<RpmMeterBlockEntity> getServerTicker() { return RpmMeterBlockEntity::tick; }
    };

    public static final Block BRIDGE = new MachineBlock<RedstoneBridgeBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(4).mapColor(MapColor.STONE_GRAY)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RedstoneBridgeBlockEntity(p, s); }
        @Override protected BlockEntityType<RedstoneBridgeBlockEntity> getBlockEntityType() { return ControlBlockEntities.BRIDGE; }
        @Nullable @Override protected BlockEntityTicker<RedstoneBridgeBlockEntity> getServerTicker() { return RedstoneBridgeBlockEntity::tick; }
    };

    public static final Block HUB = new MachineBlock<NetworkHubBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(10).mapColor(MapColor.PURPLE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NetworkHubBlockEntity(p, s); }
        @Override protected BlockEntityType<NetworkHubBlockEntity> getBlockEntityType() { return ControlBlockEntities.HUB; }
        @Nullable @Override protected BlockEntityTicker<NetworkHubBlockEntity> getServerTicker() { return NetworkHubBlockEntity::tick; }
    };

    public static final Block LOGGER = new MachineBlock<DataLoggerBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(5).mapColor(MapColor.IRON_GRAY)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DataLoggerBlockEntity(p, s); }
        @Override protected BlockEntityType<DataLoggerBlockEntity> getBlockEntityType() { return ControlBlockEntities.LOGGER; }
        @Nullable @Override protected BlockEntityTicker<DataLoggerBlockEntity> getServerTicker() { return DataLoggerBlockEntity::tick; }
    };

    public static void register() {
        reg("ctl_master_console", CONSOLE);
        reg("ctl_sensor_node", SENSOR);
        reg("ctl_status_display", DISPLAY);
        reg("ctl_alarm", ALARM);
        reg("ctl_power_meter", POWER_METER);
        reg("ctl_steam_gauge", STEAM_GAUGE);
        reg("ctl_rpm_meter", RPM_METER);
        reg("ctl_redstone_bridge", BRIDGE);
        reg("ctl_network_hub", HUB);
        reg("ctl_data_logger", LOGGER);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id),
                new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private ControlBlocks() {}
}

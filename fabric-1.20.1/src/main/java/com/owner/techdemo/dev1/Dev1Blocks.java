package com.owner.techdemo.dev1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.dev1.entity.*;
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

/** Dev 1.0 build221a — Developer Workbench: motors, large gears, tools. Pure tech. */
public final class Dev1Blocks {
    public static final Block DEV_MOTOR_TIER1 = new DevMotorTier1Block();
    public static final Block DEV_MOTOR_TIER2 = new DevMotorTier2Block();
    public static final Block DEV_MOTOR_TIER3 = new DevMotorTier3Block();
    public static final Block DEV_LARGE_GEAR = new DevLargeGearBlock();
    public static final Block DEV_GEAR_SHAFT = new DevGearShaftBlock();
    public static final Block DEV_GEAR_HOUSING = new DevGearHousingBlock();
    public static final Block DEV_DEBUG_TERMINAL = new DevDebugTerminalBlock();
    public static final Block DEV_ENERGY_PROBE = new DevEnergyProbeBlock();
    public static final Block DEV_MONITOR = new DevMonitorBlock();
    public static final Block DEV_CONTROLLER = new DevControllerBlock();
    public static final Block DEV_JUNCTION = simple(7.0F, MapColor.ORANGE);
    public static final Block DEV_SPEED_SENSOR = simple(6.0F, MapColor.LIME);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }
    public static void register() {
        reg("dev_motor_tier1", DEV_MOTOR_TIER1);
        reg("dev_motor_tier2", DEV_MOTOR_TIER2);
        reg("dev_motor_tier3", DEV_MOTOR_TIER3);
        reg("dev_large_gear", DEV_LARGE_GEAR);
        reg("dev_gear_shaft", DEV_GEAR_SHAFT);
        reg("dev_gear_housing", DEV_GEAR_HOUSING);
        reg("dev_debug_terminal", DEV_DEBUG_TERMINAL);
        reg("dev_energy_probe", DEV_ENERGY_PROBE);
        reg("dev_monitor", DEV_MONITOR);
        reg("dev_controller", DEV_CONTROLLER);
        reg("dev_junction", DEV_JUNCTION);
        reg("dev_speed_sensor", DEV_SPEED_SENSOR);
    }
    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    public static final class DevMotorTier1Block extends MachineBlock<DevMotorTier1BlockEntity> {
        public DevMotorTier1Block() { super(FabricBlockSettings.create().hardness(8.0F).luminance(9).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DevMotorTier1BlockEntity(p,s); }
        @Override protected BlockEntityType<DevMotorTier1BlockEntity> getBlockEntityType() { return Dev1BlockEntities.DEV_MOTOR_TIER1; }
        @Nullable @Override protected BlockEntityTicker<DevMotorTier1BlockEntity> getServerTicker() { return DevMotorTier1BlockEntity::tick; }
    }

    public static final class DevMotorTier2Block extends MachineBlock<DevMotorTier2BlockEntity> {
        public DevMotorTier2Block() { super(FabricBlockSettings.create().hardness(9.0F).luminance(11).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DevMotorTier2BlockEntity(p,s); }
        @Override protected BlockEntityType<DevMotorTier2BlockEntity> getBlockEntityType() { return Dev1BlockEntities.DEV_MOTOR_TIER2; }
        @Nullable @Override protected BlockEntityTicker<DevMotorTier2BlockEntity> getServerTicker() { return DevMotorTier2BlockEntity::tick; }
    }

    public static final class DevMotorTier3Block extends MachineBlock<DevMotorTier3BlockEntity> {
        public DevMotorTier3Block() { super(FabricBlockSettings.create().hardness(10.0F).luminance(13).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DevMotorTier3BlockEntity(p,s); }
        @Override protected BlockEntityType<DevMotorTier3BlockEntity> getBlockEntityType() { return Dev1BlockEntities.DEV_MOTOR_TIER3; }
        @Nullable @Override protected BlockEntityTicker<DevMotorTier3BlockEntity> getServerTicker() { return DevMotorTier3BlockEntity::tick; }
    }

    public static final class DevLargeGearBlock extends MachineBlock<DevLargeGearBlockEntity> {
        public DevLargeGearBlock() { super(FabricBlockSettings.create().hardness(10.0F).luminance(8).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DevLargeGearBlockEntity(p,s); }
        @Override protected BlockEntityType<DevLargeGearBlockEntity> getBlockEntityType() { return Dev1BlockEntities.DEV_LARGE_GEAR; }
        @Nullable @Override protected BlockEntityTicker<DevLargeGearBlockEntity> getServerTicker() { return DevLargeGearBlockEntity::tick; }
    }

    public static final class DevGearShaftBlock extends MachineBlock<DevGearShaftBlockEntity> {
        public DevGearShaftBlock() { super(FabricBlockSettings.create().hardness(7.0F).luminance(6).mapColor(MapColor.STONE_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DevGearShaftBlockEntity(p,s); }
        @Override protected BlockEntityType<DevGearShaftBlockEntity> getBlockEntityType() { return Dev1BlockEntities.DEV_GEAR_SHAFT; }
        @Nullable @Override protected BlockEntityTicker<DevGearShaftBlockEntity> getServerTicker() { return DevGearShaftBlockEntity::tick; }
    }

    public static final class DevGearHousingBlock extends MachineBlock<DevGearHousingBlockEntity> {
        public DevGearHousingBlock() { super(FabricBlockSettings.create().hardness(11.0F).luminance(5).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DevGearHousingBlockEntity(p,s); }
        @Override protected BlockEntityType<DevGearHousingBlockEntity> getBlockEntityType() { return Dev1BlockEntities.DEV_GEAR_HOUSING; }
        @Nullable @Override protected BlockEntityTicker<DevGearHousingBlockEntity> getServerTicker() { return DevGearHousingBlockEntity::tick; }
    }

    public static final class DevDebugTerminalBlock extends MachineBlock<DevDebugTerminalBlockEntity> {
        public DevDebugTerminalBlock() { super(FabricBlockSettings.create().hardness(6.0F).luminance(12).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DevDebugTerminalBlockEntity(p,s); }
        @Override protected BlockEntityType<DevDebugTerminalBlockEntity> getBlockEntityType() { return Dev1BlockEntities.DEV_DEBUG_TERMINAL; }
        @Nullable @Override protected BlockEntityTicker<DevDebugTerminalBlockEntity> getServerTicker() { return DevDebugTerminalBlockEntity::tick; }
    }

    public static final class DevEnergyProbeBlock extends MachineBlock<DevEnergyProbeBlockEntity> {
        public DevEnergyProbeBlock() { super(FabricBlockSettings.create().hardness(6.0F).luminance(10).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DevEnergyProbeBlockEntity(p,s); }
        @Override protected BlockEntityType<DevEnergyProbeBlockEntity> getBlockEntityType() { return Dev1BlockEntities.DEV_ENERGY_PROBE; }
        @Nullable @Override protected BlockEntityTicker<DevEnergyProbeBlockEntity> getServerTicker() { return DevEnergyProbeBlockEntity::tick; }
    }

    public static final class DevMonitorBlock extends MachineBlock<DevMonitorBlockEntity> {
        public DevMonitorBlock() { super(FabricBlockSettings.create().hardness(5.0F).luminance(14).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DevMonitorBlockEntity(p,s); }
        @Override protected BlockEntityType<DevMonitorBlockEntity> getBlockEntityType() { return Dev1BlockEntities.DEV_MONITOR; }
        @Nullable @Override protected BlockEntityTicker<DevMonitorBlockEntity> getServerTicker() { return DevMonitorBlockEntity::tick; }
    }

    public static final class DevControllerBlock extends MachineBlock<DevControllerBlockEntity> {
        public DevControllerBlock() { super(FabricBlockSettings.create().hardness(9.0F).luminance(11).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DevControllerBlockEntity(p,s); }
        @Override protected BlockEntityType<DevControllerBlockEntity> getBlockEntityType() { return Dev1BlockEntities.DEV_CONTROLLER; }
        @Nullable @Override protected BlockEntityTicker<DevControllerBlockEntity> getServerTicker() { return DevControllerBlockEntity::tick; }
    }
    private Dev1Blocks() {}
}

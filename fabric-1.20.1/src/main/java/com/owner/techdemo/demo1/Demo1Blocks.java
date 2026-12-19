package com.owner.techdemo.demo1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.demo1.entity.*;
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

/** 1.2 Demo 1 — Smart Manufacturing 4.0. 10 machines + 5 parts. Pure tech. */
public final class Demo1Blocks {
    public static final Block DEMO_FACTORY_CORE = new DemoFactoryCoreBlock();
    public static final Block DEMO_ASSEMBLY_MACHINE = new DemoAssemblyMachineBlock();
    public static final Block DEMO_QUALITY_SCANNER = new DemoQualityScannerBlock();
    public static final Block DEMO_LASER_CUTTER = new DemoLaserCutterBlock();
    public static final Block DEMO_CNC_MACHINE = new DemoCncMachineBlock();
    public static final Block DEMO_CONVEYOR_HUB = new DemoConveyorHubBlock();
    public static final Block DEMO_ROBOT_ARM = new DemoRobotArmBlock();
    public static final Block DEMO_AGV_DISPATCHER = new DemoAgvDispatcherBlock();
    public static final Block DEMO_PREDICTIVE_MAINT = new DemoPredictiveMaintBlock();
    public static final Block DEMO_CENTRAL_SYSTEM = new DemoCentralSystemBlock();
    public static final Block DEMO_SENSOR_NODE = simple(6.0F, MapColor.CYAN);
    public static final Block DEMO_SERVO = simple(7.0F, MapColor.ORANGE);
    public static final Block DEMO_PRECISION_BEARING = simple(8.0F, MapColor.IRON_GRAY);
    public static final Block DEMO_CONTROL_PANEL = simple(6.0F, MapColor.BLUE);
    public static final Block DEMO_POWER_CONVERTER = simple(9.0F, MapColor.GOLD);

    private static Block simple(float h, MapColor c) { return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c)); }
    public static void register() {
        reg("demo_factory_core", DEMO_FACTORY_CORE);
        reg("demo_assembly_machine", DEMO_ASSEMBLY_MACHINE);
        reg("demo_quality_scanner", DEMO_QUALITY_SCANNER);
        reg("demo_laser_cutter", DEMO_LASER_CUTTER);
        reg("demo_cnc_machine", DEMO_CNC_MACHINE);
        reg("demo_conveyor_hub", DEMO_CONVEYOR_HUB);
        reg("demo_robot_arm", DEMO_ROBOT_ARM);
        reg("demo_agv_dispatcher", DEMO_AGV_DISPATCHER);
        reg("demo_predictive_maintenance", DEMO_PREDICTIVE_MAINT);
        reg("demo_central_system", DEMO_CENTRAL_SYSTEM);
        reg("demo_sensor_node", DEMO_SENSOR_NODE);
        reg("demo_servo", DEMO_SERVO);
        reg("demo_precision_bearing", DEMO_PRECISION_BEARING);
        reg("demo_control_panel", DEMO_CONTROL_PANEL);
        reg("demo_power_converter", DEMO_POWER_CONVERTER);
    }
    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    public static final class DemoFactoryCoreBlock extends MachineBlock<DemoFactoryCoreBlockEntity> {
        public DemoFactoryCoreBlock() { super(FabricBlockSettings.create().hardness(12.0F).luminance(15).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DemoFactoryCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<DemoFactoryCoreBlockEntity> getBlockEntityType() { return Demo1BlockEntities.DEMO_FACTORY_CORE; }
        @Nullable @Override protected BlockEntityTicker<DemoFactoryCoreBlockEntity> getServerTicker() { return DemoFactoryCoreBlockEntity::tick; }
    }

    public static final class DemoAssemblyMachineBlock extends MachineBlock<DemoAssemblyMachineBlockEntity> {
        public DemoAssemblyMachineBlock() { super(FabricBlockSettings.create().hardness(10.0F).luminance(11).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DemoAssemblyMachineBlockEntity(p,s); }
        @Override protected BlockEntityType<DemoAssemblyMachineBlockEntity> getBlockEntityType() { return Demo1BlockEntities.DEMO_ASSEMBLY_MACHINE; }
        @Nullable @Override protected BlockEntityTicker<DemoAssemblyMachineBlockEntity> getServerTicker() { return DemoAssemblyMachineBlockEntity::tick; }
    }

    public static final class DemoQualityScannerBlock extends MachineBlock<DemoQualityScannerBlockEntity> {
        public DemoQualityScannerBlock() { super(FabricBlockSettings.create().hardness(8.0F).luminance(12).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DemoQualityScannerBlockEntity(p,s); }
        @Override protected BlockEntityType<DemoQualityScannerBlockEntity> getBlockEntityType() { return Demo1BlockEntities.DEMO_QUALITY_SCANNER; }
        @Nullable @Override protected BlockEntityTicker<DemoQualityScannerBlockEntity> getServerTicker() { return DemoQualityScannerBlockEntity::tick; }
    }

    public static final class DemoLaserCutterBlock extends MachineBlock<DemoLaserCutterBlockEntity> {
        public DemoLaserCutterBlock() { super(FabricBlockSettings.create().hardness(9.0F).luminance(14).mapColor(MapColor.RED)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DemoLaserCutterBlockEntity(p,s); }
        @Override protected BlockEntityType<DemoLaserCutterBlockEntity> getBlockEntityType() { return Demo1BlockEntities.DEMO_LASER_CUTTER; }
        @Nullable @Override protected BlockEntityTicker<DemoLaserCutterBlockEntity> getServerTicker() { return DemoLaserCutterBlockEntity::tick; }
    }

    public static final class DemoCncMachineBlock extends MachineBlock<DemoCncMachineBlockEntity> {
        public DemoCncMachineBlock() { super(FabricBlockSettings.create().hardness(11.0F).luminance(10).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DemoCncMachineBlockEntity(p,s); }
        @Override protected BlockEntityType<DemoCncMachineBlockEntity> getBlockEntityType() { return Demo1BlockEntities.DEMO_CNC_MACHINE; }
        @Nullable @Override protected BlockEntityTicker<DemoCncMachineBlockEntity> getServerTicker() { return DemoCncMachineBlockEntity::tick; }
    }

    public static final class DemoConveyorHubBlock extends MachineBlock<DemoConveyorHubBlockEntity> {
        public DemoConveyorHubBlock() { super(FabricBlockSettings.create().hardness(8.0F).luminance(8).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DemoConveyorHubBlockEntity(p,s); }
        @Override protected BlockEntityType<DemoConveyorHubBlockEntity> getBlockEntityType() { return Demo1BlockEntities.DEMO_CONVEYOR_HUB; }
        @Nullable @Override protected BlockEntityTicker<DemoConveyorHubBlockEntity> getServerTicker() { return DemoConveyorHubBlockEntity::tick; }
    }

    public static final class DemoRobotArmBlock extends MachineBlock<DemoRobotArmBlockEntity> {
        public DemoRobotArmBlock() { super(FabricBlockSettings.create().hardness(7.0F).luminance(9).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DemoRobotArmBlockEntity(p,s); }
        @Override protected BlockEntityType<DemoRobotArmBlockEntity> getBlockEntityType() { return Demo1BlockEntities.DEMO_ROBOT_ARM; }
        @Nullable @Override protected BlockEntityTicker<DemoRobotArmBlockEntity> getServerTicker() { return DemoRobotArmBlockEntity::tick; }
    }

    public static final class DemoAgvDispatcherBlock extends MachineBlock<DemoAgvDispatcherBlockEntity> {
        public DemoAgvDispatcherBlock() { super(FabricBlockSettings.create().hardness(9.0F).luminance(11).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DemoAgvDispatcherBlockEntity(p,s); }
        @Override protected BlockEntityType<DemoAgvDispatcherBlockEntity> getBlockEntityType() { return Demo1BlockEntities.DEMO_AGV_DISPATCHER; }
        @Nullable @Override protected BlockEntityTicker<DemoAgvDispatcherBlockEntity> getServerTicker() { return DemoAgvDispatcherBlockEntity::tick; }
    }

    public static final class DemoPredictiveMaintBlock extends MachineBlock<DemoPredictiveMaintBlockEntity> {
        public DemoPredictiveMaintBlock() { super(FabricBlockSettings.create().hardness(10.0F).luminance(10).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DemoPredictiveMaintBlockEntity(p,s); }
        @Override protected BlockEntityType<DemoPredictiveMaintBlockEntity> getBlockEntityType() { return Demo1BlockEntities.DEMO_PREDICTIVE_MAINT; }
        @Nullable @Override protected BlockEntityTicker<DemoPredictiveMaintBlockEntity> getServerTicker() { return DemoPredictiveMaintBlockEntity::tick; }
    }

    public static final class DemoCentralSystemBlock extends MachineBlock<DemoCentralSystemBlockEntity> {
        public DemoCentralSystemBlock() { super(FabricBlockSettings.create().hardness(14.0F).luminance(15).mapColor(MapColor.MAGENTA)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DemoCentralSystemBlockEntity(p,s); }
        @Override protected BlockEntityType<DemoCentralSystemBlockEntity> getBlockEntityType() { return Demo1BlockEntities.DEMO_CENTRAL_SYSTEM; }
        @Nullable @Override protected BlockEntityTicker<DemoCentralSystemBlockEntity> getServerTicker() { return DemoCentralSystemBlockEntity::tick; }
    }
    private Demo1Blocks() {}
}

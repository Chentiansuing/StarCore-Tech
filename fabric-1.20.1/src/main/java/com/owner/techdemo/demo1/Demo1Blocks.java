/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings
 *  net.minecraft.item.BlockItem
 *  net.minecraft.item.Item.Settings
 *  net.minecraft.block.Block
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.registry.Registry
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.entity.BlockEntityType
 *  net.minecraft.block.BlockState
 *  net.minecraft.util.Identifier
 *  net.minecraft.block.MapColor
 *  net.minecraft.block.AbstractBlock.Settings
 *  net.minecraft.block.entity.BlockEntityTicker
 *  net.minecraft.registry.Registries
 *  org.jetbrains.annotations.Nullable
 */
package com.owner.techdemo.demo1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.demo1.Demo1BlockEntities;
import com.owner.techdemo.demo1.entity.DemoAgvDispatcherBlockEntity;
import com.owner.techdemo.demo1.entity.DemoAssemblyMachineBlockEntity;
import com.owner.techdemo.demo1.entity.DemoCentralSystemBlockEntity;
import com.owner.techdemo.demo1.entity.DemoCncMachineBlockEntity;
import com.owner.techdemo.demo1.entity.DemoConveyorHubBlockEntity;
import com.owner.techdemo.demo1.entity.DemoFactoryCoreBlockEntity;
import com.owner.techdemo.demo1.entity.DemoLaserCutterBlockEntity;
import com.owner.techdemo.demo1.entity.DemoPredictiveMaintBlockEntity;
import com.owner.techdemo.demo1.entity.DemoQualityScannerBlockEntity;
import com.owner.techdemo.demo1.entity.DemoRobotArmBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;
import net.minecraft.block.MapColor;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import org.jetbrains.annotations.Nullable;

public final class Demo1Blocks {
    public static final net.minecraft.block.Block DEMO_FACTORY_CORE = new DemoFactoryCoreBlock();
    public static final net.minecraft.block.Block DEMO_ASSEMBLY_MACHINE = new DemoAssemblyMachineBlock();
    public static final net.minecraft.block.Block DEMO_QUALITY_SCANNER = new DemoQualityScannerBlock();
    public static final net.minecraft.block.Block DEMO_LASER_CUTTER = new DemoLaserCutterBlock();
    public static final net.minecraft.block.Block DEMO_CNC_MACHINE = new DemoCncMachineBlock();
    public static final net.minecraft.block.Block DEMO_CONVEYOR_HUB = new DemoConveyorHubBlock();
    public static final net.minecraft.block.Block DEMO_ROBOT_ARM = new DemoRobotArmBlock();
    public static final net.minecraft.block.Block DEMO_AGV_DISPATCHER = new DemoAgvDispatcherBlock();
    public static final net.minecraft.block.Block DEMO_PREDICTIVE_MAINT = new DemoPredictiveMaintBlock();
    public static final net.minecraft.block.Block DEMO_CENTRAL_SYSTEM = new DemoCentralSystemBlock();
    public static final net.minecraft.block.Block DEMO_SENSOR_NODE = Demo1Blocks.simple(6.0f, net.minecraft.block.MapColor.CYAN);
    public static final net.minecraft.block.Block DEMO_SERVO = Demo1Blocks.simple(7.0f, net.minecraft.block.MapColor.ORANGE);
    public static final net.minecraft.block.Block DEMO_PRECISION_BEARING = Demo1Blocks.simple(8.0f, net.minecraft.block.MapColor.IRON_GRAY);
    public static final net.minecraft.block.Block DEMO_CONTROL_PANEL = Demo1Blocks.simple(6.0f, net.minecraft.block.MapColor.BLUE);
    public static final net.minecraft.block.Block DEMO_POWER_CONVERTER = Demo1Blocks.simple(9.0f, net.minecraft.block.MapColor.GOLD);

    private static net.minecraft.block.Block simple(float h, net.minecraft.block.MapColor c) {
        return new net.minecraft.block.Block((net.minecraft.block.AbstractBlock.Settings)FabricBlockSettings.create().hardness(h).resistance(h * 2.0f).mapColor(c));
    }

    public static void register() {
        Demo1Blocks.reg("demo_factory_core", DEMO_FACTORY_CORE);
        Demo1Blocks.reg("demo_assembly_machine", DEMO_ASSEMBLY_MACHINE);
        Demo1Blocks.reg("demo_quality_scanner", DEMO_QUALITY_SCANNER);
        Demo1Blocks.reg("demo_laser_cutter", DEMO_LASER_CUTTER);
        Demo1Blocks.reg("demo_cnc_machine", DEMO_CNC_MACHINE);
        Demo1Blocks.reg("demo_conveyor_hub", DEMO_CONVEYOR_HUB);
        Demo1Blocks.reg("demo_robot_arm", DEMO_ROBOT_ARM);
        Demo1Blocks.reg("demo_agv_dispatcher", DEMO_AGV_DISPATCHER);
        Demo1Blocks.reg("demo_predictive_maintenance", DEMO_PREDICTIVE_MAINT);
        Demo1Blocks.reg("demo_central_system", DEMO_CENTRAL_SYSTEM);
        Demo1Blocks.reg("demo_sensor_node", DEMO_SENSOR_NODE);
        Demo1Blocks.reg("demo_servo", DEMO_SERVO);
        Demo1Blocks.reg("demo_precision_bearing", DEMO_PRECISION_BEARING);
        Demo1Blocks.reg("demo_control_panel", DEMO_CONTROL_PANEL);
        Demo1Blocks.reg("demo_power_converter", DEMO_POWER_CONVERTER);
    }

    private static void reg(String id, net.minecraft.block.Block block) {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)block);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private Demo1Blocks() {
    }

    public static final class DemoFactoryCoreBlock
    extends MachineBlock<DemoFactoryCoreBlockEntity> {
        public DemoFactoryCoreBlock() {
            super(FabricBlockSettings.create().hardness(12.0f).luminance(15).mapColor(net.minecraft.block.MapColor.CYAN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DemoFactoryCoreBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DemoFactoryCoreBlockEntity> getBlockEntityType() {
            return Demo1BlockEntities.DEMO_FACTORY_CORE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DemoFactoryCoreBlockEntity> getServerTicker() {
            return DemoFactoryCoreBlockEntity::tick;
        }
    }

    public static final class DemoAssemblyMachineBlock
    extends MachineBlock<DemoAssemblyMachineBlockEntity> {
        public DemoAssemblyMachineBlock() {
            super(FabricBlockSettings.create().hardness(10.0f).luminance(11).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DemoAssemblyMachineBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DemoAssemblyMachineBlockEntity> getBlockEntityType() {
            return Demo1BlockEntities.DEMO_ASSEMBLY_MACHINE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DemoAssemblyMachineBlockEntity> getServerTicker() {
            return DemoAssemblyMachineBlockEntity::tick;
        }
    }

    public static final class DemoQualityScannerBlock
    extends MachineBlock<DemoQualityScannerBlockEntity> {
        public DemoQualityScannerBlock() {
            super(FabricBlockSettings.create().hardness(8.0f).luminance(12).mapColor(net.minecraft.block.MapColor.GREEN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DemoQualityScannerBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DemoQualityScannerBlockEntity> getBlockEntityType() {
            return Demo1BlockEntities.DEMO_QUALITY_SCANNER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DemoQualityScannerBlockEntity> getServerTicker() {
            return DemoQualityScannerBlockEntity::tick;
        }
    }

    public static final class DemoLaserCutterBlock
    extends MachineBlock<DemoLaserCutterBlockEntity> {
        public DemoLaserCutterBlock() {
            super(FabricBlockSettings.create().hardness(9.0f).luminance(14).mapColor(net.minecraft.block.MapColor.RED));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DemoLaserCutterBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DemoLaserCutterBlockEntity> getBlockEntityType() {
            return Demo1BlockEntities.DEMO_LASER_CUTTER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DemoLaserCutterBlockEntity> getServerTicker() {
            return DemoLaserCutterBlockEntity::tick;
        }
    }

    public static final class DemoCncMachineBlock
    extends MachineBlock<DemoCncMachineBlockEntity> {
        public DemoCncMachineBlock() {
            super(FabricBlockSettings.create().hardness(11.0f).luminance(10).mapColor(net.minecraft.block.MapColor.GOLD));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DemoCncMachineBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DemoCncMachineBlockEntity> getBlockEntityType() {
            return Demo1BlockEntities.DEMO_CNC_MACHINE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DemoCncMachineBlockEntity> getServerTicker() {
            return DemoCncMachineBlockEntity::tick;
        }
    }

    public static final class DemoConveyorHubBlock
    extends MachineBlock<DemoConveyorHubBlockEntity> {
        public DemoConveyorHubBlock() {
            super(FabricBlockSettings.create().hardness(8.0f).luminance(8).mapColor(net.minecraft.block.MapColor.GRAY));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DemoConveyorHubBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DemoConveyorHubBlockEntity> getBlockEntityType() {
            return Demo1BlockEntities.DEMO_CONVEYOR_HUB;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DemoConveyorHubBlockEntity> getServerTicker() {
            return DemoConveyorHubBlockEntity::tick;
        }
    }

    public static final class DemoRobotArmBlock
    extends MachineBlock<DemoRobotArmBlockEntity> {
        public DemoRobotArmBlock() {
            super(FabricBlockSettings.create().hardness(7.0f).luminance(9).mapColor(net.minecraft.block.MapColor.ORANGE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DemoRobotArmBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DemoRobotArmBlockEntity> getBlockEntityType() {
            return Demo1BlockEntities.DEMO_ROBOT_ARM;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DemoRobotArmBlockEntity> getServerTicker() {
            return DemoRobotArmBlockEntity::tick;
        }
    }

    public static final class DemoAgvDispatcherBlock
    extends MachineBlock<DemoAgvDispatcherBlockEntity> {
        public DemoAgvDispatcherBlock() {
            super(FabricBlockSettings.create().hardness(9.0f).luminance(11).mapColor(net.minecraft.block.MapColor.PURPLE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DemoAgvDispatcherBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DemoAgvDispatcherBlockEntity> getBlockEntityType() {
            return Demo1BlockEntities.DEMO_AGV_DISPATCHER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DemoAgvDispatcherBlockEntity> getServerTicker() {
            return DemoAgvDispatcherBlockEntity::tick;
        }
    }

    public static final class DemoPredictiveMaintBlock
    extends MachineBlock<DemoPredictiveMaintBlockEntity> {
        public DemoPredictiveMaintBlock() {
            super(FabricBlockSettings.create().hardness(10.0f).luminance(10).mapColor(net.minecraft.block.MapColor.LIME));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DemoPredictiveMaintBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DemoPredictiveMaintBlockEntity> getBlockEntityType() {
            return Demo1BlockEntities.DEMO_PREDICTIVE_MAINT;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DemoPredictiveMaintBlockEntity> getServerTicker() {
            return DemoPredictiveMaintBlockEntity::tick;
        }
    }

    public static final class DemoCentralSystemBlock
    extends MachineBlock<DemoCentralSystemBlockEntity> {
        public DemoCentralSystemBlock() {
            super(FabricBlockSettings.create().hardness(14.0f).luminance(15).mapColor(net.minecraft.block.MapColor.MAGENTA));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DemoCentralSystemBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DemoCentralSystemBlockEntity> getBlockEntityType() {
            return Demo1BlockEntities.DEMO_CENTRAL_SYSTEM;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DemoCentralSystemBlockEntity> getServerTicker() {
            return DemoCentralSystemBlockEntity::tick;
        }
    }
}


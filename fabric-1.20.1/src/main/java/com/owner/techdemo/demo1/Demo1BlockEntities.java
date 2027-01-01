/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.registry.Registry
 *  net.minecraft.block.entity.BlockEntityType
 *  net.minecraft.block.entity.BlockEntityType.Builder
 *  net.minecraft.util.Identifier
 *  net.minecraft.registry.Registries
 */
package com.owner.techdemo.demo1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.demo1.Demo1Blocks;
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
import net.minecraft.block.Block;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public final class Demo1BlockEntities {
    public static final net.minecraft.block.entity.BlockEntityType<DemoFactoryCoreBlockEntity> DEMO_FACTORY_CORE = net.minecraft.block.entity.BlockEntityType.Builder.create(DemoFactoryCoreBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Demo1Blocks.DEMO_FACTORY_CORE}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DemoAssemblyMachineBlockEntity> DEMO_ASSEMBLY_MACHINE = net.minecraft.block.entity.BlockEntityType.Builder.create(DemoAssemblyMachineBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Demo1Blocks.DEMO_ASSEMBLY_MACHINE}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DemoQualityScannerBlockEntity> DEMO_QUALITY_SCANNER = net.minecraft.block.entity.BlockEntityType.Builder.create(DemoQualityScannerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Demo1Blocks.DEMO_QUALITY_SCANNER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DemoLaserCutterBlockEntity> DEMO_LASER_CUTTER = net.minecraft.block.entity.BlockEntityType.Builder.create(DemoLaserCutterBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Demo1Blocks.DEMO_LASER_CUTTER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DemoCncMachineBlockEntity> DEMO_CNC_MACHINE = net.minecraft.block.entity.BlockEntityType.Builder.create(DemoCncMachineBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Demo1Blocks.DEMO_CNC_MACHINE}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DemoConveyorHubBlockEntity> DEMO_CONVEYOR_HUB = net.minecraft.block.entity.BlockEntityType.Builder.create(DemoConveyorHubBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Demo1Blocks.DEMO_CONVEYOR_HUB}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DemoRobotArmBlockEntity> DEMO_ROBOT_ARM = net.minecraft.block.entity.BlockEntityType.Builder.create(DemoRobotArmBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Demo1Blocks.DEMO_ROBOT_ARM}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DemoAgvDispatcherBlockEntity> DEMO_AGV_DISPATCHER = net.minecraft.block.entity.BlockEntityType.Builder.create(DemoAgvDispatcherBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Demo1Blocks.DEMO_AGV_DISPATCHER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DemoPredictiveMaintBlockEntity> DEMO_PREDICTIVE_MAINT = net.minecraft.block.entity.BlockEntityType.Builder.create(DemoPredictiveMaintBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Demo1Blocks.DEMO_PREDICTIVE_MAINT}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DemoCentralSystemBlockEntity> DEMO_CENTRAL_SYSTEM = net.minecraft.block.entity.BlockEntityType.Builder.create(DemoCentralSystemBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Demo1Blocks.DEMO_CENTRAL_SYSTEM}).build(null);

    public static void register() {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("demo_factory_core"), DEMO_FACTORY_CORE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("demo_assembly_machine"), DEMO_ASSEMBLY_MACHINE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("demo_quality_scanner"), DEMO_QUALITY_SCANNER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("demo_laser_cutter"), DEMO_LASER_CUTTER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("demo_cnc_machine"), DEMO_CNC_MACHINE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("demo_conveyor_hub"), DEMO_CONVEYOR_HUB);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("demo_robot_arm"), DEMO_ROBOT_ARM);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("demo_agv_dispatcher"), DEMO_AGV_DISPATCHER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("demo_predictive_maintenance"), DEMO_PREDICTIVE_MAINT);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("demo_central_system"), DEMO_CENTRAL_SYSTEM);
    }

    private Demo1BlockEntities() {
    }
}


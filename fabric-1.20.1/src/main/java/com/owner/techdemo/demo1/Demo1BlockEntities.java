package com.owner.techdemo.demo1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.demo1.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.2 Demo 1 — block entity registration */
public final class Demo1BlockEntities {
    public static final BlockEntityType<DemoFactoryCoreBlockEntity> DEMO_FACTORY_CORE =
        BlockEntityType.Builder.create(DemoFactoryCoreBlockEntity::new, Demo1Blocks.DEMO_FACTORY_CORE).build(null);
    public static final BlockEntityType<DemoAssemblyMachineBlockEntity> DEMO_ASSEMBLY_MACHINE =
        BlockEntityType.Builder.create(DemoAssemblyMachineBlockEntity::new, Demo1Blocks.DEMO_ASSEMBLY_MACHINE).build(null);
    public static final BlockEntityType<DemoQualityScannerBlockEntity> DEMO_QUALITY_SCANNER =
        BlockEntityType.Builder.create(DemoQualityScannerBlockEntity::new, Demo1Blocks.DEMO_QUALITY_SCANNER).build(null);
    public static final BlockEntityType<DemoLaserCutterBlockEntity> DEMO_LASER_CUTTER =
        BlockEntityType.Builder.create(DemoLaserCutterBlockEntity::new, Demo1Blocks.DEMO_LASER_CUTTER).build(null);
    public static final BlockEntityType<DemoCncMachineBlockEntity> DEMO_CNC_MACHINE =
        BlockEntityType.Builder.create(DemoCncMachineBlockEntity::new, Demo1Blocks.DEMO_CNC_MACHINE).build(null);
    public static final BlockEntityType<DemoConveyorHubBlockEntity> DEMO_CONVEYOR_HUB =
        BlockEntityType.Builder.create(DemoConveyorHubBlockEntity::new, Demo1Blocks.DEMO_CONVEYOR_HUB).build(null);
    public static final BlockEntityType<DemoRobotArmBlockEntity> DEMO_ROBOT_ARM =
        BlockEntityType.Builder.create(DemoRobotArmBlockEntity::new, Demo1Blocks.DEMO_ROBOT_ARM).build(null);
    public static final BlockEntityType<DemoAgvDispatcherBlockEntity> DEMO_AGV_DISPATCHER =
        BlockEntityType.Builder.create(DemoAgvDispatcherBlockEntity::new, Demo1Blocks.DEMO_AGV_DISPATCHER).build(null);
    public static final BlockEntityType<DemoPredictiveMaintBlockEntity> DEMO_PREDICTIVE_MAINT =
        BlockEntityType.Builder.create(DemoPredictiveMaintBlockEntity::new, Demo1Blocks.DEMO_PREDICTIVE_MAINT).build(null);
    public static final BlockEntityType<DemoCentralSystemBlockEntity> DEMO_CENTRAL_SYSTEM =
        BlockEntityType.Builder.create(DemoCentralSystemBlockEntity::new, Demo1Blocks.DEMO_CENTRAL_SYSTEM).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("demo_factory_core"), DEMO_FACTORY_CORE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("demo_assembly_machine"), DEMO_ASSEMBLY_MACHINE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("demo_quality_scanner"), DEMO_QUALITY_SCANNER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("demo_laser_cutter"), DEMO_LASER_CUTTER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("demo_cnc_machine"), DEMO_CNC_MACHINE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("demo_conveyor_hub"), DEMO_CONVEYOR_HUB);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("demo_robot_arm"), DEMO_ROBOT_ARM);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("demo_agv_dispatcher"), DEMO_AGV_DISPATCHER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("demo_predictive_maintenance"), DEMO_PREDICTIVE_MAINT);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("demo_central_system"), DEMO_CENTRAL_SYSTEM);
    }
    private Demo1BlockEntities() {}
}

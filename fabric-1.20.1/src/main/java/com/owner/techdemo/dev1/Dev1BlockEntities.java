package com.owner.techdemo.dev1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.dev1.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Dev 1.0 build221a — block entity registration */
public final class Dev1BlockEntities {
    public static final BlockEntityType<DevMotorTier1BlockEntity> DEV_MOTOR_TIER1 =
        BlockEntityType.Builder.create(DevMotorTier1BlockEntity::new, Dev1Blocks.DEV_MOTOR_TIER1).build(null);
    public static final BlockEntityType<DevMotorTier2BlockEntity> DEV_MOTOR_TIER2 =
        BlockEntityType.Builder.create(DevMotorTier2BlockEntity::new, Dev1Blocks.DEV_MOTOR_TIER2).build(null);
    public static final BlockEntityType<DevMotorTier3BlockEntity> DEV_MOTOR_TIER3 =
        BlockEntityType.Builder.create(DevMotorTier3BlockEntity::new, Dev1Blocks.DEV_MOTOR_TIER3).build(null);
    public static final BlockEntityType<DevLargeGearBlockEntity> DEV_LARGE_GEAR =
        BlockEntityType.Builder.create(DevLargeGearBlockEntity::new, Dev1Blocks.DEV_LARGE_GEAR).build(null);
    public static final BlockEntityType<DevGearShaftBlockEntity> DEV_GEAR_SHAFT =
        BlockEntityType.Builder.create(DevGearShaftBlockEntity::new, Dev1Blocks.DEV_GEAR_SHAFT).build(null);
    public static final BlockEntityType<DevGearHousingBlockEntity> DEV_GEAR_HOUSING =
        BlockEntityType.Builder.create(DevGearHousingBlockEntity::new, Dev1Blocks.DEV_GEAR_HOUSING).build(null);
    public static final BlockEntityType<DevDebugTerminalBlockEntity> DEV_DEBUG_TERMINAL =
        BlockEntityType.Builder.create(DevDebugTerminalBlockEntity::new, Dev1Blocks.DEV_DEBUG_TERMINAL).build(null);
    public static final BlockEntityType<DevEnergyProbeBlockEntity> DEV_ENERGY_PROBE =
        BlockEntityType.Builder.create(DevEnergyProbeBlockEntity::new, Dev1Blocks.DEV_ENERGY_PROBE).build(null);
    public static final BlockEntityType<DevMonitorBlockEntity> DEV_MONITOR =
        BlockEntityType.Builder.create(DevMonitorBlockEntity::new, Dev1Blocks.DEV_MONITOR).build(null);
    public static final BlockEntityType<DevControllerBlockEntity> DEV_CONTROLLER =
        BlockEntityType.Builder.create(DevControllerBlockEntity::new, Dev1Blocks.DEV_CONTROLLER).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("dev_motor_tier1"), DEV_MOTOR_TIER1);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("dev_motor_tier2"), DEV_MOTOR_TIER2);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("dev_motor_tier3"), DEV_MOTOR_TIER3);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("dev_large_gear"), DEV_LARGE_GEAR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("dev_gear_shaft"), DEV_GEAR_SHAFT);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("dev_gear_housing"), DEV_GEAR_HOUSING);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("dev_debug_terminal"), DEV_DEBUG_TERMINAL);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("dev_energy_probe"), DEV_ENERGY_PROBE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("dev_monitor"), DEV_MONITOR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("dev_controller"), DEV_CONTROLLER);
    }
    private Dev1BlockEntities() {}
}

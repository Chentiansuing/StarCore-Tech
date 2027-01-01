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
package com.owner.techdemo.dev1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.dev1.Dev1Blocks;
import com.owner.techdemo.dev1.entity.DevControllerBlockEntity;
import com.owner.techdemo.dev1.entity.DevDebugTerminalBlockEntity;
import com.owner.techdemo.dev1.entity.DevEnergyProbeBlockEntity;
import com.owner.techdemo.dev1.entity.DevGearHousingBlockEntity;
import com.owner.techdemo.dev1.entity.DevGearShaftBlockEntity;
import com.owner.techdemo.dev1.entity.DevLargeGearBlockEntity;
import com.owner.techdemo.dev1.entity.DevMonitorBlockEntity;
import com.owner.techdemo.dev1.entity.DevMotorTier1BlockEntity;
import com.owner.techdemo.dev1.entity.DevMotorTier2BlockEntity;
import com.owner.techdemo.dev1.entity.DevMotorTier3BlockEntity;
import net.minecraft.block.Block;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public final class Dev1BlockEntities {
    public static final net.minecraft.block.entity.BlockEntityType<DevMotorTier1BlockEntity> DEV_MOTOR_TIER1 = net.minecraft.block.entity.BlockEntityType.Builder.create(DevMotorTier1BlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Dev1Blocks.DEV_MOTOR_TIER1}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DevMotorTier2BlockEntity> DEV_MOTOR_TIER2 = net.minecraft.block.entity.BlockEntityType.Builder.create(DevMotorTier2BlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Dev1Blocks.DEV_MOTOR_TIER2}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DevMotorTier3BlockEntity> DEV_MOTOR_TIER3 = net.minecraft.block.entity.BlockEntityType.Builder.create(DevMotorTier3BlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Dev1Blocks.DEV_MOTOR_TIER3}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DevLargeGearBlockEntity> DEV_LARGE_GEAR = net.minecraft.block.entity.BlockEntityType.Builder.create(DevLargeGearBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Dev1Blocks.DEV_LARGE_GEAR}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DevGearShaftBlockEntity> DEV_GEAR_SHAFT = net.minecraft.block.entity.BlockEntityType.Builder.create(DevGearShaftBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Dev1Blocks.DEV_GEAR_SHAFT}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DevGearHousingBlockEntity> DEV_GEAR_HOUSING = net.minecraft.block.entity.BlockEntityType.Builder.create(DevGearHousingBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Dev1Blocks.DEV_GEAR_HOUSING}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DevDebugTerminalBlockEntity> DEV_DEBUG_TERMINAL = net.minecraft.block.entity.BlockEntityType.Builder.create(DevDebugTerminalBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Dev1Blocks.DEV_DEBUG_TERMINAL}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DevEnergyProbeBlockEntity> DEV_ENERGY_PROBE = net.minecraft.block.entity.BlockEntityType.Builder.create(DevEnergyProbeBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Dev1Blocks.DEV_ENERGY_PROBE}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DevMonitorBlockEntity> DEV_MONITOR = net.minecraft.block.entity.BlockEntityType.Builder.create(DevMonitorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Dev1Blocks.DEV_MONITOR}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DevControllerBlockEntity> DEV_CONTROLLER = net.minecraft.block.entity.BlockEntityType.Builder.create(DevControllerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Dev1Blocks.DEV_CONTROLLER}).build(null);

    public static void register() {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("dev_motor_tier1"), DEV_MOTOR_TIER1);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("dev_motor_tier2"), DEV_MOTOR_TIER2);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("dev_motor_tier3"), DEV_MOTOR_TIER3);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("dev_large_gear"), DEV_LARGE_GEAR);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("dev_gear_shaft"), DEV_GEAR_SHAFT);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("dev_gear_housing"), DEV_GEAR_HOUSING);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("dev_debug_terminal"), DEV_DEBUG_TERMINAL);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("dev_energy_probe"), DEV_ENERGY_PROBE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("dev_monitor"), DEV_MONITOR);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("dev_controller"), DEV_CONTROLLER);
    }

    private Dev1BlockEntities() {
    }
}


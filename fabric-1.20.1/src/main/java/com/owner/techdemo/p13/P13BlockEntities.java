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
package com.owner.techdemo.p13;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.p13.P13Blocks;
import com.owner.techdemo.p13.entity.AltimeterBlockEntity;
import com.owner.techdemo.p13.entity.ConveyorBlockEntity;
import com.owner.techdemo.p13.entity.DroneBlockEntity;
import com.owner.techdemo.p13.entity.GearboxBlockEntity;
import com.owner.techdemo.p13.entity.HeatTorchBlockEntity;
import com.owner.techdemo.p13.entity.RobotBlockEntity;
import com.owner.techdemo.p13.entity.ScreenBlockEntity;
import com.owner.techdemo.p13.entity.SuctionArmBlockEntity;
import com.owner.techdemo.p13.entity.ThermometerBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public final class P13BlockEntities {
    public static final net.minecraft.block.entity.BlockEntityType<HeatTorchBlockEntity> HEAT_TORCH = net.minecraft.block.entity.BlockEntityType.Builder.create(HeatTorchBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{P13Blocks.HEAT_TORCH}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<AltimeterBlockEntity> ALTIMETER = net.minecraft.block.entity.BlockEntityType.Builder.create(AltimeterBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{P13Blocks.ALTIMETER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<ThermometerBlockEntity> THERMOMETER = net.minecraft.block.entity.BlockEntityType.Builder.create(ThermometerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{P13Blocks.THERMOMETER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DroneBlockEntity> DRONE = net.minecraft.block.entity.BlockEntityType.Builder.create(DroneBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{P13Blocks.DRONE}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<RobotBlockEntity> ROBOT = net.minecraft.block.entity.BlockEntityType.Builder.create(RobotBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{P13Blocks.ROBOT}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GearboxBlockEntity> GEARBOX = net.minecraft.block.entity.BlockEntityType.Builder.create(GearboxBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{P13Blocks.GEARBOX}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<ScreenBlockEntity> SCREEN = net.minecraft.block.entity.BlockEntityType.Builder.create(ScreenBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{P13Blocks.SCREEN}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<ConveyorBlockEntity> CONVEYOR = net.minecraft.block.entity.BlockEntityType.Builder.create(ConveyorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{P13Blocks.CONVEYOR}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<SuctionArmBlockEntity> SUCTION_ARM = net.minecraft.block.entity.BlockEntityType.Builder.create(SuctionArmBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{P13Blocks.SUCTION_ARM}).build(null);

    public static void register() {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("heat_torch"), HEAT_TORCH);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("altimeter"), ALTIMETER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("thermometer"), THERMOMETER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("drone"), DRONE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("robot"), ROBOT);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("p13_gearbox"), GEARBOX);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("screen"), SCREEN);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("p13_conveyor"), CONVEYOR);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("suction_arm"), SUCTION_ARM);
    }

    private P13BlockEntities() {
    }
}


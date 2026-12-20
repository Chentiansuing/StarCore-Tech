package com.owner.techdemo.p13;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.p13.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Prototype 1 — Prototype 1 · 新型科技机械 */
public final class P13BlockEntities {
    public static final BlockEntityType<HeatTorchBlockEntity> HEAT_TORCH =
        BlockEntityType.Builder.create(HeatTorchBlockEntity::new, P13Blocks.HEAT_TORCH).build(null);
    public static final BlockEntityType<AltimeterBlockEntity> ALTIMETER =
        BlockEntityType.Builder.create(AltimeterBlockEntity::new, P13Blocks.ALTIMETER).build(null);
    public static final BlockEntityType<ThermometerBlockEntity> THERMOMETER =
        BlockEntityType.Builder.create(ThermometerBlockEntity::new, P13Blocks.THERMOMETER).build(null);
    public static final BlockEntityType<DroneBlockEntity> DRONE =
        BlockEntityType.Builder.create(DroneBlockEntity::new, P13Blocks.DRONE).build(null);
    public static final BlockEntityType<RobotBlockEntity> ROBOT =
        BlockEntityType.Builder.create(RobotBlockEntity::new, P13Blocks.ROBOT).build(null);
    public static final BlockEntityType<GearboxBlockEntity> GEARBOX =
        BlockEntityType.Builder.create(GearboxBlockEntity::new, P13Blocks.GEARBOX).build(null);
    public static final BlockEntityType<ScreenBlockEntity> SCREEN =
        BlockEntityType.Builder.create(ScreenBlockEntity::new, P13Blocks.SCREEN).build(null);
    public static final BlockEntityType<ConveyorBlockEntity> CONVEYOR =
        BlockEntityType.Builder.create(ConveyorBlockEntity::new, P13Blocks.CONVEYOR).build(null);
    public static final BlockEntityType<SuctionArmBlockEntity> SUCTION_ARM =
        BlockEntityType.Builder.create(SuctionArmBlockEntity::new, P13Blocks.SUCTION_ARM).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("heat_torch"), HEAT_TORCH);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("altimeter"), ALTIMETER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("thermometer"), THERMOMETER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("drone"), DRONE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("robot"), ROBOT);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("p13_gearbox"), GEARBOX);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("screen"), SCREEN);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("p13_conveyor"), CONVEYOR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("suction_arm"), SUCTION_ARM);
    }
    private P13BlockEntities() {}
}

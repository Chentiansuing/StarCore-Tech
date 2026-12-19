package com.owner.techdemo.highspeed;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.highspeed.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.2 Beta 1 build109a — high speed motor block entities */
public final class HighSpeedBlockEntities {

    public static final BlockEntityType<HighSpeedMotorTier1BlockEntity> MOTOR_T1 =
            BlockEntityType.Builder.create(HighSpeedMotorTier1BlockEntity::new, HighSpeedBlocks.MOTOR_T1).build(null);
    public static final BlockEntityType<HighSpeedMotorTier2BlockEntity> MOTOR_T2 =
            BlockEntityType.Builder.create(HighSpeedMotorTier2BlockEntity::new, HighSpeedBlocks.MOTOR_T2).build(null);
    public static final BlockEntityType<HighSpeedMotorTier3BlockEntity> MOTOR_T3 =
            BlockEntityType.Builder.create(HighSpeedMotorTier3BlockEntity::new, HighSpeedBlocks.MOTOR_T3).build(null);
    public static final BlockEntityType<TurboMotorBlockEntity> TURBO =
            BlockEntityType.Builder.create(TurboMotorBlockEntity::new, HighSpeedBlocks.TURBO).build(null);
    public static final BlockEntityType<FlywheelBlockEntity> FLYWHEEL =
            BlockEntityType.Builder.create(FlywheelBlockEntity::new, HighSpeedBlocks.FLYWHEEL).build(null);
    public static final BlockEntityType<GearboxBlockEntity> GEARBOX =
            BlockEntityType.Builder.create(GearboxBlockEntity::new, HighSpeedBlocks.GEARBOX).build(null);
    public static final BlockEntityType<ClutchBlockEntity> CLUTCH =
            BlockEntityType.Builder.create(ClutchBlockEntity::new, HighSpeedBlocks.CLUTCH).build(null);
    public static final BlockEntityType<GovernorBlockEntity> GOVERNOR =
            BlockEntityType.Builder.create(GovernorBlockEntity::new, HighSpeedBlocks.GOVERNOR).build(null);
    public static final BlockEntityType<CouplingBlockEntity> COUPLING =
            BlockEntityType.Builder.create(CouplingBlockEntity::new, HighSpeedBlocks.COUPLING).build(null);
    public static final BlockEntityType<TachometerBlockEntity> TACHOMETER =
            BlockEntityType.Builder.create(TachometerBlockEntity::new, HighSpeedBlocks.TACHOMETER).build(null);
    public static final BlockEntityType<PrecisionBearingBlockEntity> BEARING =
            BlockEntityType.Builder.create(PrecisionBearingBlockEntity::new, HighSpeedBlocks.BEARING).build(null);
    public static final BlockEntityType<HighSpeedRotorBlockEntity> ROTOR =
            BlockEntityType.Builder.create(HighSpeedRotorBlockEntity::new, HighSpeedBlocks.ROTOR).build(null);

    public static void register() {
        reg("spd_motor_tier1", MOTOR_T1); reg("spd_motor_tier2", MOTOR_T2);
        reg("spd_motor_tier3", MOTOR_T3); reg("spd_motor_turbo", TURBO);
        reg("spd_flywheel", FLYWHEEL); reg("spd_gearbox", GEARBOX);
        reg("spd_clutch", CLUTCH); reg("spd_governor", GOVERNOR);
        reg("spd_coupling", COUPLING); reg("spd_tachometer", TACHOMETER);
        reg("spd_bearing", BEARING); reg("spd_rotor", ROTOR);
    }

    private static void reg(String id, BlockEntityType<?> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private HighSpeedBlockEntities() {}
}

package com.owner.techdemo.a4space;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.a4space.entity.A4WorkBlockEntity;
import com.owner.techdemo.a4space.entity.CryoCoolerBlockEntity;
import com.owner.techdemo.a4space.entity.LaunchPadBlockEntity;
import com.owner.techdemo.a4space.entity.MissionConsoleBlockEntity;
import com.owner.techdemo.a4space.entity.PropellantTankBlockEntity;
import com.owner.techdemo.a4space.entity.SatelliteTrackerBlockEntity;
import com.owner.techdemo.a4space.entity.SolarArrayBlockEntity;
import com.owner.techdemo.a4space.entity.TelemetryDishBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Alpha 4 — 8 类方块实体类型（覆盖 12 个方块）。 */
public final class A4BlockEntities {

    public static final BlockEntityType<LaunchPadBlockEntity> LAUNCH_PAD =
            BlockEntityType.Builder.create(LaunchPadBlockEntity::new, A4Blocks.LAUNCH_PAD).build(null);
    public static final BlockEntityType<PropellantTankBlockEntity> PROPELLANT_TANK =
            BlockEntityType.Builder.create(PropellantTankBlockEntity::new, A4Blocks.PROPELLANT_TANK).build(null);
    public static final BlockEntityType<CryoCoolerBlockEntity> CRYO_COOLER =
            BlockEntityType.Builder.create(CryoCoolerBlockEntity::new, A4Blocks.CRYO_COOLER).build(null);
    public static final BlockEntityType<A4WorkBlockEntity> WORK =
            BlockEntityType.Builder.create(
                    (p, s) -> new A4WorkBlockEntity(p, s, A4Blocks.workKind(s.getBlock())),
                    A4Blocks.ROCKET_ASSEMBLER, A4Blocks.ORBIT_RELAY,
                    A4Blocks.EARTH_OBSERVER, A4Blocks.MICROGRAVITY_LAB, A4Blocks.ORBIT_TETHER).build(null);
    public static final BlockEntityType<TelemetryDishBlockEntity> TELEMETRY_DISH =
            BlockEntityType.Builder.create(TelemetryDishBlockEntity::new, A4Blocks.TELEMETRY_DISH).build(null);
    public static final BlockEntityType<MissionConsoleBlockEntity> MISSION_CONSOLE =
            BlockEntityType.Builder.create(MissionConsoleBlockEntity::new, A4Blocks.MISSION_CONSOLE).build(null);
    public static final BlockEntityType<SolarArrayBlockEntity> SOLAR_ARRAY =
            BlockEntityType.Builder.create(SolarArrayBlockEntity::new, A4Blocks.SOLAR_ARRAY).build(null);
    public static final BlockEntityType<SatelliteTrackerBlockEntity> SATELLITE_TRACKER =
            BlockEntityType.Builder.create(SatelliteTrackerBlockEntity::new, A4Blocks.SATELLITE_TRACKER).build(null);

    public static void register() {
        reg("a4s_launch_pad", LAUNCH_PAD);
        reg("a4s_propellant_tank", PROPELLANT_TANK);
        reg("a4s_cryo_cooler", CRYO_COOLER);
        reg("a4s_work", WORK);
        reg("a4s_telemetry_dish", TELEMETRY_DISH);
        reg("a4s_mission_console", MISSION_CONSOLE);
        reg("a4s_solar_array", SOLAR_ARRAY);
        reg("a4s_satellite_tracker", SATELLITE_TRACKER);
    }

    private static <T extends BlockEntity> void reg(String id, BlockEntityType<T> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private A4BlockEntities() {}
}

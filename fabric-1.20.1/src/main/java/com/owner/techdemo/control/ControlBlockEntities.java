package com.owner.techdemo.control;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.control.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.2 Beta 1.1 build30a — central control block entities */
public final class ControlBlockEntities {

    public static final BlockEntityType<MasterConsoleBlockEntity> CONSOLE =
            BlockEntityType.Builder.create(MasterConsoleBlockEntity::new, ControlBlocks.CONSOLE).build(null);
    public static final BlockEntityType<SensorNodeBlockEntity> SENSOR =
            BlockEntityType.Builder.create(SensorNodeBlockEntity::new, ControlBlocks.SENSOR).build(null);
    public static final BlockEntityType<StatusDisplayBlockEntity> DISPLAY =
            BlockEntityType.Builder.create(StatusDisplayBlockEntity::new, ControlBlocks.DISPLAY).build(null);
    public static final BlockEntityType<AlarmBlockEntity> ALARM =
            BlockEntityType.Builder.create(AlarmBlockEntity::new, ControlBlocks.ALARM).build(null);
    public static final BlockEntityType<PowerMeterBlockEntity> POWER_METER =
            BlockEntityType.Builder.create(PowerMeterBlockEntity::new, ControlBlocks.POWER_METER).build(null);
    public static final BlockEntityType<SteamGaugeBlockEntity> STEAM_GAUGE =
            BlockEntityType.Builder.create(SteamGaugeBlockEntity::new, ControlBlocks.STEAM_GAUGE).build(null);
    public static final BlockEntityType<RpmMeterBlockEntity> RPM_METER =
            BlockEntityType.Builder.create(RpmMeterBlockEntity::new, ControlBlocks.RPM_METER).build(null);
    public static final BlockEntityType<RedstoneBridgeBlockEntity> BRIDGE =
            BlockEntityType.Builder.create(RedstoneBridgeBlockEntity::new, ControlBlocks.BRIDGE).build(null);
    public static final BlockEntityType<NetworkHubBlockEntity> HUB =
            BlockEntityType.Builder.create(NetworkHubBlockEntity::new, ControlBlocks.HUB).build(null);
    public static final BlockEntityType<DataLoggerBlockEntity> LOGGER =
            BlockEntityType.Builder.create(DataLoggerBlockEntity::new, ControlBlocks.LOGGER).build(null);

    public static void register() {
        reg("ctl_master_console", CONSOLE); reg("ctl_sensor_node", SENSOR);
        reg("ctl_status_display", DISPLAY); reg("ctl_alarm", ALARM);
        reg("ctl_power_meter", POWER_METER); reg("ctl_steam_gauge", STEAM_GAUGE);
        reg("ctl_rpm_meter", RPM_METER); reg("ctl_redstone_bridge", BRIDGE);
        reg("ctl_network_hub", HUB); reg("ctl_data_logger", LOGGER);
    }

    private static void reg(String id, BlockEntityType<?> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private ControlBlockEntities() {}
}

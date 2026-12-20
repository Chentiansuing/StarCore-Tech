package com.owner.techdemo.wep;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.wep.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.2 Beta 1.1 build254a — wireless energy block entities */
public final class WepBlockEntities {

    public static final BlockEntityType<TransmitterBlockEntity> TRANSMITTER =
            BlockEntityType.Builder.create(TransmitterBlockEntity::new, WepBlocks.TRANSMITTER).build(null);
    public static final BlockEntityType<ReceiverBlockEntity> RECEIVER =
            BlockEntityType.Builder.create(ReceiverBlockEntity::new, WepBlocks.RECEIVER).build(null);
    public static final BlockEntityType<RelayBlockEntity> RELAY =
            BlockEntityType.Builder.create(RelayBlockEntity::new, WepBlocks.RELAY).build(null);
    public static final BlockEntityType<FocuserBlockEntity> FOCUSER =
            BlockEntityType.Builder.create(FocuserBlockEntity::new, WepBlocks.FOCUSER).build(null);
    public static final BlockEntityType<AmplifierBlockEntity> AMPLIFIER =
            BlockEntityType.Builder.create(AmplifierBlockEntity::new, WepBlocks.AMPLIFIER).build(null);
    public static final BlockEntityType<ConverterBlockEntity> CONVERTER =
            BlockEntityType.Builder.create(ConverterBlockEntity::new, WepBlocks.CONVERTER).build(null);
    public static final BlockEntityType<WepBatteryBlockEntity> BATTERY =
            BlockEntityType.Builder.create(WepBatteryBlockEntity::new, WepBlocks.BATTERY).build(null);
    public static final BlockEntityType<RedirectorBlockEntity> REDIRECTOR =
            BlockEntityType.Builder.create(RedirectorBlockEntity::new, WepBlocks.REDIRECTOR).build(null);
    public static final BlockEntityType<WepFilterBlockEntity> FILTER =
            BlockEntityType.Builder.create(WepFilterBlockEntity::new, WepBlocks.FILTER).build(null);
    public static final BlockEntityType<WepMonitorBlockEntity> MONITOR =
            BlockEntityType.Builder.create(WepMonitorBlockEntity::new, WepBlocks.MONITOR).build(null);
    public static final BlockEntityType<WepControllerBlockEntity> CONTROLLER =
            BlockEntityType.Builder.create(WepControllerBlockEntity::new, WepBlocks.CONTROLLER).build(null);
    public static final BlockEntityType<AntennaBlockEntity> ANTENNA =
            BlockEntityType.Builder.create(AntennaBlockEntity::new, WepBlocks.ANTENNA).build(null);

    public static void register() {
        reg("wep_transmitter", TRANSMITTER); reg("wep_receiver", RECEIVER);
        reg("wep_relay", RELAY); reg("wep_focuser", FOCUSER);
        reg("wep_amplifier", AMPLIFIER); reg("wep_converter", CONVERTER);
        reg("wep_battery", BATTERY); reg("wep_redirector", REDIRECTOR);
        reg("wep_filter", FILTER); reg("wep_monitor", MONITOR);
        reg("wep_controller", CONTROLLER); reg("wep_antenna", ANTENNA);
    }

    private static void reg(String id, BlockEntityType<?> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private WepBlockEntities() {}
}

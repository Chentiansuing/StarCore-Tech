package com.owner.techdemo.wep;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.wep.entity.*;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * 1.2 Beta 1.1 build254a — 无线能量传输网络：发射塔/接收器/中继/聚焦/放大/转换/储能。
 * 频率配对 + 距离衰减 + 视线遮挡 = 真正要玩家搭建优化的无线供电。
 */
public final class WepBlocks {

    public static final Block TRANSMITTER = new MachineBlock<TransmitterBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(14).mapColor(MapColor.CYAN)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new TransmitterBlockEntity(p, s); }
        @Override protected BlockEntityType<TransmitterBlockEntity> getBlockEntityType() { return WepBlockEntities.TRANSMITTER; }
        @Nullable @Override protected BlockEntityTicker<TransmitterBlockEntity> getServerTicker() { return TransmitterBlockEntity::tick; }
    };

    public static final Block RECEIVER = new MachineBlock<ReceiverBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(10).mapColor(MapColor.BLUE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ReceiverBlockEntity(p, s); }
        @Override protected BlockEntityType<ReceiverBlockEntity> getBlockEntityType() { return WepBlockEntities.RECEIVER; }
        @Nullable @Override protected BlockEntityTicker<ReceiverBlockEntity> getServerTicker() { return ReceiverBlockEntity::tick; }
    };

    public static final Block RELAY = new MachineBlock<RelayBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(8).mapColor(MapColor.LIGHT_BLUE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RelayBlockEntity(p, s); }
        @Override protected BlockEntityType<RelayBlockEntity> getBlockEntityType() { return WepBlockEntities.RELAY; }
        @Nullable @Override protected BlockEntityTicker<RelayBlockEntity> getServerTicker() { return RelayBlockEntity::tick; }
    };

    public static final Block FOCUSER = new MachineBlock<FocuserBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(7).mapColor(MapColor.PURPLE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new FocuserBlockEntity(p, s); }
        @Override protected BlockEntityType<FocuserBlockEntity> getBlockEntityType() { return WepBlockEntities.FOCUSER; }
        @Nullable @Override protected BlockEntityTicker<FocuserBlockEntity> getServerTicker() { return FocuserBlockEntity::tick; }
    };

    public static final Block AMPLIFIER = new MachineBlock<AmplifierBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(9).mapColor(MapColor.MAGENTA)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AmplifierBlockEntity(p, s); }
        @Override protected BlockEntityType<AmplifierBlockEntity> getBlockEntityType() { return WepBlockEntities.AMPLIFIER; }
        @Nullable @Override protected BlockEntityTicker<AmplifierBlockEntity> getServerTicker() { return AmplifierBlockEntity::tick; }
    };

    public static final Block CONVERTER = new MachineBlock<ConverterBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(8).mapColor(MapColor.ORANGE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ConverterBlockEntity(p, s); }
        @Override protected BlockEntityType<ConverterBlockEntity> getBlockEntityType() { return WepBlockEntities.CONVERTER; }
        @Nullable @Override protected BlockEntityTicker<ConverterBlockEntity> getServerTicker() { return ConverterBlockEntity::tick; }
    };

    public static final Block BATTERY = new MachineBlock<WepBatteryBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(6).mapColor(MapColor.GREEN)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new WepBatteryBlockEntity(p, s); }
        @Override protected BlockEntityType<WepBatteryBlockEntity> getBlockEntityType() { return WepBlockEntities.BATTERY; }
        @Nullable @Override protected BlockEntityTicker<WepBatteryBlockEntity> getServerTicker() { return WepBatteryBlockEntity::tick; }
    };

    public static final Block REDIRECTOR = new MachineBlock<RedirectorBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(7).mapColor(MapColor.GOLD)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RedirectorBlockEntity(p, s); }
        @Override protected BlockEntityType<RedirectorBlockEntity> getBlockEntityType() { return WepBlockEntities.REDIRECTOR; }
        @Nullable @Override protected BlockEntityTicker<RedirectorBlockEntity> getServerTicker() { return RedirectorBlockEntity::tick; }
    };

    public static final Block FILTER = new MachineBlock<WepFilterBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(6).mapColor(MapColor.PINK)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new WepFilterBlockEntity(p, s); }
        @Override protected BlockEntityType<WepFilterBlockEntity> getBlockEntityType() { return WepBlockEntities.FILTER; }
        @Nullable @Override protected BlockEntityTicker<WepFilterBlockEntity> getServerTicker() { return WepFilterBlockEntity::tick; }
    };

    public static final Block MONITOR = new MachineBlock<WepMonitorBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(9).mapColor(MapColor.LIGHT_BLUE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new WepMonitorBlockEntity(p, s); }
        @Override protected BlockEntityType<WepMonitorBlockEntity> getBlockEntityType() { return WepBlockEntities.MONITOR; }
        @Nullable @Override protected BlockEntityTicker<WepMonitorBlockEntity> getServerTicker() { return WepMonitorBlockEntity::tick; }
    };

    public static final Block CONTROLLER = new MachineBlock<WepControllerBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(10).mapColor(MapColor.RED)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new WepControllerBlockEntity(p, s); }
        @Override protected BlockEntityType<WepControllerBlockEntity> getBlockEntityType() { return WepBlockEntities.CONTROLLER; }
        @Nullable @Override protected BlockEntityTicker<WepControllerBlockEntity> getServerTicker() { return WepControllerBlockEntity::tick; }
    };

    public static final Block ANTENNA = new MachineBlock<AntennaBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(5).mapColor(MapColor.IRON_GRAY)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AntennaBlockEntity(p, s); }
        @Override protected BlockEntityType<AntennaBlockEntity> getBlockEntityType() { return WepBlockEntities.ANTENNA; }
        @Nullable @Override protected BlockEntityTicker<AntennaBlockEntity> getServerTicker() { return AntennaBlockEntity::tick; }
    };

    public static void register() {
        reg("wep_transmitter", TRANSMITTER);
        reg("wep_receiver", RECEIVER);
        reg("wep_relay", RELAY);
        reg("wep_focuser", FOCUSER);
        reg("wep_amplifier", AMPLIFIER);
        reg("wep_converter", CONVERTER);
        reg("wep_battery", BATTERY);
        reg("wep_redirector", REDIRECTOR);
        reg("wep_filter", FILTER);
        reg("wep_monitor", MONITOR);
        reg("wep_controller", CONTROLLER);
        reg("wep_antenna", ANTENNA);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id),
                new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private WepBlocks() {}
}

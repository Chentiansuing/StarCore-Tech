/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings
 *  net.minecraft.item.BlockItem
 *  net.minecraft.item.Item.Settings
 *  net.minecraft.block.Block
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.registry.Registry
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.entity.BlockEntityType
 *  net.minecraft.block.BlockState
 *  net.minecraft.util.Identifier
 *  net.minecraft.block.MapColor
 *  net.minecraft.block.entity.BlockEntityTicker
 *  net.minecraft.registry.Registries
 *  org.jetbrains.annotations.Nullable
 */
package com.owner.techdemo.wep;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.wep.WepBlockEntities;
import com.owner.techdemo.wep.entity.AmplifierBlockEntity;
import com.owner.techdemo.wep.entity.AntennaBlockEntity;
import com.owner.techdemo.wep.entity.ConverterBlockEntity;
import com.owner.techdemo.wep.entity.FocuserBlockEntity;
import com.owner.techdemo.wep.entity.ReceiverBlockEntity;
import com.owner.techdemo.wep.entity.RedirectorBlockEntity;
import com.owner.techdemo.wep.entity.RelayBlockEntity;
import com.owner.techdemo.wep.entity.TransmitterBlockEntity;
import com.owner.techdemo.wep.entity.WepBatteryBlockEntity;
import com.owner.techdemo.wep.entity.WepControllerBlockEntity;
import com.owner.techdemo.wep.entity.WepFilterBlockEntity;
import com.owner.techdemo.wep.entity.WepMonitorBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import org.jetbrains.annotations.Nullable;

public final class WepBlocks {
    public static final net.minecraft.block.Block TRANSMITTER = new MachineBlock<TransmitterBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(14).mapColor(net.minecraft.block.MapColor.CYAN)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new TransmitterBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<TransmitterBlockEntity> getBlockEntityType() {
            return WepBlockEntities.TRANSMITTER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<TransmitterBlockEntity> getServerTicker() {
            return TransmitterBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block RECEIVER = new MachineBlock<ReceiverBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(10).mapColor(net.minecraft.block.MapColor.BLUE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new ReceiverBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<ReceiverBlockEntity> getBlockEntityType() {
            return WepBlockEntities.RECEIVER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<ReceiverBlockEntity> getServerTicker() {
            return ReceiverBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block RELAY = new MachineBlock<RelayBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(8).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new RelayBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<RelayBlockEntity> getBlockEntityType() {
            return WepBlockEntities.RELAY;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<RelayBlockEntity> getServerTicker() {
            return RelayBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block FOCUSER = new MachineBlock<FocuserBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(7).mapColor(net.minecraft.block.MapColor.PURPLE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new FocuserBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<FocuserBlockEntity> getBlockEntityType() {
            return WepBlockEntities.FOCUSER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<FocuserBlockEntity> getServerTicker() {
            return FocuserBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block AMPLIFIER = new MachineBlock<AmplifierBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(9).mapColor(net.minecraft.block.MapColor.MAGENTA)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new AmplifierBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<AmplifierBlockEntity> getBlockEntityType() {
            return WepBlockEntities.AMPLIFIER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<AmplifierBlockEntity> getServerTicker() {
            return AmplifierBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block CONVERTER = new MachineBlock<ConverterBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(8).mapColor(net.minecraft.block.MapColor.ORANGE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new ConverterBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<ConverterBlockEntity> getBlockEntityType() {
            return WepBlockEntities.CONVERTER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<ConverterBlockEntity> getServerTicker() {
            return ConverterBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block BATTERY = new MachineBlock<WepBatteryBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(6).mapColor(net.minecraft.block.MapColor.GREEN)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new WepBatteryBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<WepBatteryBlockEntity> getBlockEntityType() {
            return WepBlockEntities.BATTERY;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<WepBatteryBlockEntity> getServerTicker() {
            return WepBatteryBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block REDIRECTOR = new MachineBlock<RedirectorBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(7).mapColor(net.minecraft.block.MapColor.GOLD)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new RedirectorBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<RedirectorBlockEntity> getBlockEntityType() {
            return WepBlockEntities.REDIRECTOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<RedirectorBlockEntity> getServerTicker() {
            return RedirectorBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block FILTER = new MachineBlock<WepFilterBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(6).mapColor(net.minecraft.block.MapColor.PINK)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new WepFilterBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<WepFilterBlockEntity> getBlockEntityType() {
            return WepBlockEntities.FILTER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<WepFilterBlockEntity> getServerTicker() {
            return WepFilterBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block MONITOR = new MachineBlock<WepMonitorBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(9).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new WepMonitorBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<WepMonitorBlockEntity> getBlockEntityType() {
            return WepBlockEntities.MONITOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<WepMonitorBlockEntity> getServerTicker() {
            return WepMonitorBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block CONTROLLER = new MachineBlock<WepControllerBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(10).mapColor(net.minecraft.block.MapColor.RED)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new WepControllerBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<WepControllerBlockEntity> getBlockEntityType() {
            return WepBlockEntities.CONTROLLER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<WepControllerBlockEntity> getServerTicker() {
            return WepControllerBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block ANTENNA = new MachineBlock<AntennaBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(5).mapColor(net.minecraft.block.MapColor.IRON_GRAY)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new AntennaBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<AntennaBlockEntity> getBlockEntityType() {
            return WepBlockEntities.ANTENNA;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<AntennaBlockEntity> getServerTicker() {
            return AntennaBlockEntity::tick;
        }
    };

    public static void register() {
        WepBlocks.reg("wep_transmitter", TRANSMITTER);
        WepBlocks.reg("wep_receiver", RECEIVER);
        WepBlocks.reg("wep_relay", RELAY);
        WepBlocks.reg("wep_focuser", FOCUSER);
        WepBlocks.reg("wep_amplifier", AMPLIFIER);
        WepBlocks.reg("wep_converter", CONVERTER);
        WepBlocks.reg("wep_battery", BATTERY);
        WepBlocks.reg("wep_redirector", REDIRECTOR);
        WepBlocks.reg("wep_filter", FILTER);
        WepBlocks.reg("wep_monitor", MONITOR);
        WepBlocks.reg("wep_controller", CONTROLLER);
        WepBlocks.reg("wep_antenna", ANTENNA);
    }

    private static void reg(String id, net.minecraft.block.Block block) {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)block);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private WepBlocks() {
    }
}


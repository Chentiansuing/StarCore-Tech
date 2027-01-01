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
package com.owner.techdemo.control;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.control.ControlBlockEntities;
import com.owner.techdemo.control.entity.AlarmBlockEntity;
import com.owner.techdemo.control.entity.DataLoggerBlockEntity;
import com.owner.techdemo.control.entity.MasterConsoleBlockEntity;
import com.owner.techdemo.control.entity.NetworkHubBlockEntity;
import com.owner.techdemo.control.entity.PowerMeterBlockEntity;
import com.owner.techdemo.control.entity.RedstoneBridgeBlockEntity;
import com.owner.techdemo.control.entity.RpmMeterBlockEntity;
import com.owner.techdemo.control.entity.SensorNodeBlockEntity;
import com.owner.techdemo.control.entity.StatusDisplayBlockEntity;
import com.owner.techdemo.control.entity.SteamGaugeBlockEntity;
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

public final class ControlBlocks {
    public static final net.minecraft.block.Block CONSOLE = new MachineBlock<MasterConsoleBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(12).mapColor(net.minecraft.block.MapColor.CYAN)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new MasterConsoleBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<MasterConsoleBlockEntity> getBlockEntityType() {
            return ControlBlockEntities.CONSOLE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<MasterConsoleBlockEntity> getServerTicker() {
            return MasterConsoleBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block SENSOR = new MachineBlock<SensorNodeBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(7).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new SensorNodeBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<SensorNodeBlockEntity> getBlockEntityType() {
            return ControlBlockEntities.SENSOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<SensorNodeBlockEntity> getServerTicker() {
            return SensorNodeBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block DISPLAY = new MachineBlock<StatusDisplayBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(9).mapColor(net.minecraft.block.MapColor.BLUE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new StatusDisplayBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<StatusDisplayBlockEntity> getBlockEntityType() {
            return ControlBlockEntities.DISPLAY;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<StatusDisplayBlockEntity> getServerTicker() {
            return StatusDisplayBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block ALARM = new MachineBlock<AlarmBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(10).mapColor(net.minecraft.block.MapColor.RED)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new AlarmBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<AlarmBlockEntity> getBlockEntityType() {
            return ControlBlockEntities.ALARM;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<AlarmBlockEntity> getServerTicker() {
            return AlarmBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block POWER_METER = new MachineBlock<PowerMeterBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(6).mapColor(net.minecraft.block.MapColor.GREEN)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new PowerMeterBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<PowerMeterBlockEntity> getBlockEntityType() {
            return ControlBlockEntities.POWER_METER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<PowerMeterBlockEntity> getServerTicker() {
            return PowerMeterBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block STEAM_GAUGE = new MachineBlock<SteamGaugeBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(6).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new SteamGaugeBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<SteamGaugeBlockEntity> getBlockEntityType() {
            return ControlBlockEntities.STEAM_GAUGE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<SteamGaugeBlockEntity> getServerTicker() {
            return SteamGaugeBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block RPM_METER = new MachineBlock<RpmMeterBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(6).mapColor(net.minecraft.block.MapColor.GOLD)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new RpmMeterBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<RpmMeterBlockEntity> getBlockEntityType() {
            return ControlBlockEntities.RPM_METER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<RpmMeterBlockEntity> getServerTicker() {
            return RpmMeterBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block BRIDGE = new MachineBlock<RedstoneBridgeBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(4).mapColor(net.minecraft.block.MapColor.STONE_GRAY)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new RedstoneBridgeBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<RedstoneBridgeBlockEntity> getBlockEntityType() {
            return ControlBlockEntities.BRIDGE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<RedstoneBridgeBlockEntity> getServerTicker() {
            return RedstoneBridgeBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block HUB = new MachineBlock<NetworkHubBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(10).mapColor(net.minecraft.block.MapColor.PURPLE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new NetworkHubBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<NetworkHubBlockEntity> getBlockEntityType() {
            return ControlBlockEntities.HUB;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<NetworkHubBlockEntity> getServerTicker() {
            return NetworkHubBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block LOGGER = new MachineBlock<DataLoggerBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(5).mapColor(net.minecraft.block.MapColor.IRON_GRAY)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DataLoggerBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DataLoggerBlockEntity> getBlockEntityType() {
            return ControlBlockEntities.LOGGER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DataLoggerBlockEntity> getServerTicker() {
            return DataLoggerBlockEntity::tick;
        }
    };

    public static void register() {
        ControlBlocks.reg("ctl_master_console", CONSOLE);
        ControlBlocks.reg("ctl_sensor_node", SENSOR);
        ControlBlocks.reg("ctl_status_display", DISPLAY);
        ControlBlocks.reg("ctl_alarm", ALARM);
        ControlBlocks.reg("ctl_power_meter", POWER_METER);
        ControlBlocks.reg("ctl_steam_gauge", STEAM_GAUGE);
        ControlBlocks.reg("ctl_rpm_meter", RPM_METER);
        ControlBlocks.reg("ctl_redstone_bridge", BRIDGE);
        ControlBlocks.reg("ctl_network_hub", HUB);
        ControlBlocks.reg("ctl_data_logger", LOGGER);
    }

    private static void reg(String id, net.minecraft.block.Block block) {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)block);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private ControlBlocks() {
    }
}


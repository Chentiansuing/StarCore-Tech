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
 *  net.minecraft.block.AbstractBlock.Settings
 *  net.minecraft.block.entity.BlockEntityTicker
 *  net.minecraft.registry.Registries
 *  org.jetbrains.annotations.Nullable
 */
package com.owner.techdemo.dev1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.dev1.Dev1BlockEntities;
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
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import org.jetbrains.annotations.Nullable;

public final class Dev1Blocks {
    public static final net.minecraft.block.Block DEV_MOTOR_TIER1 = new DevMotorTier1Block();
    public static final net.minecraft.block.Block DEV_MOTOR_TIER2 = new DevMotorTier2Block();
    public static final net.minecraft.block.Block DEV_MOTOR_TIER3 = new DevMotorTier3Block();
    public static final net.minecraft.block.Block DEV_LARGE_GEAR = new DevLargeGearBlock();
    public static final net.minecraft.block.Block DEV_GEAR_SHAFT = new DevGearShaftBlock();
    public static final net.minecraft.block.Block DEV_GEAR_HOUSING = new DevGearHousingBlock();
    public static final net.minecraft.block.Block DEV_DEBUG_TERMINAL = new DevDebugTerminalBlock();
    public static final net.minecraft.block.Block DEV_ENERGY_PROBE = new DevEnergyProbeBlock();
    public static final net.minecraft.block.Block DEV_MONITOR = new DevMonitorBlock();
    public static final net.minecraft.block.Block DEV_CONTROLLER = new DevControllerBlock();
    public static final net.minecraft.block.Block DEV_JUNCTION = Dev1Blocks.simple(7.0f, net.minecraft.block.MapColor.ORANGE);
    public static final net.minecraft.block.Block DEV_SPEED_SENSOR = Dev1Blocks.simple(6.0f, net.minecraft.block.MapColor.LIME);

    private static net.minecraft.block.Block simple(float h, net.minecraft.block.MapColor c) {
        return new net.minecraft.block.Block((net.minecraft.block.AbstractBlock.Settings)FabricBlockSettings.create().hardness(h).resistance(h * 2.0f).mapColor(c));
    }

    public static void register() {
        Dev1Blocks.reg("dev_motor_tier1", DEV_MOTOR_TIER1);
        Dev1Blocks.reg("dev_motor_tier2", DEV_MOTOR_TIER2);
        Dev1Blocks.reg("dev_motor_tier3", DEV_MOTOR_TIER3);
        Dev1Blocks.reg("dev_large_gear", DEV_LARGE_GEAR);
        Dev1Blocks.reg("dev_gear_shaft", DEV_GEAR_SHAFT);
        Dev1Blocks.reg("dev_gear_housing", DEV_GEAR_HOUSING);
        Dev1Blocks.reg("dev_debug_terminal", DEV_DEBUG_TERMINAL);
        Dev1Blocks.reg("dev_energy_probe", DEV_ENERGY_PROBE);
        Dev1Blocks.reg("dev_monitor", DEV_MONITOR);
        Dev1Blocks.reg("dev_controller", DEV_CONTROLLER);
        Dev1Blocks.reg("dev_junction", DEV_JUNCTION);
        Dev1Blocks.reg("dev_speed_sensor", DEV_SPEED_SENSOR);
    }

    private static void reg(String id, net.minecraft.block.Block block) {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)block);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private Dev1Blocks() {
    }

    public static final class DevMotorTier1Block
    extends MachineBlock<DevMotorTier1BlockEntity> {
        public DevMotorTier1Block() {
            super(FabricBlockSettings.create().hardness(8.0f).luminance(9).mapColor(net.minecraft.block.MapColor.BLUE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DevMotorTier1BlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DevMotorTier1BlockEntity> getBlockEntityType() {
            return Dev1BlockEntities.DEV_MOTOR_TIER1;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DevMotorTier1BlockEntity> getServerTicker() {
            return DevMotorTier1BlockEntity::tick;
        }
    }

    public static final class DevMotorTier2Block
    extends MachineBlock<DevMotorTier2BlockEntity> {
        public DevMotorTier2Block() {
            super(FabricBlockSettings.create().hardness(9.0f).luminance(11).mapColor(net.minecraft.block.MapColor.CYAN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DevMotorTier2BlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DevMotorTier2BlockEntity> getBlockEntityType() {
            return Dev1BlockEntities.DEV_MOTOR_TIER2;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DevMotorTier2BlockEntity> getServerTicker() {
            return DevMotorTier2BlockEntity::tick;
        }
    }

    public static final class DevMotorTier3Block
    extends MachineBlock<DevMotorTier3BlockEntity> {
        public DevMotorTier3Block() {
            super(FabricBlockSettings.create().hardness(10.0f).luminance(13).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DevMotorTier3BlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DevMotorTier3BlockEntity> getBlockEntityType() {
            return Dev1BlockEntities.DEV_MOTOR_TIER3;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DevMotorTier3BlockEntity> getServerTicker() {
            return DevMotorTier3BlockEntity::tick;
        }
    }

    public static final class DevLargeGearBlock
    extends MachineBlock<DevLargeGearBlockEntity> {
        public DevLargeGearBlock() {
            super(FabricBlockSettings.create().hardness(10.0f).luminance(8).mapColor(net.minecraft.block.MapColor.GRAY));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DevLargeGearBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DevLargeGearBlockEntity> getBlockEntityType() {
            return Dev1BlockEntities.DEV_LARGE_GEAR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DevLargeGearBlockEntity> getServerTicker() {
            return DevLargeGearBlockEntity::tick;
        }
    }

    public static final class DevGearShaftBlock
    extends MachineBlock<DevGearShaftBlockEntity> {
        public DevGearShaftBlock() {
            super(FabricBlockSettings.create().hardness(7.0f).luminance(6).mapColor(net.minecraft.block.MapColor.STONE_GRAY));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DevGearShaftBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DevGearShaftBlockEntity> getBlockEntityType() {
            return Dev1BlockEntities.DEV_GEAR_SHAFT;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DevGearShaftBlockEntity> getServerTicker() {
            return DevGearShaftBlockEntity::tick;
        }
    }

    public static final class DevGearHousingBlock
    extends MachineBlock<DevGearHousingBlockEntity> {
        public DevGearHousingBlock() {
            super(FabricBlockSettings.create().hardness(11.0f).luminance(5).mapColor(net.minecraft.block.MapColor.GRAY));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DevGearHousingBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DevGearHousingBlockEntity> getBlockEntityType() {
            return Dev1BlockEntities.DEV_GEAR_HOUSING;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DevGearHousingBlockEntity> getServerTicker() {
            return DevGearHousingBlockEntity::tick;
        }
    }

    public static final class DevDebugTerminalBlock
    extends MachineBlock<DevDebugTerminalBlockEntity> {
        public DevDebugTerminalBlock() {
            super(FabricBlockSettings.create().hardness(6.0f).luminance(12).mapColor(net.minecraft.block.MapColor.GREEN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DevDebugTerminalBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DevDebugTerminalBlockEntity> getBlockEntityType() {
            return Dev1BlockEntities.DEV_DEBUG_TERMINAL;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DevDebugTerminalBlockEntity> getServerTicker() {
            return DevDebugTerminalBlockEntity::tick;
        }
    }

    public static final class DevEnergyProbeBlock
    extends MachineBlock<DevEnergyProbeBlockEntity> {
        public DevEnergyProbeBlock() {
            super(FabricBlockSettings.create().hardness(6.0f).luminance(10).mapColor(net.minecraft.block.MapColor.GOLD));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DevEnergyProbeBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DevEnergyProbeBlockEntity> getBlockEntityType() {
            return Dev1BlockEntities.DEV_ENERGY_PROBE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DevEnergyProbeBlockEntity> getServerTicker() {
            return DevEnergyProbeBlockEntity::tick;
        }
    }

    public static final class DevMonitorBlock
    extends MachineBlock<DevMonitorBlockEntity> {
        public DevMonitorBlock() {
            super(FabricBlockSettings.create().hardness(5.0f).luminance(14).mapColor(net.minecraft.block.MapColor.CYAN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DevMonitorBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DevMonitorBlockEntity> getBlockEntityType() {
            return Dev1BlockEntities.DEV_MONITOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DevMonitorBlockEntity> getServerTicker() {
            return DevMonitorBlockEntity::tick;
        }
    }

    public static final class DevControllerBlock
    extends MachineBlock<DevControllerBlockEntity> {
        public DevControllerBlock() {
            super(FabricBlockSettings.create().hardness(9.0f).luminance(11).mapColor(net.minecraft.block.MapColor.PURPLE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DevControllerBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DevControllerBlockEntity> getBlockEntityType() {
            return Dev1BlockEntities.DEV_CONTROLLER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DevControllerBlockEntity> getServerTicker() {
            return DevControllerBlockEntity::tick;
        }
    }
}


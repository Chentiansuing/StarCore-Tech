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
package com.owner.techdemo.highspeed;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.highspeed.HighSpeedBlockEntities;
import com.owner.techdemo.highspeed.entity.ClutchBlockEntity;
import com.owner.techdemo.highspeed.entity.CouplingBlockEntity;
import com.owner.techdemo.highspeed.entity.FlywheelBlockEntity;
import com.owner.techdemo.highspeed.entity.GearboxBlockEntity;
import com.owner.techdemo.highspeed.entity.GovernorBlockEntity;
import com.owner.techdemo.highspeed.entity.HighSpeedMotorTier1BlockEntity;
import com.owner.techdemo.highspeed.entity.HighSpeedMotorTier2BlockEntity;
import com.owner.techdemo.highspeed.entity.HighSpeedMotorTier3BlockEntity;
import com.owner.techdemo.highspeed.entity.HighSpeedRotorBlockEntity;
import com.owner.techdemo.highspeed.entity.PrecisionBearingBlockEntity;
import com.owner.techdemo.highspeed.entity.TachometerBlockEntity;
import com.owner.techdemo.highspeed.entity.TurboMotorBlockEntity;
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

public final class HighSpeedBlocks {
    public static final net.minecraft.block.Block MOTOR_T1 = new MachineBlock<HighSpeedMotorTier1BlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(9).mapColor(net.minecraft.block.MapColor.RED)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new HighSpeedMotorTier1BlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<HighSpeedMotorTier1BlockEntity> getBlockEntityType() {
            return HighSpeedBlockEntities.MOTOR_T1;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<HighSpeedMotorTier1BlockEntity> getServerTicker() {
            return HighSpeedMotorTier1BlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block MOTOR_T2 = new MachineBlock<HighSpeedMotorTier2BlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(10).mapColor(net.minecraft.block.MapColor.ORANGE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new HighSpeedMotorTier2BlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<HighSpeedMotorTier2BlockEntity> getBlockEntityType() {
            return HighSpeedBlockEntities.MOTOR_T2;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<HighSpeedMotorTier2BlockEntity> getServerTicker() {
            return HighSpeedMotorTier2BlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block MOTOR_T3 = new MachineBlock<HighSpeedMotorTier3BlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(12).mapColor(net.minecraft.block.MapColor.GOLD)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new HighSpeedMotorTier3BlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<HighSpeedMotorTier3BlockEntity> getBlockEntityType() {
            return HighSpeedBlockEntities.MOTOR_T3;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<HighSpeedMotorTier3BlockEntity> getServerTicker() {
            return HighSpeedMotorTier3BlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block TURBO = new MachineBlock<TurboMotorBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(14).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new TurboMotorBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<TurboMotorBlockEntity> getBlockEntityType() {
            return HighSpeedBlockEntities.TURBO;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<TurboMotorBlockEntity> getServerTicker() {
            return TurboMotorBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block FLYWHEEL = new MachineBlock<FlywheelBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(2).mapColor(net.minecraft.block.MapColor.IRON_GRAY)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new FlywheelBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<FlywheelBlockEntity> getBlockEntityType() {
            return HighSpeedBlockEntities.FLYWHEEL;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<FlywheelBlockEntity> getServerTicker() {
            return FlywheelBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block GEARBOX = new MachineBlock<GearboxBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(3).mapColor(net.minecraft.block.MapColor.STONE_GRAY)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new GearboxBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GearboxBlockEntity> getBlockEntityType() {
            return HighSpeedBlockEntities.GEARBOX;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GearboxBlockEntity> getServerTicker() {
            return GearboxBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block CLUTCH = new MachineBlock<ClutchBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(4).mapColor(net.minecraft.block.MapColor.BLUE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new ClutchBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<ClutchBlockEntity> getBlockEntityType() {
            return HighSpeedBlockEntities.CLUTCH;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<ClutchBlockEntity> getServerTicker() {
            return ClutchBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block GOVERNOR = new MachineBlock<GovernorBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(4).mapColor(net.minecraft.block.MapColor.GREEN)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new GovernorBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GovernorBlockEntity> getBlockEntityType() {
            return HighSpeedBlockEntities.GOVERNOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GovernorBlockEntity> getServerTicker() {
            return GovernorBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block COUPLING = new MachineBlock<CouplingBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(2).mapColor(net.minecraft.block.MapColor.IRON_GRAY)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new CouplingBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<CouplingBlockEntity> getBlockEntityType() {
            return HighSpeedBlockEntities.COUPLING;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<CouplingBlockEntity> getServerTicker() {
            return CouplingBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block TACHOMETER = new MachineBlock<TachometerBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(7).mapColor(net.minecraft.block.MapColor.CYAN)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new TachometerBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<TachometerBlockEntity> getBlockEntityType() {
            return HighSpeedBlockEntities.TACHOMETER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<TachometerBlockEntity> getServerTicker() {
            return TachometerBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block BEARING = new MachineBlock<PrecisionBearingBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(2).mapColor(net.minecraft.block.MapColor.IRON_GRAY)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new PrecisionBearingBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<PrecisionBearingBlockEntity> getBlockEntityType() {
            return HighSpeedBlockEntities.BEARING;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<PrecisionBearingBlockEntity> getServerTicker() {
            return PrecisionBearingBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block ROTOR = new MachineBlock<HighSpeedRotorBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(5).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new HighSpeedRotorBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<HighSpeedRotorBlockEntity> getBlockEntityType() {
            return HighSpeedBlockEntities.ROTOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<HighSpeedRotorBlockEntity> getServerTicker() {
            return HighSpeedRotorBlockEntity::tick;
        }
    };

    public static void register() {
        HighSpeedBlocks.reg("spd_motor_tier1", MOTOR_T1);
        HighSpeedBlocks.reg("spd_motor_tier2", MOTOR_T2);
        HighSpeedBlocks.reg("spd_motor_tier3", MOTOR_T3);
        HighSpeedBlocks.reg("spd_motor_turbo", TURBO);
        HighSpeedBlocks.reg("spd_flywheel", FLYWHEEL);
        HighSpeedBlocks.reg("spd_gearbox", GEARBOX);
        HighSpeedBlocks.reg("spd_clutch", CLUTCH);
        HighSpeedBlocks.reg("spd_governor", GOVERNOR);
        HighSpeedBlocks.reg("spd_coupling", COUPLING);
        HighSpeedBlocks.reg("spd_tachometer", TACHOMETER);
        HighSpeedBlocks.reg("spd_bearing", BEARING);
        HighSpeedBlocks.reg("spd_rotor", ROTOR);
    }

    private static void reg(String id, net.minecraft.block.Block block) {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)block);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private HighSpeedBlocks() {
    }
}


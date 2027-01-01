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
package com.owner.techdemo.p13;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.p13.P13BlockEntities;
import com.owner.techdemo.p13.entity.AltimeterBlockEntity;
import com.owner.techdemo.p13.entity.ConveyorBlockEntity;
import com.owner.techdemo.p13.entity.DroneBlockEntity;
import com.owner.techdemo.p13.entity.GearboxBlockEntity;
import com.owner.techdemo.p13.entity.HeatTorchBlockEntity;
import com.owner.techdemo.p13.entity.RobotBlockEntity;
import com.owner.techdemo.p13.entity.ScreenBlockEntity;
import com.owner.techdemo.p13.entity.SuctionArmBlockEntity;
import com.owner.techdemo.p13.entity.ThermometerBlockEntity;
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

public final class P13Blocks {
    public static final net.minecraft.block.Block HEAT_TORCH = new HeatTorchBlock();
    public static final net.minecraft.block.Block ALTIMETER = new AltimeterBlock();
    public static final net.minecraft.block.Block THERMOMETER = new ThermometerBlock();
    public static final net.minecraft.block.Block DRONE = new DroneBlock();
    public static final net.minecraft.block.Block ROBOT = new RobotBlock();
    public static final net.minecraft.block.Block GEARBOX = new GearboxBlock();
    public static final net.minecraft.block.Block SCREEN = new ScreenBlock();
    public static final net.minecraft.block.Block CONVEYOR = new ConveyorBlock();
    public static final net.minecraft.block.Block SUCTION_ARM = new SuctionArmBlock();
    public static final net.minecraft.block.Block HEAT_CORE = P13Blocks.simple(6.0f, net.minecraft.block.MapColor.ORANGE);
    public static final net.minecraft.block.Block SENSOR_ARRAY = P13Blocks.simple(6.0f, net.minecraft.block.MapColor.LIGHT_BLUE);
    public static final net.minecraft.block.Block SERVO_MOTOR = P13Blocks.simple(7.0f, net.minecraft.block.MapColor.GRAY);

    private static net.minecraft.block.Block simple(float h, net.minecraft.block.MapColor c) {
        return new net.minecraft.block.Block((net.minecraft.block.AbstractBlock.Settings)FabricBlockSettings.create().hardness(h).resistance(h * 2.0f).mapColor(c));
    }

    public static void register() {
        P13Blocks.reg("heat_torch", HEAT_TORCH);
        P13Blocks.reg("altimeter", ALTIMETER);
        P13Blocks.reg("thermometer", THERMOMETER);
        P13Blocks.reg("drone", DRONE);
        P13Blocks.reg("robot", ROBOT);
        P13Blocks.reg("p13_gearbox", GEARBOX);
        P13Blocks.reg("screen", SCREEN);
        P13Blocks.reg("p13_conveyor", CONVEYOR);
        P13Blocks.reg("suction_arm", SUCTION_ARM);
        P13Blocks.reg("heat_core", HEAT_CORE);
        P13Blocks.reg("p13_sensor_array", SENSOR_ARRAY);
        P13Blocks.reg("p13_servo_motor", SERVO_MOTOR);
    }

    private static void reg(String id, net.minecraft.block.Block block) {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)block);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private P13Blocks() {
    }

    public static final class HeatTorchBlock
    extends MachineBlock<HeatTorchBlockEntity> {
        public HeatTorchBlock() {
            super(FabricBlockSettings.create().hardness(2.0f).luminance(15).mapColor(net.minecraft.block.MapColor.ORANGE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new HeatTorchBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<HeatTorchBlockEntity> getBlockEntityType() {
            return P13BlockEntities.HEAT_TORCH;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<HeatTorchBlockEntity> getServerTicker() {
            return HeatTorchBlockEntity::tick;
        }
    }

    public static final class AltimeterBlock
    extends MachineBlock<AltimeterBlockEntity> {
        public AltimeterBlock() {
            super(FabricBlockSettings.create().hardness(3.0f).luminance(4).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new AltimeterBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<AltimeterBlockEntity> getBlockEntityType() {
            return P13BlockEntities.ALTIMETER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<AltimeterBlockEntity> getServerTicker() {
            return AltimeterBlockEntity::tick;
        }
    }

    public static final class ThermometerBlock
    extends MachineBlock<ThermometerBlockEntity> {
        public ThermometerBlock() {
            super(FabricBlockSettings.create().hardness(3.0f).luminance(4).mapColor(net.minecraft.block.MapColor.RED));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new ThermometerBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<ThermometerBlockEntity> getBlockEntityType() {
            return P13BlockEntities.THERMOMETER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<ThermometerBlockEntity> getServerTicker() {
            return ThermometerBlockEntity::tick;
        }
    }

    public static final class DroneBlock
    extends MachineBlock<DroneBlockEntity> {
        public DroneBlock() {
            super(FabricBlockSettings.create().hardness(4.0f).luminance(6).mapColor(net.minecraft.block.MapColor.CYAN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DroneBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DroneBlockEntity> getBlockEntityType() {
            return P13BlockEntities.DRONE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DroneBlockEntity> getServerTicker() {
            return DroneBlockEntity::tick;
        }
    }

    public static final class RobotBlock
    extends MachineBlock<RobotBlockEntity> {
        public RobotBlock() {
            super(FabricBlockSettings.create().hardness(5.0f).luminance(5).mapColor(net.minecraft.block.MapColor.GRAY));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new RobotBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<RobotBlockEntity> getBlockEntityType() {
            return P13BlockEntities.ROBOT;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<RobotBlockEntity> getServerTicker() {
            return RobotBlockEntity::tick;
        }
    }

    public static final class GearboxBlock
    extends MachineBlock<GearboxBlockEntity> {
        public GearboxBlock() {
            super(FabricBlockSettings.create().hardness(6.0f).luminance(3).mapColor(net.minecraft.block.MapColor.IRON_GRAY));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new GearboxBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GearboxBlockEntity> getBlockEntityType() {
            return P13BlockEntities.GEARBOX;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GearboxBlockEntity> getServerTicker() {
            return GearboxBlockEntity::tick;
        }
    }

    public static final class ScreenBlock
    extends MachineBlock<ScreenBlockEntity> {
        public ScreenBlock() {
            super(FabricBlockSettings.create().hardness(3.0f).luminance(8).mapColor(net.minecraft.block.MapColor.BLACK));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new ScreenBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<ScreenBlockEntity> getBlockEntityType() {
            return P13BlockEntities.SCREEN;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<ScreenBlockEntity> getServerTicker() {
            return ScreenBlockEntity::tick;
        }
    }

    public static final class ConveyorBlock
    extends MachineBlock<ConveyorBlockEntity> {
        public ConveyorBlock() {
            super(FabricBlockSettings.create().hardness(4.0f).luminance(3).mapColor(net.minecraft.block.MapColor.GRAY));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new ConveyorBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<ConveyorBlockEntity> getBlockEntityType() {
            return P13BlockEntities.CONVEYOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<ConveyorBlockEntity> getServerTicker() {
            return ConveyorBlockEntity::tick;
        }
    }

    public static final class SuctionArmBlock
    extends MachineBlock<SuctionArmBlockEntity> {
        public SuctionArmBlock() {
            super(FabricBlockSettings.create().hardness(5.0f).luminance(5).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new SuctionArmBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<SuctionArmBlockEntity> getBlockEntityType() {
            return P13BlockEntities.SUCTION_ARM;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<SuctionArmBlockEntity> getServerTicker() {
            return SuctionArmBlockEntity::tick;
        }
    }
}


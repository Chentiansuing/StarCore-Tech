package com.owner.techdemo.p13;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.p13.entity.*;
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

/** Prototype 1 · 新型科技机械 */
public final class P13Blocks {
    public static final Block HEAT_TORCH = new HeatTorchBlock();
    public static final Block ALTIMETER = new AltimeterBlock();
    public static final Block THERMOMETER = new ThermometerBlock();
    public static final Block DRONE = new DroneBlock();
    public static final Block ROBOT = new RobotBlock();
    public static final Block GEARBOX = new GearboxBlock();
    public static final Block SCREEN = new ScreenBlock();
    public static final Block CONVEYOR = new ConveyorBlock();
    public static final Block SUCTION_ARM = new SuctionArmBlock();
    public static final Block HEAT_CORE = simple(6.0F, MapColor.ORANGE);
    public static final Block SENSOR_ARRAY = simple(6.0F, MapColor.LIGHT_BLUE);
    public static final Block SERVO_MOTOR = simple(7.0F, MapColor.GRAY);
    private static Block simple(float h, MapColor c) { return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c)); }
    public static void register() {
        reg("heat_torch", HEAT_TORCH);
        reg("altimeter", ALTIMETER);
        reg("thermometer", THERMOMETER);
        reg("drone", DRONE);
        reg("robot", ROBOT);
        reg("p13_gearbox", GEARBOX);
        reg("screen", SCREEN);
        reg("p13_conveyor", CONVEYOR);
        reg("suction_arm", SUCTION_ARM);
        reg("heat_core", HEAT_CORE);
        reg("p13_sensor_array", SENSOR_ARRAY);
        reg("p13_servo_motor", SERVO_MOTOR);
    }
    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    public static final class HeatTorchBlock extends MachineBlock<HeatTorchBlockEntity> {
        public HeatTorchBlock() { super(FabricBlockSettings.create().hardness(2.0F).luminance(15).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new HeatTorchBlockEntity(p,s); }
        @Override protected BlockEntityType<HeatTorchBlockEntity> getBlockEntityType() { return P13BlockEntities.HEAT_TORCH; }
        @Nullable @Override protected BlockEntityTicker<HeatTorchBlockEntity> getServerTicker() { return HeatTorchBlockEntity::tick; }
    }

    public static final class AltimeterBlock extends MachineBlock<AltimeterBlockEntity> {
        public AltimeterBlock() { super(FabricBlockSettings.create().hardness(3.0F).luminance(4).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AltimeterBlockEntity(p,s); }
        @Override protected BlockEntityType<AltimeterBlockEntity> getBlockEntityType() { return P13BlockEntities.ALTIMETER; }
        @Nullable @Override protected BlockEntityTicker<AltimeterBlockEntity> getServerTicker() { return AltimeterBlockEntity::tick; }
    }

    public static final class ThermometerBlock extends MachineBlock<ThermometerBlockEntity> {
        public ThermometerBlock() { super(FabricBlockSettings.create().hardness(3.0F).luminance(4).mapColor(MapColor.RED)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ThermometerBlockEntity(p,s); }
        @Override protected BlockEntityType<ThermometerBlockEntity> getBlockEntityType() { return P13BlockEntities.THERMOMETER; }
        @Nullable @Override protected BlockEntityTicker<ThermometerBlockEntity> getServerTicker() { return ThermometerBlockEntity::tick; }
    }

    public static final class DroneBlock extends MachineBlock<DroneBlockEntity> {
        public DroneBlock() { super(FabricBlockSettings.create().hardness(4.0F).luminance(6).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DroneBlockEntity(p,s); }
        @Override protected BlockEntityType<DroneBlockEntity> getBlockEntityType() { return P13BlockEntities.DRONE; }
        @Nullable @Override protected BlockEntityTicker<DroneBlockEntity> getServerTicker() { return DroneBlockEntity::tick; }
    }

    public static final class RobotBlock extends MachineBlock<RobotBlockEntity> {
        public RobotBlock() { super(FabricBlockSettings.create().hardness(5.0F).luminance(5).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RobotBlockEntity(p,s); }
        @Override protected BlockEntityType<RobotBlockEntity> getBlockEntityType() { return P13BlockEntities.ROBOT; }
        @Nullable @Override protected BlockEntityTicker<RobotBlockEntity> getServerTicker() { return RobotBlockEntity::tick; }
    }

    public static final class GearboxBlock extends MachineBlock<GearboxBlockEntity> {
        public GearboxBlock() { super(FabricBlockSettings.create().hardness(6.0F).luminance(3).mapColor(MapColor.IRON_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GearboxBlockEntity(p,s); }
        @Override protected BlockEntityType<GearboxBlockEntity> getBlockEntityType() { return P13BlockEntities.GEARBOX; }
        @Nullable @Override protected BlockEntityTicker<GearboxBlockEntity> getServerTicker() { return GearboxBlockEntity::tick; }
    }

    public static final class ScreenBlock extends MachineBlock<ScreenBlockEntity> {
        public ScreenBlock() { super(FabricBlockSettings.create().hardness(3.0F).luminance(8).mapColor(MapColor.BLACK)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ScreenBlockEntity(p,s); }
        @Override protected BlockEntityType<ScreenBlockEntity> getBlockEntityType() { return P13BlockEntities.SCREEN; }
        @Nullable @Override protected BlockEntityTicker<ScreenBlockEntity> getServerTicker() { return ScreenBlockEntity::tick; }
    }

    public static final class ConveyorBlock extends MachineBlock<ConveyorBlockEntity> {
        public ConveyorBlock() { super(FabricBlockSettings.create().hardness(4.0F).luminance(3).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ConveyorBlockEntity(p,s); }
        @Override protected BlockEntityType<ConveyorBlockEntity> getBlockEntityType() { return P13BlockEntities.CONVEYOR; }
        @Nullable @Override protected BlockEntityTicker<ConveyorBlockEntity> getServerTicker() { return ConveyorBlockEntity::tick; }
    }

    public static final class SuctionArmBlock extends MachineBlock<SuctionArmBlockEntity> {
        public SuctionArmBlock() { super(FabricBlockSettings.create().hardness(5.0F).luminance(5).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SuctionArmBlockEntity(p,s); }
        @Override protected BlockEntityType<SuctionArmBlockEntity> getBlockEntityType() { return P13BlockEntities.SUCTION_ARM; }
        @Nullable @Override protected BlockEntityTicker<SuctionArmBlockEntity> getServerTicker() { return SuctionArmBlockEntity::tick; }
    }
    private P13Blocks() {}
}

package com.owner.techdemo.alpha4;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha4.entity.*;
import com.owner.techdemo.block.MachineBlock;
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

/** Alpha 4 方块 - 多方块机器 / 机械臂 / 载具 / 配方机器 */
public final class Alpha4Blocks {

    public static final Block FACTORY_CORE = new FactoryCore();
    public static final Block FACTORY_CASING = simple(5F, MapColor.GRAY);
    public static final Block ROBOTIC_ARM = new RoboticArm();
    public static final Block VEHICLE_CHASSIS = new VehicleChassis();
    public static final Block AUTO_BUILDER = new AutoBuilder();
    public static final Block CRUSHER_MK2 = new Processor("crushing");
    public static final Block REFINERY = new Processor("refining");
    public static final Block ASSEMBLER_MK2 = new Processor("assembling");

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("factory_core", FACTORY_CORE); reg("factory_casing", FACTORY_CASING);
        reg("robotic_arm", ROBOTIC_ARM); reg("vehicle_chassis", VEHICLE_CHASSIS);
        reg("auto_builder", AUTO_BUILDER); reg("crusher_mk2", CRUSHER_MK2);
        reg("refinery", REFINERY); reg("assembler_mk2", ASSEMBLER_MK2);
    }

    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    public static final class FactoryCore extends MachineBlock<FactoryCoreBlockEntity> {
        public FactoryCore() { super(FabricBlockSettings.create().hardness(6F).luminance(10).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new FactoryCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<FactoryCoreBlockEntity> getBlockEntityType() { return Alpha4BlockEntities.FACTORY_CORE; }
        @Nullable @Override protected BlockEntityTicker<FactoryCoreBlockEntity> getServerTicker() { return FactoryCoreBlockEntity::tick; }
    }

    public static final class RoboticArm extends MachineBlock<RoboticArmBlockEntity> {
        public RoboticArm() { super(FabricBlockSettings.create().hardness(4F).mapColor(MapColor.IRON_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RoboticArmBlockEntity(p,s); }
        @Override protected BlockEntityType<RoboticArmBlockEntity> getBlockEntityType() { return Alpha4BlockEntities.ROBOTIC_ARM; }
        @Nullable @Override protected BlockEntityTicker<RoboticArmBlockEntity> getServerTicker() { return RoboticArmBlockEntity::tick; }
    }

    public static final class VehicleChassis extends MachineBlock<VehicleChassisBlockEntity> {
        public VehicleChassis() { super(FabricBlockSettings.create().hardness(5F).mapColor(MapColor.BLACK)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new VehicleChassisBlockEntity(p,s); }
        @Override protected BlockEntityType<VehicleChassisBlockEntity> getBlockEntityType() { return Alpha4BlockEntities.VEHICLE_CHASSIS; }
        @Nullable @Override protected BlockEntityTicker<VehicleChassisBlockEntity> getServerTicker() { return null; }
    }

    public static final class AutoBuilder extends MachineBlock<AutoBuilderBlockEntity> {
        public AutoBuilder() { super(FabricBlockSettings.create().hardness(4F).luminance(4).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AutoBuilderBlockEntity(p,s); }
        @Override protected BlockEntityType<AutoBuilderBlockEntity> getBlockEntityType() { return Alpha4BlockEntities.AUTO_BUILDER; }
        @Nullable @Override protected BlockEntityTicker<AutoBuilderBlockEntity> getServerTicker() { return AutoBuilderBlockEntity::tick; }
    }

    public static final class Processor extends MachineBlock<ProcessorBlockEntity> {
        private final BlockEntityType<ProcessorBlockEntity> type;
        private final String kindStr;
        public Processor(String kind) {
            super(FabricBlockSettings.create().hardness(5F).luminance(6).mapColor(
                    kind.equals("crushing") ? MapColor.STONE_GRAY : kind.equals("refining") ? MapColor.RED : MapColor.CYAN));
            this.kindStr = kind;
            this.type = switch (kind) {
                case "crushing" -> Alpha4BlockEntities.CRUSHER_MK2;
                case "refining" -> Alpha4BlockEntities.REFINERY;
                default -> Alpha4BlockEntities.ASSEMBLER_MK2;
            };
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) {
            return new ProcessorBlockEntity(p, s, kindStr, type);
        }
        @Override protected BlockEntityType<ProcessorBlockEntity> getBlockEntityType() { return type; }
        @Nullable @Override protected BlockEntityTicker<ProcessorBlockEntity> getServerTicker() { return ProcessorBlockEntity::tick; }
    }
}

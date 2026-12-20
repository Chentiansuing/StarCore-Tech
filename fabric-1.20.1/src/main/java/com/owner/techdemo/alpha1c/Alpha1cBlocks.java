package com.owner.techdemo.alpha1c;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha1c.entity.*;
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

/**
 * build157a 太空纪元方块 - 火箭/空间站/深空通信/月球矿/太空载具。
 * 功能方块的 BE 引用只在方法内（运行时），构造器不读 BE 静态字段。
 */
public final class Alpha1cBlocks {

    // 功能方块
    public static final Block ROCKET_PAD = new RocketPad();
    public static final Block OXYGEN_GENERATOR = new OxygenGenerator();
    public static final Block SPACE_STATION_CORE = new SpaceStationCore();
    public static final Block DEEP_SPACE_RADAR = new DeepSpaceRadar();
    public static final Block LUNAR_EXTRACTOR = new LunarExtractor();

    // 火箭系列
    public static final Block ROCKET_BODY = simple(6F, MapColor.WHITE);
    public static final Block ROCKET_FIN = simple(5F, MapColor.RED);
    public static final Block ROCKET_ENGINE = simple(7F, MapColor.GRAY);
    public static final Block ROCKET_NOSE = simple(5F, MapColor.RED);
    public static final Block LAUNCH_TOWER = simple(8F, MapColor.IRON_GRAY);
    public static final Block FUEL_TANK = simple(5F, MapColor.YELLOW);
    public static final Block FUEL_REFINERY = simple(7F, MapColor.ORANGE);

    // 空间站系列
    public static final Block SPACE_STATION_HULL = simple(7F, MapColor.WHITE);
    public static final Block SPACE_STATION_WINDOW = new Block(FabricBlockSettings.create().hardness(3F).luminance(10).mapColor(MapColor.CYAN));
    public static final Block SOLAR_PANEL = simple(4F, MapColor.BLUE);
    public static final Block GRAVITY_GENERATOR = simple(8F, MapColor.PURPLE);
    public static final Block AIRLOCK_DOOR = simple(6F, MapColor.IRON_GRAY);
    public static final Block DOCKING_PORT = simple(7F, MapColor.YELLOW);

    // 深空通信
    public static final Block SATELLITE_DISH = simple(5F, MapColor.LIGHT_GRAY);
    public static final Block SIGNAL_RELAY = simple(5F, MapColor.CYAN);
    public static final Block QUANTUM_ANTENNA = simple(7F, MapColor.PURPLE);
    public static final Block STAR_MAP_TABLE = simple(4F, MapColor.BLUE);

    // 月球矿系列
    public static final Block LUNAR_ORE = simple(5F, MapColor.LIGHT_GRAY);
    public static final Block LUNAR_REGOLITH = simple(3F, MapColor.GRAY);
    public static final Block MOONSTONE_BLOCK = simple(6F, MapColor.LIGHT_BLUE);
    public static final Block LUNAR_IRON_ORE = simple(5F, MapColor.IRON_GRAY);

    // 太空载具与特殊
    public static final Block LUNAR_ROVER = simple(7F, MapColor.WHITE);
    public static final Block CARGO_ROCKET = simple(8F, MapColor.RED);
    public static final Block SPACE_ELEVATOR_BASE = simple(9F, MapColor.IRON_GRAY);
    public static final Block TELEPORT_GATE = new Block(FabricBlockSettings.create().hardness(9F).luminance(15).mapColor(MapColor.PURPLE));
    public static final Block VACUUM_SEALANT = simple(4F, MapColor.CYAN);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("rocket_pad", ROCKET_PAD); reg("oxygen_generator", OXYGEN_GENERATOR);
        reg("space_station_core", SPACE_STATION_CORE); reg("deep_space_radar", DEEP_SPACE_RADAR);
        reg("lunar_extractor", LUNAR_EXTRACTOR);
        reg("rocket_body", ROCKET_BODY); reg("rocket_fin", ROCKET_FIN);
        reg("rocket_engine", ROCKET_ENGINE); reg("rocket_nose", ROCKET_NOSE);
        reg("launch_tower", LAUNCH_TOWER); reg("fuel_tank", FUEL_TANK); reg("fuel_refinery", FUEL_REFINERY);
        reg("space_station_hull", SPACE_STATION_HULL); reg("space_station_window", SPACE_STATION_WINDOW);
        reg("solar_panel", SOLAR_PANEL); reg("gravity_generator_mk2", GRAVITY_GENERATOR);
        reg("airlock_door", AIRLOCK_DOOR); reg("docking_port", DOCKING_PORT);
        reg("satellite_dish", SATELLITE_DISH); reg("signal_relay", SIGNAL_RELAY);
        reg("quantum_antenna", QUANTUM_ANTENNA); reg("star_map_table", STAR_MAP_TABLE);
        reg("lunar_ore", LUNAR_ORE); reg("lunar_regolith", LUNAR_REGOLITH);
        reg("moonstone_block", MOONSTONE_BLOCK); reg("lunar_iron_ore", LUNAR_IRON_ORE);
        reg("lunar_rover", LUNAR_ROVER); reg("cargo_rocket", CARGO_ROCKET);
        reg("space_elevator_base", SPACE_ELEVATOR_BASE); reg("teleport_gate", TELEPORT_GATE);
        reg("vacuum_sealant", VACUUM_SEALANT);
    }

    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    // 功能方块：BE 引用只在方法内
    public static final class RocketPad extends MachineBlock<RocketPadBlockEntity> {
        public RocketPad() { super(FabricBlockSettings.create().hardness(8F).luminance(6).mapColor(MapColor.IRON_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RocketPadBlockEntity(p,s); }
        @Override protected BlockEntityType<RocketPadBlockEntity> getBlockEntityType() { return Alpha1cBlockEntities.ROCKET_PAD; }
        @Nullable @Override protected BlockEntityTicker<RocketPadBlockEntity> getServerTicker() { return RocketPadBlockEntity::tick; }
    }
    public static final class OxygenGenerator extends MachineBlock<OxygenGeneratorBlockEntity> {
        public OxygenGenerator() { super(FabricBlockSettings.create().hardness(6F).luminance(8).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new OxygenGeneratorBlockEntity(p,s); }
        @Override protected BlockEntityType<OxygenGeneratorBlockEntity> getBlockEntityType() { return Alpha1cBlockEntities.OXYGEN_GENERATOR; }
        @Nullable @Override protected BlockEntityTicker<OxygenGeneratorBlockEntity> getServerTicker() { return OxygenGeneratorBlockEntity::tick; }
    }
    public static final class SpaceStationCore extends MachineBlock<SpaceStationCoreBlockEntity> {
        public SpaceStationCore() { super(FabricBlockSettings.create().hardness(9F).luminance(12).mapColor(MapColor.WHITE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SpaceStationCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<SpaceStationCoreBlockEntity> getBlockEntityType() { return Alpha1cBlockEntities.SPACE_STATION_CORE; }
        @Nullable @Override protected BlockEntityTicker<SpaceStationCoreBlockEntity> getServerTicker() { return SpaceStationCoreBlockEntity::tick; }
    }
    public static final class DeepSpaceRadar extends MachineBlock<DeepSpaceRadarBlockEntity> {
        public DeepSpaceRadar() { super(FabricBlockSettings.create().hardness(7F).luminance(4).mapColor(MapColor.LIGHT_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DeepSpaceRadarBlockEntity(p,s); }
        @Override protected BlockEntityType<DeepSpaceRadarBlockEntity> getBlockEntityType() { return Alpha1cBlockEntities.DEEP_SPACE_RADAR; }
        @Nullable @Override protected BlockEntityTicker<DeepSpaceRadarBlockEntity> getServerTicker() { return DeepSpaceRadarBlockEntity::tick; }
    }
    public static final class LunarExtractor extends MachineBlock<LunarExtractorBlockEntity> {
        public LunarExtractor() { super(FabricBlockSettings.create().hardness(7F).luminance(6).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new LunarExtractorBlockEntity(p,s); }
        @Override protected BlockEntityType<LunarExtractorBlockEntity> getBlockEntityType() { return Alpha1cBlockEntities.LUNAR_EXTRACTOR; }
        @Nullable @Override protected BlockEntityTicker<LunarExtractorBlockEntity> getServerTicker() { return LunarExtractorBlockEntity::tick; }
    }
}

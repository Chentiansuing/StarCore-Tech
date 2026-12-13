package com.owner.techdemo.beta2;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.beta2.entity.*;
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

/** Beta 2 方块 - 生态核心 / 增幅处理器 / 维度锚点 / 大量功能方块 */
public final class Beta2Blocks {

    public static final Block ECO_CORE = new EcoCore();
    public static final Block BOOSTED_PROCESSOR = new BoostedProcessor();
    public static final Block DIMENSION_ANCHOR = new DimensionAnchor();

    // 大量新功能方块（量大管饱）
    public static final Block BIO_REACTOR = simple(6F, MapColor.GREEN);
    public static final Block CROP_TENDER = simple(2F, MapColor.GREEN);
    public static final Block AUTO_HARVESTER = simple(3F, MapColor.YELLOW);
    public static final Block IRRIGATION_PUMP = simple(3F, MapColor.BLUE);
    public static final Block FERTILIZER_SYNTH = simple(4F, MapColor.BROWN);
    public static final Block MEAT_SYNTHESIZER = simple(5F, MapColor.RED);
    public static final Block ORE_ENRICHER = simple(7F, MapColor.GOLD);
    public static final Block GEM_CUTTER = simple(6F, MapColor.CYAN);
    public static final Block ALLOY_SMELTER = simple(6F, MapColor.ORANGE);
    public static final Block PART_ASSEMBLER = simple(5F, MapColor.IRON_GRAY);
    public static final Block ROBOT_ARM_ADVANCED = simple(6F, MapColor.LIGHT_BLUE);
    public static final Block CONVEYOR_JUNCTION = simple(2F, MapColor.ORANGE);
    public static final Block ITEM_LASER = simple(4F, MapColor.RED);
    public static final Block ENERGY_LASER = simple(4F, MapColor.CYAN);
    public static final Block SECURITY_TERMINAL = simple(4F, MapColor.BLACK);
    public static final Block REDSTONE_COMPUTER = simple(4F, MapColor.RED);
    public static final Block DATA_SERVER = simple(5F, MapColor.BLUE);
    public static final Block HOLO_DISPLAY = new Block(FabricBlockSettings.create().hardness(1F).luminance(10).mapColor(MapColor.CYAN));
    public static final Block CLIMATE_CONTROLLER = simple(5F, MapColor.LIGHT_BLUE);
    public static final Block LIGHTNING_ROD = simple(6F, MapColor.YELLOW);
    public static final Block RADIATION_SHIELD = simple(8F, MapColor.GRAY);
    public static final Block ANTI_GRAVITY_PLATFORM = simple(5F, MapColor.PURPLE);
    public static final Block PORTAL_RESONATOR = simple(7F, MapColor.PURPLE);
    public static final Block DIMENSION_STABILIZER = simple(8F, MapColor.CYAN);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("eco_core", ECO_CORE); reg("boosted_processor", BOOSTED_PROCESSOR); reg("dimension_anchor", DIMENSION_ANCHOR);
        reg("bio_reactor", BIO_REACTOR); reg("crop_tender", CROP_TENDER); reg("auto_harvester", AUTO_HARVESTER);
        reg("irrigation_pump", IRRIGATION_PUMP); reg("fertilizer_synth", FERTILIZER_SYNTH);
        reg("meat_synthesizer", MEAT_SYNTHESIZER); reg("ore_enricher", ORE_ENRICHER); reg("gem_cutter", GEM_CUTTER);
        reg("alloy_smelter", ALLOY_SMELTER); reg("part_assembler", PART_ASSEMBLER);
        reg("robot_arm_advanced", ROBOT_ARM_ADVANCED); reg("conveyor_junction", CONVEYOR_JUNCTION);
        reg("item_laser", ITEM_LASER); reg("energy_laser", ENERGY_LASER);
        reg("security_terminal", SECURITY_TERMINAL); reg("redstone_computer", REDSTONE_COMPUTER);
        reg("data_server", DATA_SERVER); reg("holo_display", HOLO_DISPLAY);
        reg("climate_controller", CLIMATE_CONTROLLER); reg("lightning_rod", LIGHTNING_ROD);
        reg("radiation_shield", RADIATION_SHIELD); reg("anti_gravity_platform", ANTI_GRAVITY_PLATFORM);
        reg("portal_resonator", PORTAL_RESONATOR); reg("dimension_stabilizer", DIMENSION_STABILIZER);
    }

    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    public static final class EcoCore extends MachineBlock<EcoCoreBlockEntity> {
        public EcoCore() { super(FabricBlockSettings.create().hardness(8F).luminance(15).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new EcoCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<EcoCoreBlockEntity> getBlockEntityType() { return Beta2BlockEntities.ECO_CORE; }
        @Nullable @Override protected BlockEntityTicker<EcoCoreBlockEntity> getServerTicker() { return EcoCoreBlockEntity::tick; }
    }
    public static final class BoostedProcessor extends MachineBlock<BoostedProcessorBlockEntity> {
        public BoostedProcessor() { super(FabricBlockSettings.create().hardness(6F).luminance(10).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new BoostedProcessorBlockEntity(p,s); }
        @Override protected BlockEntityType<BoostedProcessorBlockEntity> getBlockEntityType() { return Beta2BlockEntities.BOOSTED_PROCESSOR; }
        @Nullable @Override protected BlockEntityTicker<BoostedProcessorBlockEntity> getServerTicker() { return BoostedProcessorBlockEntity::tick; }
    }
    public static final class DimensionAnchor extends MachineBlock<DimensionAnchorBlockEntity> {
        public DimensionAnchor() { super(FabricBlockSettings.create().hardness(9F).luminance(12).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DimensionAnchorBlockEntity(p,s); }
        @Override protected BlockEntityType<DimensionAnchorBlockEntity> getBlockEntityType() { return Beta2BlockEntities.DIMENSION_ANCHOR; }
        @Nullable @Override protected BlockEntityTicker<DimensionAnchorBlockEntity> getServerTicker() { return null; }
    }
}

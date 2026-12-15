package com.owner.techdemo.alpha1f;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha1f.entity.*;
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

/** build302a 矿石深加工与化工流水线 - 10 功能块 + 18 化工部件。纯科技。 */
public final class Alpha1fBlocks {

    // 10 功能块
    public static final Block ORE_WASHER = new OreWasher();
    public static final Block ORE_SIFTER = new OreSifter();
    public static final Block ORE_ENRICHER_MK2 = new OreEnricherMk2();
    public static final Block CRYSTALLIZER = new Crystallizer();
    public static final Block SOLUTION_TANK = new SolutionTank();
    public static final Block CHEMICAL_REACTOR = new ChemicalReactor();
    public static final Block DISTILLATION_TOWER = new DistillationTower();
    public static final Block FLUID_MIXER = new FluidMixer();
    public static final Block GAS_LIQUEFIER = new GasLiquefier();
    public static final Block PURIFICATION_COLUMN_ADV = new PurificationColumnAdv();

    // 18 化工部件
    public static final Block PROCESSING_FRAME = simple(6F, MapColor.IRON_GRAY);
    public static final Block REACTION_VESSEL = simple(7F, MapColor.IRON_GRAY);
    public static final Block CATALYST_BED = simple(5F, MapColor.GREEN);
    public static final Block FILTER_MEDIA = simple(3F, MapColor.LIGHT_GRAY);
    public static final Block SLURRY_PIPE = simple(3F, MapColor.BROWN);
    public static final Block BRINE_TANK = simple(5F, MapColor.CYAN);
    public static final Block CRYSTAL_GROWER = new Block(FabricBlockSettings.create().hardness(4F).luminance(8).mapColor(MapColor.LIGHT_BLUE));
    public static final Block ORE_CHUTE = simple(4F, MapColor.GRAY);
    public static final Block CONCENTRATE_BLOCK = simple(5F, MapColor.YELLOW);
    public static final Block CHEMICAL_PIPE_ADV = simple(3F, MapColor.PURPLE);
    public static final Block SEALED_VALVE = simple(4F, MapColor.RED);
    public static final Block PRESSURE_GAUGE_ADV = new Block(FabricBlockSettings.create().hardness(3F).luminance(5).mapColor(MapColor.LIME));
    public static final Block INDUSTRIAL_SIEVE = simple(4F, MapColor.LIGHT_GRAY);
    public static final Block LEACHING_VAT = simple(6F, MapColor.GREEN);
    public static final Block ELECTROLYZER = simple(7F, MapColor.BLUE);
    public static final Block SMELTER_CORE = new Block(FabricBlockSettings.create().hardness(8F).luminance(15).mapColor(MapColor.ORANGE));
    public static final Block SLAG_BLOCK = simple(4F, MapColor.STONE_GRAY);
    public static final Block PURIFIED_INGOT_BLOCK = simple(6F, MapColor.LIGHT_BLUE);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("ore_washer", ORE_WASHER); reg("ore_sifter", ORE_SIFTER);
        reg("ore_enricher_mk2", ORE_ENRICHER_MK2); reg("crystallizer", CRYSTALLIZER);
        reg("solution_tank", SOLUTION_TANK); reg("chemical_reactor", CHEMICAL_REACTOR);
        reg("distillation_tower", DISTILLATION_TOWER); reg("fluid_mixer", FLUID_MIXER);
        reg("gas_liquefier", GAS_LIQUEFIER); reg("purification_column_adv", PURIFICATION_COLUMN_ADV);
        reg("processing_frame", PROCESSING_FRAME); reg("reaction_vessel", REACTION_VESSEL);
        reg("catalyst_bed", CATALYST_BED); reg("filter_media", FILTER_MEDIA);
        reg("slurry_pipe", SLURRY_PIPE); reg("brine_tank", BRINE_TANK);
        reg("crystal_grower", CRYSTAL_GROWER); reg("ore_chute", ORE_CHUTE);
        reg("concentrate_block", CONCENTRATE_BLOCK); reg("chemical_pipe_adv", CHEMICAL_PIPE_ADV);
        reg("sealed_valve", SEALED_VALVE); reg("pressure_gauge_adv", PRESSURE_GAUGE_ADV);
        reg("industrial_sieve", INDUSTRIAL_SIEVE); reg("leaching_vat", LEACHING_VAT);
        reg("electrolyzer", ELECTROLYZER); reg("smelter_core", SMELTER_CORE);
        reg("slag_block", SLAG_BLOCK); reg("purified_ingot_block", PURIFIED_INGOT_BLOCK);
    }

    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    public static final class OreWasher extends MachineBlock<OreWasherBlockEntity> {
        public OreWasher() { super(FabricBlockSettings.create().hardness(5F).luminance(4).mapColor(MapColor.BROWN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new OreWasherBlockEntity(p,s); }
        @Override protected BlockEntityType<OreWasherBlockEntity> getBlockEntityType() { return Alpha1fBlockEntities.ORE_WASHER; }
        @Nullable @Override protected BlockEntityTicker<OreWasherBlockEntity> getServerTicker() { return OreWasherBlockEntity::tick; }
    }
    public static final class OreSifter extends MachineBlock<OreSifterBlockEntity> {
        public OreSifter() { super(FabricBlockSettings.create().hardness(4F).luminance(3).mapColor(MapColor.LIGHT_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new OreSifterBlockEntity(p,s); }
        @Override protected BlockEntityType<OreSifterBlockEntity> getBlockEntityType() { return Alpha1fBlockEntities.ORE_SIFTER; }
        @Nullable @Override protected BlockEntityTicker<OreSifterBlockEntity> getServerTicker() { return OreSifterBlockEntity::tick; }
    }
    public static final class OreEnricherMk2 extends MachineBlock<OreEnricherMk2BlockEntity> {
        public OreEnricherMk2() { super(FabricBlockSettings.create().hardness(6F).luminance(6).mapColor(MapColor.YELLOW)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new OreEnricherMk2BlockEntity(p,s); }
        @Override protected BlockEntityType<OreEnricherMk2BlockEntity> getBlockEntityType() { return Alpha1fBlockEntities.ORE_ENRICHER_MK2; }
        @Nullable @Override protected BlockEntityTicker<OreEnricherMk2BlockEntity> getServerTicker() { return OreEnricherMk2BlockEntity::tick; }
    }
    public static final class Crystallizer extends MachineBlock<CrystallizerBlockEntity> {
        public Crystallizer() { super(FabricBlockSettings.create().hardness(5F).luminance(9).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new CrystallizerBlockEntity(p,s); }
        @Override protected BlockEntityType<CrystallizerBlockEntity> getBlockEntityType() { return Alpha1fBlockEntities.CRYSTALLIZER; }
        @Nullable @Override protected BlockEntityTicker<CrystallizerBlockEntity> getServerTicker() { return CrystallizerBlockEntity::tick; }
    }
    public static final class SolutionTank extends MachineBlock<SolutionTankBlockEntity> {
        public SolutionTank() { super(FabricBlockSettings.create().hardness(5F).luminance(5).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SolutionTankBlockEntity(p,s); }
        @Override protected BlockEntityType<SolutionTankBlockEntity> getBlockEntityType() { return Alpha1fBlockEntities.SOLUTION_TANK; }
        @Nullable @Override protected BlockEntityTicker<SolutionTankBlockEntity> getServerTicker() { return SolutionTankBlockEntity::tick; }
    }
    public static final class ChemicalReactor extends MachineBlock<ChemicalReactorBlockEntity> {
        public ChemicalReactor() { super(FabricBlockSettings.create().hardness(7F).luminance(7).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ChemicalReactorBlockEntity(p,s); }
        @Override protected BlockEntityType<ChemicalReactorBlockEntity> getBlockEntityType() { return Alpha1fBlockEntities.CHEMICAL_REACTOR; }
        @Nullable @Override protected BlockEntityTicker<ChemicalReactorBlockEntity> getServerTicker() { return ChemicalReactorBlockEntity::tick; }
    }
    public static final class DistillationTower extends MachineBlock<DistillationTowerBlockEntity> {
        public DistillationTower() { super(FabricBlockSettings.create().hardness(6F).luminance(5).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DistillationTowerBlockEntity(p,s); }
        @Override protected BlockEntityType<DistillationTowerBlockEntity> getBlockEntityType() { return Alpha1fBlockEntities.DISTILLATION_TOWER; }
        @Nullable @Override protected BlockEntityTicker<DistillationTowerBlockEntity> getServerTicker() { return DistillationTowerBlockEntity::tick; }
    }
    public static final class FluidMixer extends MachineBlock<FluidMixerBlockEntity> {
        public FluidMixer() { super(FabricBlockSettings.create().hardness(5F).luminance(4).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new FluidMixerBlockEntity(p,s); }
        @Override protected BlockEntityType<FluidMixerBlockEntity> getBlockEntityType() { return Alpha1fBlockEntities.FLUID_MIXER; }
        @Nullable @Override protected BlockEntityTicker<FluidMixerBlockEntity> getServerTicker() { return FluidMixerBlockEntity::tick; }
    }
    public static final class GasLiquefier extends MachineBlock<GasLiquefierBlockEntity> {
        public GasLiquefier() { super(FabricBlockSettings.create().hardness(6F).luminance(6).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GasLiquefierBlockEntity(p,s); }
        @Override protected BlockEntityType<GasLiquefierBlockEntity> getBlockEntityType() { return Alpha1fBlockEntities.GAS_LIQUEFIER; }
        @Nullable @Override protected BlockEntityTicker<GasLiquefierBlockEntity> getServerTicker() { return GasLiquefierBlockEntity::tick; }
    }
    public static final class PurificationColumnAdv extends MachineBlock<PurificationColumnAdvBlockEntity> {
        public PurificationColumnAdv() { super(FabricBlockSettings.create().hardness(7F).luminance(8).mapColor(MapColor.WHITE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PurificationColumnAdvBlockEntity(p,s); }
        @Override protected BlockEntityType<PurificationColumnAdvBlockEntity> getBlockEntityType() { return Alpha1fBlockEntities.PURIFICATION_COLUMN_ADV; }
        @Nullable @Override protected BlockEntityTicker<PurificationColumnAdvBlockEntity> getServerTicker() { return PurificationColumnAdvBlockEntity::tick; }
    }
}

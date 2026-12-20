package com.owner.techdemo.alpha2d;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha2d.entity.*;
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

/** Alpha2 build152a 聚变能源与粒子物理 - 10 功能块 + 23 部件。纯科技。 */
public final class Alpha2dBlocks {
    public static final Block TOKAMAK_REACTOR = new TokamakReactorBlock();
    public static final Block PARTICLE_ACCELERATOR = new ParticleAcceleratorBlock();
    public static final Block PARTICLE_COLLIDER = new ParticleColliderBlock();
    public static final Block FUSION_GENERATOR = new FusionGeneratorBlock();
    public static final Block PLASMA_CONTAINMENT = new PlasmaContainmentBlock();
    public static final Block SYNCHROTRON = new SynchrotronBlock();
    public static final Block NEUTRON_BEAM = new NeutronBeamBlock();
    public static final Block ANTIMATTER_CONTAINMENT = new AntimatterContainmentBlock();
    public static final Block MAGNETIC_COIL = new MagneticCoilBlock();
    public static final Block PARTICLE_DETECTOR = new ParticleDetectorBlock();

    // 聚变与粒子部件
    public static final Block FUSION_FUEL_TANK = simple(7.0F, MapColor.ORANGE);
    public static final Block DEUTERIUM_TANK = simple(7.0F, MapColor.CYAN);
    public static final Block TRITIUM_TANK = simple(7.0F, MapColor.LIGHT_BLUE);
    public static final Block VACUUM_CHAMBER = simple(9.0F, MapColor.GRAY);
    public static final Block SUPERCONDUCTING_MAGNET = simple(10.0F, MapColor.BLUE);
    public static final Block ENERGY_EXTRACTOR = simple(8.0F, MapColor.GOLD);
    public static final Block PLASMA_COOLANT_LOOP = simple(6.0F, MapColor.LIGHT_BLUE);
    public static final Block FUSION_RADIATION_SHIELD = simple(13.0F, MapColor.GRAY);
    public static final Block PARTICLE_SOURCE = simple(8.0F, MapColor.MAGENTA);
    public static final Block FOCUSING_LENS = simple(5.0F, MapColor.CYAN);
    public static final Block DEFLECTOR_MAGNET = simple(8.0F, MapColor.BLUE);
    public static final Block BEAM_PIPE = simple(6.0F, MapColor.GRAY);
    public static final Block DETECTOR_ARRAY = simple(7.0F, MapColor.LIGHT_BLUE);
    public static final Block FORCEFIELD_GENERATOR = simple(11.0F, MapColor.PURPLE);
    public static final Block RESONANT_CAVITY = simple(8.0F, MapColor.ORANGE);
    public static final Block RF_CAVITY = simple(8.0F, MapColor.GOLD);
    public static final Block CRYO_PUMP = simple(7.0F, MapColor.CYAN);
    public static final Block FUSION_HEAT_EXCHANGER = simple(9.0F, MapColor.ORANGE);
    public static final Block FUSION_TURBINE = simple(9.0F, MapColor.STONE_GRAY);
    public static final Block VOLTAGE_REGULATOR = simple(6.0F, MapColor.GOLD);
    public static final Block PARTICLE_FILTER = simple(6.0F, MapColor.PURPLE);
    public static final Block DECAY_POOL = simple(8.0F, MapColor.LIME);
    public static final Block ANNIHILATION_CHAMBER = simple(14.0F, MapColor.BLACK);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h * 2).mapColor(c));
    }

    public static void register() {
        reg("tokamak_reactor", TOKAMAK_REACTOR);
        reg("particle_accelerator", PARTICLE_ACCELERATOR);
        reg("particle_collider", PARTICLE_COLLIDER);
        reg("fusion_generator", FUSION_GENERATOR);
        reg("plasma_containment", PLASMA_CONTAINMENT);
        reg("synchrotron", SYNCHROTRON);
        reg("neutron_beam", NEUTRON_BEAM);
        reg("antimatter_containment", ANTIMATTER_CONTAINMENT);
        reg("magnetic_coil", MAGNETIC_COIL);
        reg("particle_detector", PARTICLE_DETECTOR);

        reg("fusion_fuel_tank", FUSION_FUEL_TANK);
        reg("deuterium_tank", DEUTERIUM_TANK);
        reg("tritium_tank", TRITIUM_TANK);
        reg("vacuum_chamber", VACUUM_CHAMBER);
        reg("superconducting_magnet", SUPERCONDUCTING_MAGNET);
        reg("energy_extractor", ENERGY_EXTRACTOR);
        reg("plasma_coolant_loop", PLASMA_COOLANT_LOOP);
        reg("fusion_radiation_shield", FUSION_RADIATION_SHIELD);
        reg("particle_source", PARTICLE_SOURCE);
        reg("focusing_lens", FOCUSING_LENS);
        reg("deflector_magnet", DEFLECTOR_MAGNET);
        reg("beam_pipe", BEAM_PIPE);
        reg("detector_array", DETECTOR_ARRAY);
        reg("forcefield_generator", FORCEFIELD_GENERATOR);
        reg("resonant_cavity", RESONANT_CAVITY);
        reg("rf_cavity", RF_CAVITY);
        reg("cryo_pump", CRYO_PUMP);
        reg("fusion_heat_exchanger", FUSION_HEAT_EXCHANGER);
        reg("fusion_turbine", FUSION_TURBINE);
        reg("voltage_regulator", VOLTAGE_REGULATOR);
        reg("particle_filter", PARTICLE_FILTER);
        reg("decay_pool", DECAY_POOL);
        reg("annihilation_chamber", ANNIHILATION_CHAMBER);
    }
    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    public static final class TokamakReactorBlock extends MachineBlock<TokamakReactorBlockEntity> {
        public TokamakReactorBlock() { super(FabricBlockSettings.create().hardness(12.0F).luminance(15).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new TokamakReactorBlockEntity(pos, state); }
        @Override protected BlockEntityType<TokamakReactorBlockEntity> getBlockEntityType() { return Alpha2dBlockEntities.TOKAMAK_REACTOR; }
        @Nullable @Override protected BlockEntityTicker<TokamakReactorBlockEntity> getServerTicker() { return TokamakReactorBlockEntity::tick; }
    }

    public static final class ParticleAcceleratorBlock extends MachineBlock<ParticleAcceleratorBlockEntity> {
        public ParticleAcceleratorBlock() { super(FabricBlockSettings.create().hardness(10.0F).luminance(12).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new ParticleAcceleratorBlockEntity(pos, state); }
        @Override protected BlockEntityType<ParticleAcceleratorBlockEntity> getBlockEntityType() { return Alpha2dBlockEntities.PARTICLE_ACCELERATOR; }
        @Nullable @Override protected BlockEntityTicker<ParticleAcceleratorBlockEntity> getServerTicker() { return ParticleAcceleratorBlockEntity::tick; }
    }

    public static final class ParticleColliderBlock extends MachineBlock<ParticleColliderBlockEntity> {
        public ParticleColliderBlock() { super(FabricBlockSettings.create().hardness(11.0F).luminance(12).mapColor(MapColor.MAGENTA)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new ParticleColliderBlockEntity(pos, state); }
        @Override protected BlockEntityType<ParticleColliderBlockEntity> getBlockEntityType() { return Alpha2dBlockEntities.PARTICLE_COLLIDER; }
        @Nullable @Override protected BlockEntityTicker<ParticleColliderBlockEntity> getServerTicker() { return ParticleColliderBlockEntity::tick; }
    }

    public static final class FusionGeneratorBlock extends MachineBlock<FusionGeneratorBlockEntity> {
        public FusionGeneratorBlock() { super(FabricBlockSettings.create().hardness(10.0F).luminance(14).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new FusionGeneratorBlockEntity(pos, state); }
        @Override protected BlockEntityType<FusionGeneratorBlockEntity> getBlockEntityType() { return Alpha2dBlockEntities.FUSION_GENERATOR; }
        @Nullable @Override protected BlockEntityTicker<FusionGeneratorBlockEntity> getServerTicker() { return FusionGeneratorBlockEntity::tick; }
    }

    public static final class PlasmaContainmentBlock extends MachineBlock<PlasmaContainmentBlockEntity> {
        public PlasmaContainmentBlock() { super(FabricBlockSettings.create().hardness(11.0F).luminance(13).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new PlasmaContainmentBlockEntity(pos, state); }
        @Override protected BlockEntityType<PlasmaContainmentBlockEntity> getBlockEntityType() { return Alpha2dBlockEntities.PLASMA_CONTAINMENT; }
        @Nullable @Override protected BlockEntityTicker<PlasmaContainmentBlockEntity> getServerTicker() { return PlasmaContainmentBlockEntity::tick; }
    }

    public static final class SynchrotronBlock extends MachineBlock<SynchrotronBlockEntity> {
        public SynchrotronBlock() { super(FabricBlockSettings.create().hardness(10.0F).luminance(12).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new SynchrotronBlockEntity(pos, state); }
        @Override protected BlockEntityType<SynchrotronBlockEntity> getBlockEntityType() { return Alpha2dBlockEntities.SYNCHROTRON; }
        @Nullable @Override protected BlockEntityTicker<SynchrotronBlockEntity> getServerTicker() { return SynchrotronBlockEntity::tick; }
    }

    public static final class NeutronBeamBlock extends MachineBlock<NeutronBeamBlockEntity> {
        public NeutronBeamBlock() { super(FabricBlockSettings.create().hardness(9.0F).luminance(11).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new NeutronBeamBlockEntity(pos, state); }
        @Override protected BlockEntityType<NeutronBeamBlockEntity> getBlockEntityType() { return Alpha2dBlockEntities.NEUTRON_BEAM; }
        @Nullable @Override protected BlockEntityTicker<NeutronBeamBlockEntity> getServerTicker() { return NeutronBeamBlockEntity::tick; }
    }

    public static final class AntimatterContainmentBlock extends MachineBlock<AntimatterContainmentBlockEntity> {
        public AntimatterContainmentBlock() { super(FabricBlockSettings.create().hardness(14.0F).luminance(15).mapColor(MapColor.BLACK)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new AntimatterContainmentBlockEntity(pos, state); }
        @Override protected BlockEntityType<AntimatterContainmentBlockEntity> getBlockEntityType() { return Alpha2dBlockEntities.ANTIMATTER_CONTAINMENT; }
        @Nullable @Override protected BlockEntityTicker<AntimatterContainmentBlockEntity> getServerTicker() { return AntimatterContainmentBlockEntity::tick; }
    }

    public static final class MagneticCoilBlock extends MachineBlock<MagneticCoilBlockEntity> {
        public MagneticCoilBlock() { super(FabricBlockSettings.create().hardness(8.0F).luminance(9).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new MagneticCoilBlockEntity(pos, state); }
        @Override protected BlockEntityType<MagneticCoilBlockEntity> getBlockEntityType() { return Alpha2dBlockEntities.MAGNETIC_COIL; }
        @Nullable @Override protected BlockEntityTicker<MagneticCoilBlockEntity> getServerTicker() { return MagneticCoilBlockEntity::tick; }
    }

    public static final class ParticleDetectorBlock extends MachineBlock<ParticleDetectorBlockEntity> {
        public ParticleDetectorBlock() { super(FabricBlockSettings.create().hardness(9.0F).luminance(10).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new ParticleDetectorBlockEntity(pos, state); }
        @Override protected BlockEntityType<ParticleDetectorBlockEntity> getBlockEntityType() { return Alpha2dBlockEntities.PARTICLE_DETECTOR; }
        @Nullable @Override protected BlockEntityTicker<ParticleDetectorBlockEntity> getServerTicker() { return ParticleDetectorBlockEntity::tick; }
    }
    private Alpha2dBlocks() {}
}

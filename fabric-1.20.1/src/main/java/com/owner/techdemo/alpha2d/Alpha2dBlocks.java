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
package com.owner.techdemo.alpha2d;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha2d.Alpha2dBlockEntities;
import com.owner.techdemo.alpha2d.entity.AntimatterContainmentBlockEntity;
import com.owner.techdemo.alpha2d.entity.FusionGeneratorBlockEntity;
import com.owner.techdemo.alpha2d.entity.MagneticCoilBlockEntity;
import com.owner.techdemo.alpha2d.entity.NeutronBeamBlockEntity;
import com.owner.techdemo.alpha2d.entity.ParticleAcceleratorBlockEntity;
import com.owner.techdemo.alpha2d.entity.ParticleColliderBlockEntity;
import com.owner.techdemo.alpha2d.entity.ParticleDetectorBlockEntity;
import com.owner.techdemo.alpha2d.entity.PlasmaContainmentBlockEntity;
import com.owner.techdemo.alpha2d.entity.SynchrotronBlockEntity;
import com.owner.techdemo.alpha2d.entity.TokamakReactorBlockEntity;
import com.owner.techdemo.block.MachineBlock;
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

public final class Alpha2dBlocks {
    public static final net.minecraft.block.Block TOKAMAK_REACTOR = new TokamakReactorBlock();
    public static final net.minecraft.block.Block PARTICLE_ACCELERATOR = new ParticleAcceleratorBlock();
    public static final net.minecraft.block.Block PARTICLE_COLLIDER = new ParticleColliderBlock();
    public static final net.minecraft.block.Block FUSION_GENERATOR = new FusionGeneratorBlock();
    public static final net.minecraft.block.Block PLASMA_CONTAINMENT = new PlasmaContainmentBlock();
    public static final net.minecraft.block.Block SYNCHROTRON = new SynchrotronBlock();
    public static final net.minecraft.block.Block NEUTRON_BEAM = new NeutronBeamBlock();
    public static final net.minecraft.block.Block ANTIMATTER_CONTAINMENT = new AntimatterContainmentBlock();
    public static final net.minecraft.block.Block MAGNETIC_COIL = new MagneticCoilBlock();
    public static final net.minecraft.block.Block PARTICLE_DETECTOR = new ParticleDetectorBlock();
    public static final net.minecraft.block.Block FUSION_FUEL_TANK = Alpha2dBlocks.simple(7.0f, net.minecraft.block.MapColor.ORANGE);
    public static final net.minecraft.block.Block DEUTERIUM_TANK = Alpha2dBlocks.simple(7.0f, net.minecraft.block.MapColor.CYAN);
    public static final net.minecraft.block.Block TRITIUM_TANK = Alpha2dBlocks.simple(7.0f, net.minecraft.block.MapColor.LIGHT_BLUE);
    public static final net.minecraft.block.Block VACUUM_CHAMBER = Alpha2dBlocks.simple(9.0f, net.minecraft.block.MapColor.GRAY);
    public static final net.minecraft.block.Block SUPERCONDUCTING_MAGNET = Alpha2dBlocks.simple(10.0f, net.minecraft.block.MapColor.BLUE);
    public static final net.minecraft.block.Block ENERGY_EXTRACTOR = Alpha2dBlocks.simple(8.0f, net.minecraft.block.MapColor.GOLD);
    public static final net.minecraft.block.Block PLASMA_COOLANT_LOOP = Alpha2dBlocks.simple(6.0f, net.minecraft.block.MapColor.LIGHT_BLUE);
    public static final net.minecraft.block.Block FUSION_RADIATION_SHIELD = Alpha2dBlocks.simple(13.0f, net.minecraft.block.MapColor.GRAY);
    public static final net.minecraft.block.Block PARTICLE_SOURCE = Alpha2dBlocks.simple(8.0f, net.minecraft.block.MapColor.MAGENTA);
    public static final net.minecraft.block.Block FOCUSING_LENS = Alpha2dBlocks.simple(5.0f, net.minecraft.block.MapColor.CYAN);
    public static final net.minecraft.block.Block DEFLECTOR_MAGNET = Alpha2dBlocks.simple(8.0f, net.minecraft.block.MapColor.BLUE);
    public static final net.minecraft.block.Block BEAM_PIPE = Alpha2dBlocks.simple(6.0f, net.minecraft.block.MapColor.GRAY);
    public static final net.minecraft.block.Block DETECTOR_ARRAY = Alpha2dBlocks.simple(7.0f, net.minecraft.block.MapColor.LIGHT_BLUE);
    public static final net.minecraft.block.Block FORCEFIELD_GENERATOR = Alpha2dBlocks.simple(11.0f, net.minecraft.block.MapColor.PURPLE);
    public static final net.minecraft.block.Block RESONANT_CAVITY = Alpha2dBlocks.simple(8.0f, net.minecraft.block.MapColor.ORANGE);
    public static final net.minecraft.block.Block RF_CAVITY = Alpha2dBlocks.simple(8.0f, net.minecraft.block.MapColor.GOLD);
    public static final net.minecraft.block.Block CRYO_PUMP = Alpha2dBlocks.simple(7.0f, net.minecraft.block.MapColor.CYAN);
    public static final net.minecraft.block.Block FUSION_HEAT_EXCHANGER = Alpha2dBlocks.simple(9.0f, net.minecraft.block.MapColor.ORANGE);
    public static final net.minecraft.block.Block FUSION_TURBINE = Alpha2dBlocks.simple(9.0f, net.minecraft.block.MapColor.STONE_GRAY);
    public static final net.minecraft.block.Block VOLTAGE_REGULATOR = Alpha2dBlocks.simple(6.0f, net.minecraft.block.MapColor.GOLD);
    public static final net.minecraft.block.Block PARTICLE_FILTER = Alpha2dBlocks.simple(6.0f, net.minecraft.block.MapColor.PURPLE);
    public static final net.minecraft.block.Block DECAY_POOL = Alpha2dBlocks.simple(8.0f, net.minecraft.block.MapColor.LIME);
    public static final net.minecraft.block.Block ANNIHILATION_CHAMBER = Alpha2dBlocks.simple(14.0f, net.minecraft.block.MapColor.BLACK);

    private static net.minecraft.block.Block simple(float h, net.minecraft.block.MapColor c) {
        return new net.minecraft.block.Block((net.minecraft.block.AbstractBlock.Settings)FabricBlockSettings.create().hardness(h).resistance(h * 2.0f).mapColor(c));
    }

    public static void register() {
        Alpha2dBlocks.reg("tokamak_reactor", TOKAMAK_REACTOR);
        Alpha2dBlocks.reg("particle_accelerator", PARTICLE_ACCELERATOR);
        Alpha2dBlocks.reg("particle_collider", PARTICLE_COLLIDER);
        Alpha2dBlocks.reg("fusion_generator", FUSION_GENERATOR);
        Alpha2dBlocks.reg("plasma_containment", PLASMA_CONTAINMENT);
        Alpha2dBlocks.reg("synchrotron", SYNCHROTRON);
        Alpha2dBlocks.reg("neutron_beam", NEUTRON_BEAM);
        Alpha2dBlocks.reg("antimatter_containment", ANTIMATTER_CONTAINMENT);
        Alpha2dBlocks.reg("magnetic_coil", MAGNETIC_COIL);
        Alpha2dBlocks.reg("particle_detector", PARTICLE_DETECTOR);
        Alpha2dBlocks.reg("fusion_fuel_tank", FUSION_FUEL_TANK);
        Alpha2dBlocks.reg("deuterium_tank", DEUTERIUM_TANK);
        Alpha2dBlocks.reg("tritium_tank", TRITIUM_TANK);
        Alpha2dBlocks.reg("vacuum_chamber", VACUUM_CHAMBER);
        Alpha2dBlocks.reg("superconducting_magnet", SUPERCONDUCTING_MAGNET);
        Alpha2dBlocks.reg("energy_extractor", ENERGY_EXTRACTOR);
        Alpha2dBlocks.reg("plasma_coolant_loop", PLASMA_COOLANT_LOOP);
        Alpha2dBlocks.reg("fusion_radiation_shield", FUSION_RADIATION_SHIELD);
        Alpha2dBlocks.reg("particle_source", PARTICLE_SOURCE);
        Alpha2dBlocks.reg("focusing_lens", FOCUSING_LENS);
        Alpha2dBlocks.reg("deflector_magnet", DEFLECTOR_MAGNET);
        Alpha2dBlocks.reg("beam_pipe", BEAM_PIPE);
        Alpha2dBlocks.reg("detector_array", DETECTOR_ARRAY);
        Alpha2dBlocks.reg("forcefield_generator", FORCEFIELD_GENERATOR);
        Alpha2dBlocks.reg("resonant_cavity", RESONANT_CAVITY);
        Alpha2dBlocks.reg("rf_cavity", RF_CAVITY);
        Alpha2dBlocks.reg("cryo_pump", CRYO_PUMP);
        Alpha2dBlocks.reg("fusion_heat_exchanger", FUSION_HEAT_EXCHANGER);
        Alpha2dBlocks.reg("fusion_turbine", FUSION_TURBINE);
        Alpha2dBlocks.reg("voltage_regulator", VOLTAGE_REGULATOR);
        Alpha2dBlocks.reg("particle_filter", PARTICLE_FILTER);
        Alpha2dBlocks.reg("decay_pool", DECAY_POOL);
        Alpha2dBlocks.reg("annihilation_chamber", ANNIHILATION_CHAMBER);
    }

    private static void reg(String id, net.minecraft.block.Block block) {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)block);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private Alpha2dBlocks() {
    }

    public static final class TokamakReactorBlock
    extends MachineBlock<TokamakReactorBlockEntity> {
        public TokamakReactorBlock() {
            super(FabricBlockSettings.create().hardness(12.0f).luminance(15).mapColor(net.minecraft.block.MapColor.CYAN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
            return new TokamakReactorBlockEntity(pos, state);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<TokamakReactorBlockEntity> getBlockEntityType() {
            return Alpha2dBlockEntities.TOKAMAK_REACTOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<TokamakReactorBlockEntity> getServerTicker() {
            return TokamakReactorBlockEntity::tick;
        }
    }

    public static final class ParticleAcceleratorBlock
    extends MachineBlock<ParticleAcceleratorBlockEntity> {
        public ParticleAcceleratorBlock() {
            super(FabricBlockSettings.create().hardness(10.0f).luminance(12).mapColor(net.minecraft.block.MapColor.BLUE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
            return new ParticleAcceleratorBlockEntity(pos, state);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<ParticleAcceleratorBlockEntity> getBlockEntityType() {
            return Alpha2dBlockEntities.PARTICLE_ACCELERATOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<ParticleAcceleratorBlockEntity> getServerTicker() {
            return ParticleAcceleratorBlockEntity::tick;
        }
    }

    public static final class ParticleColliderBlock
    extends MachineBlock<ParticleColliderBlockEntity> {
        public ParticleColliderBlock() {
            super(FabricBlockSettings.create().hardness(11.0f).luminance(12).mapColor(net.minecraft.block.MapColor.MAGENTA));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
            return new ParticleColliderBlockEntity(pos, state);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<ParticleColliderBlockEntity> getBlockEntityType() {
            return Alpha2dBlockEntities.PARTICLE_COLLIDER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<ParticleColliderBlockEntity> getServerTicker() {
            return ParticleColliderBlockEntity::tick;
        }
    }

    public static final class FusionGeneratorBlock
    extends MachineBlock<FusionGeneratorBlockEntity> {
        public FusionGeneratorBlock() {
            super(FabricBlockSettings.create().hardness(10.0f).luminance(14).mapColor(net.minecraft.block.MapColor.ORANGE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
            return new FusionGeneratorBlockEntity(pos, state);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<FusionGeneratorBlockEntity> getBlockEntityType() {
            return Alpha2dBlockEntities.FUSION_GENERATOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<FusionGeneratorBlockEntity> getServerTicker() {
            return FusionGeneratorBlockEntity::tick;
        }
    }

    public static final class PlasmaContainmentBlock
    extends MachineBlock<PlasmaContainmentBlockEntity> {
        public PlasmaContainmentBlock() {
            super(FabricBlockSettings.create().hardness(11.0f).luminance(13).mapColor(net.minecraft.block.MapColor.PURPLE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
            return new PlasmaContainmentBlockEntity(pos, state);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<PlasmaContainmentBlockEntity> getBlockEntityType() {
            return Alpha2dBlockEntities.PLASMA_CONTAINMENT;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<PlasmaContainmentBlockEntity> getServerTicker() {
            return PlasmaContainmentBlockEntity::tick;
        }
    }

    public static final class SynchrotronBlock
    extends MachineBlock<SynchrotronBlockEntity> {
        public SynchrotronBlock() {
            super(FabricBlockSettings.create().hardness(10.0f).luminance(12).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
            return new SynchrotronBlockEntity(pos, state);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<SynchrotronBlockEntity> getBlockEntityType() {
            return Alpha2dBlockEntities.SYNCHROTRON;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<SynchrotronBlockEntity> getServerTicker() {
            return SynchrotronBlockEntity::tick;
        }
    }

    public static final class NeutronBeamBlock
    extends MachineBlock<NeutronBeamBlockEntity> {
        public NeutronBeamBlock() {
            super(FabricBlockSettings.create().hardness(9.0f).luminance(11).mapColor(net.minecraft.block.MapColor.GRAY));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
            return new NeutronBeamBlockEntity(pos, state);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<NeutronBeamBlockEntity> getBlockEntityType() {
            return Alpha2dBlockEntities.NEUTRON_BEAM;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<NeutronBeamBlockEntity> getServerTicker() {
            return NeutronBeamBlockEntity::tick;
        }
    }

    public static final class AntimatterContainmentBlock
    extends MachineBlock<AntimatterContainmentBlockEntity> {
        public AntimatterContainmentBlock() {
            super(FabricBlockSettings.create().hardness(14.0f).luminance(15).mapColor(net.minecraft.block.MapColor.BLACK));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
            return new AntimatterContainmentBlockEntity(pos, state);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<AntimatterContainmentBlockEntity> getBlockEntityType() {
            return Alpha2dBlockEntities.ANTIMATTER_CONTAINMENT;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<AntimatterContainmentBlockEntity> getServerTicker() {
            return AntimatterContainmentBlockEntity::tick;
        }
    }

    public static final class MagneticCoilBlock
    extends MachineBlock<MagneticCoilBlockEntity> {
        public MagneticCoilBlock() {
            super(FabricBlockSettings.create().hardness(8.0f).luminance(9).mapColor(net.minecraft.block.MapColor.GOLD));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
            return new MagneticCoilBlockEntity(pos, state);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<MagneticCoilBlockEntity> getBlockEntityType() {
            return Alpha2dBlockEntities.MAGNETIC_COIL;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<MagneticCoilBlockEntity> getServerTicker() {
            return MagneticCoilBlockEntity::tick;
        }
    }

    public static final class ParticleDetectorBlock
    extends MachineBlock<ParticleDetectorBlockEntity> {
        public ParticleDetectorBlock() {
            super(FabricBlockSettings.create().hardness(9.0f).luminance(10).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
            return new ParticleDetectorBlockEntity(pos, state);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<ParticleDetectorBlockEntity> getBlockEntityType() {
            return Alpha2dBlockEntities.PARTICLE_DETECTOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<ParticleDetectorBlockEntity> getServerTicker() {
            return ParticleDetectorBlockEntity::tick;
        }
    }
}


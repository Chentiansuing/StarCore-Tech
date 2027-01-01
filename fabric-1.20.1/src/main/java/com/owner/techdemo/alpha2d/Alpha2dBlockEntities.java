/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.registry.Registry
 *  net.minecraft.block.entity.BlockEntityType
 *  net.minecraft.block.entity.BlockEntityType.Builder
 *  net.minecraft.util.Identifier
 *  net.minecraft.registry.Registries
 */
package com.owner.techdemo.alpha2d;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha2d.Alpha2dBlocks;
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
import net.minecraft.block.Block;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public final class Alpha2dBlockEntities {
    public static final net.minecraft.block.entity.BlockEntityType<TokamakReactorBlockEntity> TOKAMAK_REACTOR = net.minecraft.block.entity.BlockEntityType.Builder.create(TokamakReactorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha2dBlocks.TOKAMAK_REACTOR}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<ParticleAcceleratorBlockEntity> PARTICLE_ACCELERATOR = net.minecraft.block.entity.BlockEntityType.Builder.create(ParticleAcceleratorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha2dBlocks.PARTICLE_ACCELERATOR}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<ParticleColliderBlockEntity> PARTICLE_COLLIDER = net.minecraft.block.entity.BlockEntityType.Builder.create(ParticleColliderBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha2dBlocks.PARTICLE_COLLIDER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<FusionGeneratorBlockEntity> FUSION_GENERATOR = net.minecraft.block.entity.BlockEntityType.Builder.create(FusionGeneratorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha2dBlocks.FUSION_GENERATOR}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<PlasmaContainmentBlockEntity> PLASMA_CONTAINMENT = net.minecraft.block.entity.BlockEntityType.Builder.create(PlasmaContainmentBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha2dBlocks.PLASMA_CONTAINMENT}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<SynchrotronBlockEntity> SYNCHROTRON = net.minecraft.block.entity.BlockEntityType.Builder.create(SynchrotronBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha2dBlocks.SYNCHROTRON}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<NeutronBeamBlockEntity> NEUTRON_BEAM = net.minecraft.block.entity.BlockEntityType.Builder.create(NeutronBeamBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha2dBlocks.NEUTRON_BEAM}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<AntimatterContainmentBlockEntity> ANTIMATTER_CONTAINMENT = net.minecraft.block.entity.BlockEntityType.Builder.create(AntimatterContainmentBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha2dBlocks.ANTIMATTER_CONTAINMENT}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<MagneticCoilBlockEntity> MAGNETIC_COIL = net.minecraft.block.entity.BlockEntityType.Builder.create(MagneticCoilBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha2dBlocks.MAGNETIC_COIL}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<ParticleDetectorBlockEntity> PARTICLE_DETECTOR = net.minecraft.block.entity.BlockEntityType.Builder.create(ParticleDetectorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha2dBlocks.PARTICLE_DETECTOR}).build(null);

    public static void register() {
        Alpha2dBlockEntities.reg("tokamak_reactor", TOKAMAK_REACTOR);
        Alpha2dBlockEntities.reg("particle_accelerator", PARTICLE_ACCELERATOR);
        Alpha2dBlockEntities.reg("particle_collider", PARTICLE_COLLIDER);
        Alpha2dBlockEntities.reg("fusion_generator", FUSION_GENERATOR);
        Alpha2dBlockEntities.reg("plasma_containment", PLASMA_CONTAINMENT);
        Alpha2dBlockEntities.reg("synchrotron", SYNCHROTRON);
        Alpha2dBlockEntities.reg("neutron_beam", NEUTRON_BEAM);
        Alpha2dBlockEntities.reg("antimatter_containment", ANTIMATTER_CONTAINMENT);
        Alpha2dBlockEntities.reg("magnetic_coil", MAGNETIC_COIL);
        Alpha2dBlockEntities.reg("particle_detector", PARTICLE_DETECTOR);
    }

    private static void reg(String id, net.minecraft.block.entity.BlockEntityType<?> type) {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id(id), type);
    }

    private Alpha2dBlockEntities() {
    }
}


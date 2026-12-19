package com.owner.techdemo.alpha2d;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha2d.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Alpha2 build152a 聚变与粒子方块实体注册 */
public final class Alpha2dBlockEntities {
    public static final BlockEntityType<TokamakReactorBlockEntity> TOKAMAK_REACTOR =
            BlockEntityType.Builder.create(TokamakReactorBlockEntity::new, Alpha2dBlocks.TOKAMAK_REACTOR).build(null);
    public static final BlockEntityType<ParticleAcceleratorBlockEntity> PARTICLE_ACCELERATOR =
            BlockEntityType.Builder.create(ParticleAcceleratorBlockEntity::new, Alpha2dBlocks.PARTICLE_ACCELERATOR).build(null);
    public static final BlockEntityType<ParticleColliderBlockEntity> PARTICLE_COLLIDER =
            BlockEntityType.Builder.create(ParticleColliderBlockEntity::new, Alpha2dBlocks.PARTICLE_COLLIDER).build(null);
    public static final BlockEntityType<FusionGeneratorBlockEntity> FUSION_GENERATOR =
            BlockEntityType.Builder.create(FusionGeneratorBlockEntity::new, Alpha2dBlocks.FUSION_GENERATOR).build(null);
    public static final BlockEntityType<PlasmaContainmentBlockEntity> PLASMA_CONTAINMENT =
            BlockEntityType.Builder.create(PlasmaContainmentBlockEntity::new, Alpha2dBlocks.PLASMA_CONTAINMENT).build(null);
    public static final BlockEntityType<SynchrotronBlockEntity> SYNCHROTRON =
            BlockEntityType.Builder.create(SynchrotronBlockEntity::new, Alpha2dBlocks.SYNCHROTRON).build(null);
    public static final BlockEntityType<NeutronBeamBlockEntity> NEUTRON_BEAM =
            BlockEntityType.Builder.create(NeutronBeamBlockEntity::new, Alpha2dBlocks.NEUTRON_BEAM).build(null);
    public static final BlockEntityType<AntimatterContainmentBlockEntity> ANTIMATTER_CONTAINMENT =
            BlockEntityType.Builder.create(AntimatterContainmentBlockEntity::new, Alpha2dBlocks.ANTIMATTER_CONTAINMENT).build(null);
    public static final BlockEntityType<MagneticCoilBlockEntity> MAGNETIC_COIL =
            BlockEntityType.Builder.create(MagneticCoilBlockEntity::new, Alpha2dBlocks.MAGNETIC_COIL).build(null);
    public static final BlockEntityType<ParticleDetectorBlockEntity> PARTICLE_DETECTOR =
            BlockEntityType.Builder.create(ParticleDetectorBlockEntity::new, Alpha2dBlocks.PARTICLE_DETECTOR).build(null);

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
    }
    private static void reg(String id, BlockEntityType<?> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }
    private Alpha2dBlockEntities() {}
}

package com.owner.techdemo.alpha1f;

import com.owner.techdemo.alpha1f.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** build302a 化工方块实体注册 */
public final class Alpha1fBlockEntities {
    public static final BlockEntityType<OreWasherBlockEntity> ORE_WASHER =
            BlockEntityType.Builder.create(OreWasherBlockEntity::new, Alpha1fBlocks.ORE_WASHER).build(null);
    public static final BlockEntityType<OreSifterBlockEntity> ORE_SIFTER =
            BlockEntityType.Builder.create(OreSifterBlockEntity::new, Alpha1fBlocks.ORE_SIFTER).build(null);
    public static final BlockEntityType<OreEnricherMk2BlockEntity> ORE_ENRICHER_MK2 =
            BlockEntityType.Builder.create(OreEnricherMk2BlockEntity::new, Alpha1fBlocks.ORE_ENRICHER_MK2).build(null);
    public static final BlockEntityType<CrystallizerBlockEntity> CRYSTALLIZER =
            BlockEntityType.Builder.create(CrystallizerBlockEntity::new, Alpha1fBlocks.CRYSTALLIZER).build(null);
    public static final BlockEntityType<SolutionTankBlockEntity> SOLUTION_TANK =
            BlockEntityType.Builder.create(SolutionTankBlockEntity::new, Alpha1fBlocks.SOLUTION_TANK).build(null);
    public static final BlockEntityType<ChemicalReactorBlockEntity> CHEMICAL_REACTOR =
            BlockEntityType.Builder.create(ChemicalReactorBlockEntity::new, Alpha1fBlocks.CHEMICAL_REACTOR).build(null);
    public static final BlockEntityType<DistillationTowerBlockEntity> DISTILLATION_TOWER =
            BlockEntityType.Builder.create(DistillationTowerBlockEntity::new, Alpha1fBlocks.DISTILLATION_TOWER).build(null);
    public static final BlockEntityType<FluidMixerBlockEntity> FLUID_MIXER =
            BlockEntityType.Builder.create(FluidMixerBlockEntity::new, Alpha1fBlocks.FLUID_MIXER).build(null);
    public static final BlockEntityType<GasLiquefierBlockEntity> GAS_LIQUEFIER =
            BlockEntityType.Builder.create(GasLiquefierBlockEntity::new, Alpha1fBlocks.GAS_LIQUEFIER).build(null);
    public static final BlockEntityType<PurificationColumnAdvBlockEntity> PURIFICATION_COLUMN_ADV =
            BlockEntityType.Builder.create(PurificationColumnAdvBlockEntity::new, Alpha1fBlocks.PURIFICATION_COLUMN_ADV).build(null);

    public static void register() {
        reg("ore_washer", ORE_WASHER); reg("ore_sifter", ORE_SIFTER);
        reg("ore_enricher_mk2", ORE_ENRICHER_MK2); reg("crystallizer", CRYSTALLIZER);
        reg("solution_tank", SOLUTION_TANK); reg("chemical_reactor", CHEMICAL_REACTOR);
        reg("distillation_tower", DISTILLATION_TOWER); reg("fluid_mixer", FLUID_MIXER);
        reg("gas_liquefier", GAS_LIQUEFIER); reg("purification_column_adv", PURIFICATION_COLUMN_ADV);
    }
    private static void reg(String id, BlockEntityType<?> t) { Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t); }
    private Alpha1fBlockEntities() {}
}

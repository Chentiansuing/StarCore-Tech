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
package com.owner.techdemo.alpha1f;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha1f.Alpha1fBlocks;
import com.owner.techdemo.alpha1f.entity.ChemicalReactorBlockEntity;
import com.owner.techdemo.alpha1f.entity.CrystallizerBlockEntity;
import com.owner.techdemo.alpha1f.entity.DistillationTowerBlockEntity;
import com.owner.techdemo.alpha1f.entity.FluidMixerBlockEntity;
import com.owner.techdemo.alpha1f.entity.GasLiquefierBlockEntity;
import com.owner.techdemo.alpha1f.entity.OreEnricherMk2BlockEntity;
import com.owner.techdemo.alpha1f.entity.OreSifterBlockEntity;
import com.owner.techdemo.alpha1f.entity.OreWasherBlockEntity;
import com.owner.techdemo.alpha1f.entity.PurificationColumnAdvBlockEntity;
import com.owner.techdemo.alpha1f.entity.SolutionTankBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public final class Alpha1fBlockEntities {
    public static final net.minecraft.block.entity.BlockEntityType<OreWasherBlockEntity> ORE_WASHER = net.minecraft.block.entity.BlockEntityType.Builder.create(OreWasherBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha1fBlocks.ORE_WASHER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<OreSifterBlockEntity> ORE_SIFTER = net.minecraft.block.entity.BlockEntityType.Builder.create(OreSifterBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha1fBlocks.ORE_SIFTER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<OreEnricherMk2BlockEntity> ORE_ENRICHER_MK2 = net.minecraft.block.entity.BlockEntityType.Builder.create(OreEnricherMk2BlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha1fBlocks.ORE_ENRICHER_MK2}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<CrystallizerBlockEntity> CRYSTALLIZER = net.minecraft.block.entity.BlockEntityType.Builder.create(CrystallizerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha1fBlocks.CRYSTALLIZER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<SolutionTankBlockEntity> SOLUTION_TANK = net.minecraft.block.entity.BlockEntityType.Builder.create(SolutionTankBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha1fBlocks.SOLUTION_TANK}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<ChemicalReactorBlockEntity> CHEMICAL_REACTOR = net.minecraft.block.entity.BlockEntityType.Builder.create(ChemicalReactorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha1fBlocks.CHEMICAL_REACTOR}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<DistillationTowerBlockEntity> DISTILLATION_TOWER = net.minecraft.block.entity.BlockEntityType.Builder.create(DistillationTowerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha1fBlocks.DISTILLATION_TOWER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<FluidMixerBlockEntity> FLUID_MIXER = net.minecraft.block.entity.BlockEntityType.Builder.create(FluidMixerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha1fBlocks.FLUID_MIXER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GasLiquefierBlockEntity> GAS_LIQUEFIER = net.minecraft.block.entity.BlockEntityType.Builder.create(GasLiquefierBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha1fBlocks.GAS_LIQUEFIER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<PurificationColumnAdvBlockEntity> PURIFICATION_COLUMN_ADV = net.minecraft.block.entity.BlockEntityType.Builder.create(PurificationColumnAdvBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Alpha1fBlocks.PURIFICATION_COLUMN_ADV}).build(null);

    public static void register() {
        Alpha1fBlockEntities.reg("ore_washer", ORE_WASHER);
        Alpha1fBlockEntities.reg("ore_sifter", ORE_SIFTER);
        Alpha1fBlockEntities.reg("ore_enricher_mk2", ORE_ENRICHER_MK2);
        Alpha1fBlockEntities.reg("crystallizer", CRYSTALLIZER);
        Alpha1fBlockEntities.reg("solution_tank", SOLUTION_TANK);
        Alpha1fBlockEntities.reg("chemical_reactor", CHEMICAL_REACTOR);
        Alpha1fBlockEntities.reg("distillation_tower", DISTILLATION_TOWER);
        Alpha1fBlockEntities.reg("fluid_mixer", FLUID_MIXER);
        Alpha1fBlockEntities.reg("gas_liquefier", GAS_LIQUEFIER);
        Alpha1fBlockEntities.reg("purification_column_adv", PURIFICATION_COLUMN_ADV);
    }

    private static void reg(String id, net.minecraft.block.entity.BlockEntityType<?> t) {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id(id), t);
    }

    private Alpha1fBlockEntities() {
    }
}


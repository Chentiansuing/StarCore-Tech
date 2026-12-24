package com.owner.techdemo.thermal301a;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.thermal301a.entity.ArcFurnaceBlockEntity;
import com.owner.techdemo.thermal301a.entity.ChemicalReactorBlockEntity;
import com.owner.techdemo.thermal301a.entity.DistillationTowerBlockEntity;
import com.owner.techdemo.thermal301a.entity.HeatExchangerBlockEntity;
import com.owner.techdemo.thermal301a.entity.HeatReservoirBlockEntity;
import com.owner.techdemo.thermal301a.entity.HeatValveBlockEntity;
import com.owner.techdemo.thermal301a.entity.InductionFurnaceBlockEntity;
import com.owner.techdemo.thermal301a.entity.PyrometerBlockEntity;
import com.owner.techdemo.thermal301a.entity.QuenchFurnaceBlockEntity;
import com.owner.techdemo.thermal301a.entity.RefineryBlockEntity;
import com.owner.techdemo.thermal301a.entity.ThermoelectricBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 build 301a — 热工系统方块实体类型（导热管无实体）。 */
public final class Thermal301aBlockEntities {
    public static final BlockEntityType<HeatValveBlockEntity> HEAT_VALVE = BlockEntityType.Builder
            .create(HeatValveBlockEntity::new, Thermal301aBlocks.HEAT_VALVE).build(null);
    public static final BlockEntityType<HeatReservoirBlockEntity> HEAT_RESERVOIR = BlockEntityType.Builder
            .create(HeatReservoirBlockEntity::new, Thermal301aBlocks.HEAT_RESERVOIR).build(null);
    public static final BlockEntityType<PyrometerBlockEntity> PYROMETER = BlockEntityType.Builder
            .create(PyrometerBlockEntity::new, Thermal301aBlocks.PYROMETER).build(null);
    public static final BlockEntityType<ArcFurnaceBlockEntity> ARC_FURNACE = BlockEntityType.Builder
            .create(ArcFurnaceBlockEntity::new, Thermal301aBlocks.ARC_FURNACE).build(null);
    public static final BlockEntityType<InductionFurnaceBlockEntity> INDUCTION_FURNACE = BlockEntityType.Builder
            .create(InductionFurnaceBlockEntity::new, Thermal301aBlocks.INDUCTION_FURNACE).build(null);
    public static final BlockEntityType<HeatExchangerBlockEntity> HEAT_EXCHANGER = BlockEntityType.Builder
            .create(HeatExchangerBlockEntity::new, Thermal301aBlocks.HEAT_EXCHANGER).build(null);
    public static final BlockEntityType<ThermoelectricBlockEntity> THERMOELECTRIC = BlockEntityType.Builder
            .create(ThermoelectricBlockEntity::new, Thermal301aBlocks.THERMOELECTRIC).build(null);
    public static final BlockEntityType<QuenchFurnaceBlockEntity> QUENCH_FURNACE = BlockEntityType.Builder
            .create(QuenchFurnaceBlockEntity::new, Thermal301aBlocks.QUENCH_FURNACE).build(null);
    public static final BlockEntityType<RefineryBlockEntity> REFINERY = BlockEntityType.Builder
            .create(RefineryBlockEntity::new, Thermal301aBlocks.REFINERY).build(null);
    public static final BlockEntityType<ChemicalReactorBlockEntity> CHEMICAL_REACTOR = BlockEntityType.Builder
            .create(ChemicalReactorBlockEntity::new, Thermal301aBlocks.CHEMICAL_REACTOR).build(null);
    public static final BlockEntityType<DistillationTowerBlockEntity> DISTILLATION_TOWER = BlockEntityType.Builder
            .create(DistillationTowerBlockEntity::new, Thermal301aBlocks.DISTILLATION_TOWER).build(null);

    public static void register() {
        reg("t301a_heat_valve", HEAT_VALVE);
        reg("t301a_heat_reservoir", HEAT_RESERVOIR);
        reg("t301a_pyrometer", PYROMETER);
        reg("t301a_arc_furnace", ARC_FURNACE);
        reg("t301a_induction_furnace", INDUCTION_FURNACE);
        reg("t301a_heat_exchanger", HEAT_EXCHANGER);
        reg("t301a_thermoelectric", THERMOELECTRIC);
        reg("t301a_quench_furnace", QUENCH_FURNACE);
        reg("t301a_refinery", REFINERY);
        reg("t301a_chemical_reactor", CHEMICAL_REACTOR);
        reg("t301a_distillation_tower", DISTILLATION_TOWER);
    }

    private static void reg(String id, BlockEntityType<?> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private Thermal301aBlockEntities() {}
}

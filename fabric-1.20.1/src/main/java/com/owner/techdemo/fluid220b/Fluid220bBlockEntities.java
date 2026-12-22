package com.owner.techdemo.fluid220b;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.fluid220b.entity.BoilerBlockEntity;
import com.owner.techdemo.fluid220b.entity.CondenserBlockEntity;
import com.owner.techdemo.fluid220b.entity.CoolerBlockEntity;
import com.owner.techdemo.fluid220b.entity.DispenserBlockEntity;
import com.owner.techdemo.fluid220b.entity.FilterBlockEntity;
import com.owner.techdemo.fluid220b.entity.GaugeBlockEntity;
import com.owner.techdemo.fluid220b.entity.MixerBlockEntity;
import com.owner.techdemo.fluid220b.entity.PumpBlockEntity;
import com.owner.techdemo.fluid220b.entity.TankBlockEntity;
import com.owner.techdemo.fluid220b.entity.TurbineBlockEntity;
import com.owner.techdemo.fluid220b.entity.ValveBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 build 220b — 流体系统方块实体类型（11 台设备；管道无实体）。 */
public final class Fluid220bBlockEntities {
    public static final BlockEntityType<TankBlockEntity> TANK = BlockEntityType.Builder
            .create(TankBlockEntity::new, Fluid220bBlocks.TANK).build(null);
    public static final BlockEntityType<ValveBlockEntity> VALVE = BlockEntityType.Builder
            .create(ValveBlockEntity::new, Fluid220bBlocks.VALVE).build(null);
    public static final BlockEntityType<PumpBlockEntity> PUMP = BlockEntityType.Builder
            .create(PumpBlockEntity::new, Fluid220bBlocks.PUMP).build(null);
    public static final BlockEntityType<GaugeBlockEntity> GAUGE = BlockEntityType.Builder
            .create(GaugeBlockEntity::new, Fluid220bBlocks.GAUGE).build(null);
    public static final BlockEntityType<FilterBlockEntity> FILTER = BlockEntityType.Builder
            .create(FilterBlockEntity::new, Fluid220bBlocks.FILTER).build(null);
    public static final BlockEntityType<BoilerBlockEntity> BOILER = BlockEntityType.Builder
            .create(BoilerBlockEntity::new, Fluid220bBlocks.BOILER).build(null);
    public static final BlockEntityType<TurbineBlockEntity> TURBINE = BlockEntityType.Builder
            .create(TurbineBlockEntity::new, Fluid220bBlocks.TURBINE).build(null);
    public static final BlockEntityType<CondenserBlockEntity> CONDENSER = BlockEntityType.Builder
            .create(CondenserBlockEntity::new, Fluid220bBlocks.CONDENSER).build(null);
    public static final BlockEntityType<MixerBlockEntity> MIXER = BlockEntityType.Builder
            .create(MixerBlockEntity::new, Fluid220bBlocks.MIXER).build(null);
    public static final BlockEntityType<CoolerBlockEntity> COOLER = BlockEntityType.Builder
            .create(CoolerBlockEntity::new, Fluid220bBlocks.COOLER).build(null);
    public static final BlockEntityType<DispenserBlockEntity> DISPENSER = BlockEntityType.Builder
            .create(DispenserBlockEntity::new, Fluid220bBlocks.DISPENSER).build(null);

    public static void register() {
        reg("f220b_tank", TANK);
        reg("f220b_valve", VALVE);
        reg("f220b_pump", PUMP);
        reg("f220b_gauge", GAUGE);
        reg("f220b_filter", FILTER);
        reg("f220b_boiler", BOILER);
        reg("f220b_turbine", TURBINE);
        reg("f220b_condenser", CONDENSER);
        reg("f220b_mixer", MIXER);
        reg("f220b_cooler", COOLER);
        reg("f220b_dispenser", DISPENSER);
    }

    private static void reg(String id, BlockEntityType<?> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private Fluid220bBlockEntities() {}
}

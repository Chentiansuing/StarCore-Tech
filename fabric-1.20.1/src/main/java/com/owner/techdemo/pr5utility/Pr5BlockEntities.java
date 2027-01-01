package com.owner.techdemo.pr5utility;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.pr5utility.entity.Pr5WorkBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Prerelease 5 — 60 工位共用一类 BlockEntityType。 */
public final class Pr5BlockEntities {

    public static final BlockEntityType<Pr5WorkBlockEntity> WORK =
            BlockEntityType.Builder.create(
                    (p, s) -> new Pr5WorkBlockEntity(p, s, Pr5Blocks.kindOf(s.getBlock())),
                    Pr5Blocks.REACTOR,
                    Pr5Blocks.JACKET_REACTOR,
                    Pr5Blocks.DISTILLATION,
                    Pr5Blocks.FRACTIONATOR,
                    Pr5Blocks.ABSORBER,
                    Pr5Blocks.STRIPPER,
                    Pr5Blocks.HEAT_EXCHANGER,
                    Pr5Blocks.PLATE_EXCHANGER,
                    Pr5Blocks.COOLER,
                    Pr5Blocks.CONDENSER,
                    Pr5Blocks.REBOILER,
                    Pr5Blocks.CENTRIFUGAL_PUMP,
                    Pr5Blocks.DIAPHRAGM_PUMP,
                    Pr5Blocks.COMPRESSOR,
                    Pr5Blocks.BLOWER,
                    Pr5Blocks.STORAGE_TANK,
                    Pr5Blocks.PRESSURE_TANK,
                    Pr5Blocks.COOLING_TOWER,
                    Pr5Blocks.DOSING_PUMP,
                    Pr5Blocks.LAB_ANALYZER,
                    Pr5Blocks.ASRS_RACK,
                    Pr5Blocks.STACK_CRANE,
                    Pr5Blocks.PALLET_INFEED,
                    Pr5Blocks.PALLET_OUTFEED,
                    Pr5Blocks.PALLETIZER,
                    Pr5Blocks.WRAPPER,
                    Pr5Blocks.SORTER,
                    Pr5Blocks.WEIGHER,
                    Pr5Blocks.BARCODE_SCANNER,
                    Pr5Blocks.RFID_GATE,
                    Pr5Blocks.AGV_DOCK,
                    Pr5Blocks.AGV_STATION,
                    Pr5Blocks.CONVEYOR_MERGE,
                    Pr5Blocks.CONVEYOR_DIVERT,
                    Pr5Blocks.VERTICAL_LIFT,
                    Pr5Blocks.TURNTABLE,
                    Pr5Blocks.LABEL_PRINTER,
                    Pr5Blocks.PICK_LIGHT,
                    Pr5Blocks.CONTAINER,
                    Pr5Blocks.DOCK_LEVELER,
                    Pr5Blocks.STEPUP_TRANSFORMER,
                    Pr5Blocks.STEPDOWN_TRANSFORMER,
                    Pr5Blocks.SWITCHGEAR,
                    Pr5Blocks.BREAKER,
                    Pr5Blocks.RELAY_PANEL,
                    Pr5Blocks.BUSBAR,
                    Pr5Blocks.CAPACITOR_BANK,
                    Pr5Blocks.PF_METER,
                    Pr5Blocks.POWER_ANALYZER,
                    Pr5Blocks.DIESEL_GEN,
                    Pr5Blocks.GAS_TURBINE,
                    Pr5Blocks.HEAT_RECOVERY,
                    Pr5Blocks.CHILLER,
                    Pr5Blocks.PUMP_STATION,
                    Pr5Blocks.SUBSTATION,
                    Pr5Blocks.UPS,
                    Pr5Blocks.LOAD_BANK,
                    Pr5Blocks.GROUNDING,
                    Pr5Blocks.SURGE_ARRESTOR,
                    Pr5Blocks.SMART_METER)
                    .build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pr5_work"), WORK);
    }

    private Pr5BlockEntities() {}
}

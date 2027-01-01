package com.owner.techdemo.pr6chem;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.pr6chem.entity.Pr6WorkBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Prerelease 6 — 32 工位共用一类 BlockEntityType。 */
public final class Pr6BlockEntities {

    public static final BlockEntityType<Pr6WorkBlockEntity> WORK =
            BlockEntityType.Builder.create(
                    (p, s) -> new Pr6WorkBlockEntity(p, s, Pr6Blocks.kindOf(s.getBlock())),
                    Pr6Blocks.ORE_SCREEN,
                    Pr6Blocks.VIB_SCREEN,
                    Pr6Blocks.TROMMEL,
                    Pr6Blocks.DRIVEN_CRUSHING_WHEEL,
                    Pr6Blocks.BRINE_DISSOLVER,
                    Pr6Blocks.BRINE_SATURATOR,
                    Pr6Blocks.BRINE_FILTER,
                    Pr6Blocks.BRINE_EVAPORATOR,
                    Pr6Blocks.SALT_CENTRIFUGE,
                    Pr6Blocks.SALT_DRYER,
                    Pr6Blocks.SALT_GRADING,
                    Pr6Blocks.SALT_SILO,
                    Pr6Blocks.CHEM_REACTOR,
                    Pr6Blocks.TITRATION_BENCH,
                    Pr6Blocks.PH_METER,
                    Pr6Blocks.ELECTROLYZER,
                    Pr6Blocks.GAS_GENERATOR,
                    Pr6Blocks.GAS_HOLDER,
                    Pr6Blocks.CRYSTALLIZER,
                    Pr6Blocks.DISTILLER,
                    Pr6Blocks.PERIODIC_TABLE,
                    Pr6Blocks.CHEM_ANALYZER,
                    Pr6Blocks.INDUSTRIAL_PRINTER,
                    Pr6Blocks.REPORT_ARCHIVER,
                    Pr6Blocks.MAIL_ALERT,
                    Pr6Blocks.SSAA_QUEUE_TERMINAL,
                    Pr6Blocks.SSAA_TEMPLATE_BENCH,
                    Pr6Blocks.BULK_REPORT_MACHINE,
                    Pr6Blocks.TODO_BOARD,
                    Pr6Blocks.LABEL_PRESS,
                    Pr6Blocks.BLUEPRINT_PLOTTER,
                    Pr6Blocks.CHEM_SAFETY_SHOWER)
                    .build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pr6_work"), WORK);
    }

    private Pr6BlockEntities() {}
}

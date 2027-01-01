package com.owner.techdemo.pr3kinetics;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.pr3kinetics.entity.Pr3WorkBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Prerelease 3 — 52 个实用机械工位共用一类 BlockEntityType。 */
public final class Pr3BlockEntities {

    public static final BlockEntityType<Pr3WorkBlockEntity> WORK =
            BlockEntityType.Builder.create(
                    (p, s) -> new Pr3WorkBlockEntity(p, s, Pr3Blocks.kindOf(s.getBlock())),
                    Pr3Blocks.ZIPLINE,
                    Pr3Blocks.ZIPLINE_ANCHOR,
                    Pr3Blocks.PULLEY_FIXED,
                    Pr3Blocks.PULLEY_MOVABLE,
                    Pr3Blocks.CRUSHING_WHEEL,
                    Pr3Blocks.DISPLAY,
                    Pr3Blocks.LOADING_FUNNEL,
                    Pr3Blocks.BRUSH,
                    Pr3Blocks.PRESS,
                    Pr3Blocks.WORKSHOP_MANAGER,
                    Pr3Blocks.ELEVATOR_CAR,
                    Pr3Blocks.ELEVATOR_RAIL,
                    Pr3Blocks.ELEVATOR_DRIVE,
                    Pr3Blocks.ELEVATOR_COUNTERWEIGHT,
                    Pr3Blocks.ELEVATOR_CALL_PANEL,
                    Pr3Blocks.ELEVATOR_DOOR,
                    Pr3Blocks.HOOK,
                    Pr3Blocks.ROPE,
                    Pr3Blocks.DOORBELL_INTERCOM,
                    Pr3Blocks.SOUND_SENSOR,
                    Pr3Blocks.PEEPHOLE,
                    Pr3Blocks.ROPE_WINCH,
                    Pr3Blocks.ROPE_COIL,
                    Pr3Blocks.COUNTERWEIGHT_BLOCK,
                    Pr3Blocks.PULLEY_BLOCK,
                    Pr3Blocks.CRANE_HOOK,
                    Pr3Blocks.BELT_FUNNEL,
                    Pr3Blocks.DRAWER,
                    Pr3Blocks.TOOL_RACK,
                    Pr3Blocks.BLUEPRINT_BOARD,
                    Pr3Blocks.MECHANICAL_ARM,
                    Pr3Blocks.FOLDING_LADDER,
                    Pr3Blocks.INSPECTION_GAUGE,
                    Pr3Blocks.TACHOMETER,
                    Pr3Blocks.PRESSURE_GAUGE,
                    Pr3Blocks.LOAD_CELL,
                    Pr3Blocks.PULL_SWITCH,
                    Pr3Blocks.SWITCH_BOX,
                    Pr3Blocks.INDICATOR_LAMP,
                    Pr3Blocks.WARNING_BEACON,
                    Pr3Blocks.AIR_HORN,
                    Pr3Blocks.EXHAUST_FAN,
                    Pr3Blocks.SHOP_VACUUM,
                    Pr3Blocks.ITEM_SORTER,
                    Pr3Blocks.MECHANICAL_COUNTER,
                    Pr3Blocks.AUTO_DOOR,
                    Pr3Blocks.SAFETY_GATE,
                    Pr3Blocks.FLOOR_SCALE,
                    Pr3Blocks.WORKBENCH_LAMP,
                    Pr3Blocks.CONVEYOR_ROLLER,
                    Pr3Blocks.CHUTE,
                    Pr3Blocks.ROPE_LADDER)
                    .build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pr3_work"), WORK);
    }

    private Pr3BlockEntities() {}
}

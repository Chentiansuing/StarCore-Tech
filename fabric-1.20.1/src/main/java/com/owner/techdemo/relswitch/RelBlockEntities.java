package com.owner.techdemo.relswitch;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.relswitch.entity.RelWorkBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 正式版 — 36 个交互开关工位共用一类 BlockEntityType。 */
public final class RelBlockEntities {

    public static final BlockEntityType<RelWorkBlockEntity> WORK =
            BlockEntityType.Builder.create(
                    (p, s) -> new RelWorkBlockEntity(p, s, RelBlocks.kindOf(s.getBlock())),
                    RelBlocks.KNIFE_SWITCH,
                    RelBlocks.DROPOUT_FUSE,
                    RelBlocks.LOAD_SWITCH,
                    RelBlocks.ISOLATOR,
                    RelBlocks.EARTHING_SWITCH,
                    RelBlocks.EMERGENCY_STOP,
                    RelBlocks.ROTARY_SELECTOR,
                    RelBlocks.PUSH_BUTTON,
                    RelBlocks.TOGGLE_LEVER,
                    RelBlocks.STACK_LIGHT,
                    RelBlocks.ALARM_BUZZER,
                    RelBlocks.RELAY_SOCKET,
                    RelBlocks.CURRENT_TRANSFORMER,
                    RelBlocks.VOLTAGE_TRANSFORMER,
                    RelBlocks.POWER_LOGGER,
                    RelBlocks.SWITCHGEAR_DRAWER,
                    RelBlocks.BUSBAR_LINK,
                    RelBlocks.CABLE_TERMINATION,
                    RelBlocks.EX_PROOF_SWITCH,
                    RelBlocks.REMOTE_SWITCH,
                    RelBlocks.INTERLOCK_SWITCH,
                    RelBlocks.LIMIT_SWITCH,
                    RelBlocks.PHOTOELECTRIC_SWITCH,
                    RelBlocks.FLOAT_SWITCH,
                    RelBlocks.PRESSURE_SWITCH,
                    RelBlocks.THERMOSTAT_SWITCH,
                    RelBlocks.FLOW_SWITCH,
                    RelBlocks.LEVEL_GAUGE,
                    RelBlocks.HORN_STROBE,
                    RelBlocks.SAFETY_RELAY,
                    RelBlocks.TIMER_RELAY,
                    RelBlocks.PHASE_RELAY,
                    RelBlocks.PHASE_LOSS,
                    RelBlocks.RCD_BREAKER,
                    RelBlocks.SURGE_BOX,
                    RelBlocks.PANEL_PLATE)
                    .build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("rel_work"), WORK);
    }

    private RelBlockEntities() {}
}

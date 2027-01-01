#!/usr/bin/env python3
"""1.3 正式版 — 生成 36 个拉闸器/开关保护方块与 BlockEntityType。"""
import re
from pathlib import Path

ROOT = Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44/fabric-1.20.1/src/main/java/com/owner/techdemo/relswitch")

# (id, FIELD, hardness, MapColor, luminance, group)
D = [
    ("rel_knife_switch", "KNIFE_SWITCH", 5, "GRAY", 4, 0),
    ("rel_dropout_fuse", "DROPOUT_FUSE", 4, "WHITE", 2, 0),
    ("rel_load_switch", "LOAD_SWITCH", 6, "LIGHT_GRAY", 4, 0),
    ("rel_isolator", "ISOLATOR", 6, "GRAY", 2, 0),
    ("rel_earthing_switch", "EARTHING_SWITCH", 5, "GREEN", 4, 0),
    ("rel_emergency_stop", "EMERGENCY_STOP", 4, "RED", 12, 0),
    ("rel_rotary_selector", "ROTARY_SELECTOR", 3, "YELLOW", 6, 0),
    ("rel_push_button", "PUSH_BUTTON", 3, "LIGHT_GRAY", 6, 0),
    ("rel_toggle_lever", "TOGGLE_LEVER", 3, "GRAY", 4, 0),
    ("rel_stack_light", "STACK_LIGHT", 3, "LIME", 14, 1),
    ("rel_alarm_buzzer", "ALARM_BUZZER", 3, "RED", 10, 1),
    ("rel_relay_socket", "RELAY_SOCKET", 4, "BLUE", 4, 1),
    ("rel_ct", "CT", 4, "ORANGE", 2, 1),
    ("rel_vt", "VT", 4, "ORANGE", 2, 1),
    ("rel_power_logger", "POWER_LOGGER", 4, "CYAN", 8, 1),
    ("rel_switchgear_drawer", "SWITCHGEAR_DRAWER", 6, "GRAY", 4, 1),
    ("rel_busbar_link", "BUSBAR_LINK", 5, "ORANGE", 2, 1),
    ("rel_cable_termination", "CABLE_TERMINATION", 4, "BLACK", 2, 1),
    ("rel_ex_proof_switch", "EX_PROOF_SWITCH", 7, "YELLOW", 6, 0),
    ("rel_remote_switch", "REMOTE_SWITCH", 4, "CYAN", 8, 0),
    ("rel_interlock_switch", "INTERLOCK_SWITCH", 4, "RED", 6, 2),
    ("rel_limit_switch", "LIMIT_SWITCH", 3, "YELLOW", 4, 2),
    ("rel_photoelectric_switch", "PHOTOELECTRIC_SWITCH", 3, "CYAN", 8, 2),
    ("rel_float_switch", "FLOAT_SWITCH", 3, "BLUE", 4, 2),
    ("rel_pressure_switch", "PRESSURE_SWITCH", 4, "LIGHT_GRAY", 4, 2),
    ("rel_thermostat_switch", "THERMOSTAT_SWITCH", 3, "RED", 6, 2),
    ("rel_flow_switch", "FLOW_SWITCH", 4, "CYAN", 4, 2),
    ("rel_level_gauge", "LEVEL_GAUGE", 3, "LIME", 6, 2),
    ("rel_horn_strobe", "HORN_STROBE", 3, "RED", 14, 1),
    ("rel_safety_relay", "SAFETY_RELAY", 4, "RED", 6, 1),
    ("rel_timer_relay", "TIMER_RELAY", 4, "YELLOW", 6, 1),
    ("rel_phase_relay", "PHASE_RELAY", 4, "BLUE", 6, 1),
    ("rel_phase_loss", "PHASE_LOSS", 4, "ORANGE", 6, 1),
    ("rel_rcd_breaker", "RCD_BREAKER", 5, "WHITE", 6, 0),
    ("rel_surge_box", "SURGE_BOX", 5, "GREEN", 4, 1),
    ("rel_panel_plate", "PANEL_PLATE", 3, "GOLD", 2, 1),
]
assert len(D) == 36

fields = "\n".join(f"    public static final Block {f} = work({h}.0F, MapColor.{mc}, {li});" for _, f, h, mc, li, _ in D)
regs = "\n".join(f"        reg(\"{bid}\", {f}, {i});" for i, (bid, f, h, mc, li, g) in enumerate(D))

src = f'''package com.owner.techdemo.relswitch;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.relswitch.entity.RelWorkBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** 1.3 正式版 — 36 个高交互拉闸器 / 开关 / 保护继电器方块。 */
public final class RelBlocks {{

    public static final EnumProperty<RelState> STATE = EnumProperty.of("rel_state", RelState.class);
    public static final IntProperty MODE = IntProperty.of("rel_mode", 0, 3);
    public static final Map<Block, Integer> KINDS = new HashMap<>();

{fields}

    private static Block work(float hardness, MapColor color, int light) {{
        return new WorkBlock(FabricBlockSettings.create()
                .hardness(hardness).resistance(hardness * 2.0F).mapColor(color).luminance(light));
    }}

    public static void register() {{
{regs}
    }}

    private static void reg(String id, Block b, int kind) {{
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(b, new Item.Settings()));
        KINDS.put(b, kind);
    }}

    public static boolean isRel(Block b) {{ return KINDS.containsKey(b); }}
    public static int kindOf(Block b) {{ return KINDS.getOrDefault(b, -1); }}
    public static boolean isRelMains(Block b) {{ return KINDS.containsKey(b) && kindOf(b) < 20; }}
    public static boolean isRelFluid(Block b) {{
        int k = kindOf(b);
        return k == 23 || k == 26 || k == 27;
    }}
    public static boolean isRelThermal(Block b) {{
        int k = kindOf(b);
        return k == 25 || k == 30 || k == 0 || k == 2;
    }}

    public static final class WorkBlock extends Block implements BlockEntityProvider {{
        public WorkBlock(FabricBlockSettings settings) {{
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState()
                    .with(STATE, RelState.OPEN).with(MODE, 0));
        }}

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {{
            builder.add(STATE, MODE);
        }}

        @Override
        public int getLuminance(BlockState state) {{
            return switch (state.get(STATE)) {{
                case OPEN, LOCKED -> 0;
                case TRIPPED -> 6;
                case CLOSED, TEST -> 10;
            }};
        }}

        @Override
        public boolean emitsRedstonePower(BlockState state) {{
            return state.get(STATE) == RelState.CLOSED || state.get(STATE) == RelState.TEST;
        }}

        @Override
        public int getWeakRedstonePower(BlockState state, BlockView view, BlockPos pos, net.minecraft.util.math.Direction dir) {{
            return state.get(STATE) == RelState.CLOSED ? 15
                    : state.get(STATE) == RelState.TEST ? Math.max(1, state.get(MODE) * 4) : 0;
        }}

        @Nullable @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {{
            return new RelWorkBlockEntity(pos, state, RelBlocks.kindOf(state.getBlock()));
        }}

        @Nullable @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {{
            return world.isClient ? null : (w, p, s, be) -> {{
                if (be instanceof RelWorkBlockEntity m) m.tick(w, p);
            }};
        }}
    }}

    private RelBlocks() {{}}
}}
'''
(ROOT / "RelBlocks.java").write_text(src, encoding="utf-8")
fields_found = re.findall(r"public static final Block (\w+) = work\(", src)
assert len(fields_found) == 36
be_src = '''package com.owner.techdemo.relswitch;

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
                    ''' + ",\n                    ".join("RelBlocks." + f for f in fields_found) + ''')
                    .build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("rel_work"), WORK);
    }

    private RelBlockEntities() {}
}
'''
(ROOT / "RelBlockEntities.java").write_text(be_src, encoding="utf-8")
print("generated RelBlocks (36) + RelBlockEntities")

#!/usr/bin/env python3
"""1.3 Prerelease 5 — 生成 60 方块注册类与 BlockEntityType 类。"""
import re
from pathlib import Path

ROOT = Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44/fabric-1.20.1/src/main/java/com/owner/techdemo/pr5utility")

# (id, FIELD, hardness, MapColor, luminance, group)
# group 0=化工单元 1=仓储物流 2=输配电与动力
D = [
    # 化工单元 20
    ("pr5c_reactor", "REACTOR", 6, "GRAY", 4, 0),
    ("pr5c_jacket_reactor", "JACKET_REACTOR", 6, "LIGHT_GRAY", 4, 0),
    ("pr5c_distillation", "DISTILLATION", 7, "CYAN", 4, 0),
    ("pr5c_fractionator", "FRACTIONATOR", 7, "BLUE", 4, 0),
    ("pr5c_absorber", "ABSORBER", 6, "GREEN", 2, 0),
    ("pr5c_stripper", "STRIPPER", 6, "LIME", 2, 0),
    ("pr5c_heat_exchanger", "HEAT_EXCHANGER", 5, "ORANGE", 4, 0),
    ("pr5c_plate_exchanger", "PLATE_EXCHANGER", 5, "LIGHT_GRAY", 2, 0),
    ("pr5c_cooler", "COOLER", 4, "CYAN", 2, 0),
    ("pr5c_condenser", "CONDENSER", 5, "BLUE", 4, 0),
    ("pr5c_reboiler", "REBOILER", 5, "RED", 8, 0),
    ("pr5c_centrifugal_pump", "CENTRIFUGAL_PUMP", 4, "GRAY", 2, 0),
    ("pr5c_diaphragm_pump", "DIAPHRAGM_PUMP", 4, "GREEN", 2, 0),
    ("pr5c_compressor", "COMPRESSOR", 6, "GRAY", 4, 0),
    ("pr5c_blower", "BLOWER", 5, "LIGHT_GRAY", 2, 0),
    ("pr5c_storage_tank", "STORAGE_TANK", 5, "WHITE", 0, 0),
    ("pr5c_pressure_tank", "PRESSURE_TANK", 6, "RED", 0, 0),
    ("pr5c_cooling_tower", "COOLING_TOWER", 6, "LIGHT_GRAY", 0, 0),
    ("pr5c_dosing_pump", "DOSING_PUMP", 3, "YELLOW", 4, 0),
    ("pr5c_lab_analyzer", "LAB_ANALYZER", 3, "CYAN", 8, 0),
    # 仓储物流 20
    ("pr5w_asrs_rack", "ASRS_RACK", 5, "BLUE", 0, 1),
    ("pr5w_stack_crane", "STACK_CRANE", 6, "YELLOW", 4, 1),
    ("pr5w_pallet_infeed", "PALLET_INFEED", 4, "ORANGE", 4, 1),
    ("pr5w_pallet_outfeed", "PALLET_OUTFEED", 4, "LIME", 4, 1),
    ("pr5w_palletizer", "PALLETIZER", 5, "GRAY", 4, 1),
    ("pr5w_wrapper", "WRAPPER", 4, "CYAN", 4, 1),
    ("pr5w_sorter", "SORTER", 5, "BLUE", 4, 1),
    ("pr5w_weigher", "WEIGHER", 4, "LIGHT_GRAY", 4, 1),
    ("pr5w_barcode_scanner", "BARCODE_SCANNER", 3, "RED", 6, 1),
    ("pr5w_rfid_gate", "RFID_GATE", 3, "CYAN", 6, 1),
    ("pr5w_agv_dock", "AGV_DOCK", 4, "YELLOW", 4, 1),
    ("pr5w_agv_station", "AGV_STATION", 4, "GREEN", 6, 1),
    ("pr5w_conveyor_merge", "CONVEYOR_MERGE", 4, "GRAY", 2, 1),
    ("pr5w_conveyor_divert", "CONVEYOR_DIVERT", 4, "GRAY", 2, 1),
    ("pr5w_vertical_lift", "VERTICAL_LIFT", 5, "ORANGE", 4, 1),
    ("pr5w_turntable", "TURNTABLE", 4, "LIGHT_GRAY", 2, 1),
    ("pr5w_label_printer", "LABEL_PRINTER", 3, "WHITE", 4, 1),
    ("pr5w_pick_light", "PICK_LIGHT", 3, "YELLOW", 8, 1),
    ("pr5w_container", "CONTAINER", 3, "BROWN", 0, 1),
    ("pr5w_dock_leveler", "DOCK_LEVELER", 5, "GRAY", 2, 1),
    # 输配电与动力 20
    ("pr5e_stepup_transformer", "STEPUP_TRANSFORMER", 7, "GRAY", 4, 2),
    ("pr5e_stepdown_transformer", "STEPDOWN_TRANSFORMER", 7, "GRAY", 4, 2),
    ("pr5e_switchgear", "SWITCHGEAR", 6, "LIGHT_GRAY", 4, 2),
    ("pr5e_breaker", "BREAKER", 5, "RED", 4, 2),
    ("pr5e_relay_panel", "RELAY_PANEL", 5, "CYAN", 6, 2),
    ("pr5e_busbar", "BUSBAR", 6, "ORANGE", 4, 2),
    ("pr5e_capacitor_bank", "CAPACITOR_BANK", 5, "BLUE", 4, 2),
    ("pr5e_pf_meter", "PF_METER", 3, "GREEN", 8, 2),
    ("pr5e_power_analyzer", "POWER_ANALYZER", 4, "CYAN", 8, 2),
    ("pr5e_diesel_gen", "DIESEL_GEN", 8, "YELLOW", 6, 2),
    ("pr5e_gas_turbine", "GAS_TURBINE", 8, "ORANGE", 10, 2),
    ("pr5e_heat_recovery", "HEAT_RECOVERY", 7, "RED", 8, 2),
    ("pr5e_chiller", "CHILLER", 6, "CYAN", 4, 2),
    ("pr5e_pump_station", "PUMP_STATION", 6, "BLUE", 4, 2),
    ("pr5e_substation", "SUBSTATION", 8, "GRAY", 4, 2),
    ("pr5e_ups", "UPS", 6, "GREEN", 6, 2),
    ("pr5e_load_bank", "LOAD_BANK", 6, "RED", 8, 2),
    ("pr5e_grounding", "GROUNDING", 4, "GREEN", 0, 2),
    ("pr5e_surge_arrestor", "SURGE_ARRESTOR", 4, "WHITE", 6, 2),
    ("pr5e_smart_meter", "SMART_METER", 4, "LIME", 8, 2),
]
assert len(D) == 60

fields = "\n".join(f"    public static final Block {f} = work({h}.0F, MapColor.{mc}, {li});" for _, f, h, mc, li, _ in D)
regs = "\n".join(f"        reg(\"{bid}\", {f}, {i});" for i, (bid, f, h, mc, li, g) in enumerate(D))

src = f'''package com.owner.techdemo.pr5utility;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.pr5utility.entity.Pr5WorkBlockEntity;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** 1.3 Prerelease 5 — 60 个纯科技方块：化工单元 20 / 仓储物流 20 / 输配电与动力 20。 */
public final class Pr5Blocks {{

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

    public static boolean isPr5(Block b) {{ return KINDS.containsKey(b); }}
    public static int kindOf(Block b) {{ return KINDS.getOrDefault(b, -1); }}

    /** 60 个设备全部接入市电求解器，其中柴油/燃气机组为电源。 */
    public static boolean isPr5Mains(Block b) {{ return KINDS.containsKey(b); }}

    /** 化工流体与冷却水设备接入流体网。 */
    public static boolean isPr5Fluid(Block b) {{
        int k = kindOf(b);
        return k >= 0 && k < 20 && k != 18;
    }}

    /** 反应/换热/锅炉/ turbine 排热接入热网。 */
    public static boolean isPr5Thermal(Block b) {{
        int k = kindOf(b);
        return (k >= 0 && k < 20) || k == 56 || k == 57 || k == 58 || k == 52;
    }}

    public static final class WorkBlock extends Block implements BlockEntityProvider {{
        public WorkBlock(FabricBlockSettings settings) {{ super(settings); }}

        @Nullable @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {{
            return new Pr5WorkBlockEntity(pos, state, Pr5Blocks.kindOf(state.getBlock()));
        }}

        @Nullable @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {{
            return world.isClient ? null : (w, p, s, be) -> {{
                if (be instanceof Pr5WorkBlockEntity m) m.tick(w, p);
            }};
        }}
    }}

    private Pr5Blocks() {{}}
}}
'''
(ROOT / "Pr5Blocks.java").write_text(src, encoding="utf-8")
fields_found = re.findall(r"public static final Block (\w+) = work\(", src)
assert len(fields_found) == 60

be_src = '''package com.owner.techdemo.pr5utility;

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
                    ''' + ",\n                    ".join("Pr5Blocks." + f for f in fields_found) + ''')
                    .build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pr5_work"), WORK);
    }

    private Pr5BlockEntities() {}
}
'''
(ROOT / "Pr5BlockEntities.java").write_text(be_src, encoding="utf-8")
print("generated Pr5Blocks (60) + Pr5BlockEntities")

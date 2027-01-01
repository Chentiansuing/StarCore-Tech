#!/usr/bin/env python3
"""1.3 Prerelease 6 — 生成 32 方块注册类与 BlockEntityType。"""
import re
from pathlib import Path

ROOT = Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44/fabric-1.20.1/src/main/java/com/owner/techdemo/pr6chem")

# (id, FIELD, hardness, MapColor, luminance)
D = [
    ("pr6_ore_screen", "ORE_SCREEN", 5, "GRAY", 2),
    ("pr6_vib_screen", "VIB_SCREEN", 5, "LIGHT_GRAY", 2),
    ("pr6_trommel", "TROMMEL", 6, "BROWN", 0),
    ("pr6_driven_crushing_wheel", "DRIVEN_CRUSHING_WHEEL", 6, "GRAY", 4),
    ("pr6_brine_dissolver", "BRINE_DISSOLVER", 5, "WHITE", 2),
    ("pr6_brine_saturator", "BRINE_SATURATOR", 5, "CYAN", 2),
    ("pr6_brine_filter", "BRINE_FILTER", 4, "LIGHT_GRAY", 2),
    ("pr6_brine_evaporator", "BRINE_EVAPORATOR", 6, "ORANGE", 8),
    ("pr6_salt_centrifuge", "SALT_CENTRIFUGE", 5, "BLUE", 4),
    ("pr6_salt_dryer", "SALT_DRYER", 5, "YELLOW", 6),
    ("pr6_salt_grading", "SALT_GRADING", 4, "LIGHT_GRAY", 2),
    ("pr6_salt_silo", "SALT_SILO", 5, "WHITE", 0),
    ("pr6_chem_reactor", "CHEM_REACTOR", 6, "GREEN", 6),
    ("pr6_titration_bench", "TITRATION_BENCH", 3, "CYAN", 6),
    ("pr6_ph_meter", "PH_METER", 3, "LIME", 8),
    ("pr6_electrolyzer", "ELECTROLYZER", 6, "BLUE", 8),
    ("pr6_gas_generator", "GAS_GENERATOR", 5, "GRAY", 4),
    ("pr6_gas_holder", "GAS_HOLDER", 5, "RED", 2),
    ("pr6_crystallizer", "CRYSTALLIZER", 5, "CYAN", 4),
    ("pr6_distiller", "DISTILLER", 6, "LIGHT_GRAY", 6),
    ("pr6_periodic_table", "PERIODIC_TABLE", 4, "BLUE", 10),
    ("pr6_chem_analyzer", "CHEM_ANALYZER", 5, "CYAN", 8),
    ("pr6_industrial_printer", "INDUSTRIAL_PRINTER", 4, "WHITE", 6),
    ("pr6_report_archiver", "REPORT_ARCHIVER", 5, "GRAY", 4),
    ("pr6_mail_alert", "MAIL_ALERT", 4, "RED", 8),
    ("pr6_ssaa_queue_terminal", "SSAA_QUEUE_TERMINAL", 4, "CYAN", 8),
    ("pr6_ssaa_template_bench", "SSAA_TEMPLATE_BENCH", 4, "BLUE", 6),
    ("pr6_bulk_report_machine", "BULK_REPORT_MACHINE", 5, "GREEN", 6),
    ("pr6_todo_board", "TODO_BOARD", 3, "YELLOW", 6),
    ("pr6_label_press", "LABEL_PRESS", 4, "ORANGE", 4),
    ("pr6_blueprint_plotter", "BLUEPRINT_PLOTTER", 4, "BLUE", 4),
    ("pr6_chem_safety_shower", "CHEM_SAFETY_SHOWER", 4, "LIME", 6),
]
assert len(D) == 32

fields = "\n".join(f"    public static final Block {f} = work({h}.0F, MapColor.{mc}, {li});" for _, f, h, mc, li in D)
regs = "\n".join(f"        reg(\"{bid}\", {f}, {i});" for i, (bid, f, h, mc, li) in enumerate(D))

src = f'''package com.owner.techdemo.pr6chem;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.pr6chem.entity.Pr6WorkBlockEntity;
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

/** 1.3 Prerelease 6 — 32 个纯科技方块：筛网/传动粉碎轮/粗盐提纯/完整化学/打印机/SSAA 集成/待办。 */
public final class Pr6Blocks {{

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

    public static boolean isPr6(Block b) {{ return KINDS.containsKey(b); }}
    public static int kindOf(Block b) {{ return KINDS.getOrDefault(b, -1); }}
    public static boolean isPr6Mains(Block b) {{ return KINDS.containsKey(b); }}
    /** 化工、溶解、盐水、气体、冷却、安全喷淋接流体网。 */
    public static boolean isPr6Fluid(Block b) {{
        int k = kindOf(b);
        return (k >= 4 && k <= 10) || (k >= 12 && k <= 19) || k == 31;
    }}
    /** 蒸发、干燥、反应、电解、蒸馏排热接热网。 */
    public static boolean isPr6Thermal(Block b) {{
        int k = kindOf(b);
        return k == 7 || k == 9 || k == 12 || k == 15 || k == 19 || k == 23 || k == 27;
    }}

    public static final class WorkBlock extends Block implements BlockEntityProvider {{
        public WorkBlock(FabricBlockSettings settings) {{ super(settings); }}

        @Nullable @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {{
            return new Pr6WorkBlockEntity(pos, state, Pr6Blocks.kindOf(state.getBlock()));
        }}

        @Nullable @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {{
            return world.isClient ? null : (w, p, s, be) -> {{
                if (be instanceof Pr6WorkBlockEntity m) m.tick(w, p);
            }};
        }}
    }}

    private Pr6Blocks() {{}}
}}
'''
(ROOT / "Pr6Blocks.java").write_text(src, encoding="utf-8")
fields_found = re.findall(r"public static final Block (\w+) = work\(", src)
assert len(fields_found) == 32
be_src = '''package com.owner.techdemo.pr6chem;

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
                    ''' + ",\n                    ".join("Pr6Blocks." + f for f in fields_found) + ''')
                    .build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("pr6_work"), WORK);
    }

    private Pr6BlockEntities() {}
}
'''
(ROOT / "Pr6BlockEntities.java").write_text(be_src, encoding="utf-8")
print("generated Pr6Blocks (32) + Pr6BlockEntities")

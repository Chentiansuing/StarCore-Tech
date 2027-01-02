#!/usr/bin/env python3
"""2.0 原型 1 — 生成 20 个重载运输方块与 BlockEntityType。"""
import re
from pathlib import Path

ROOT = Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44/fabric-1.20.1/src/main/java/com/owner/techdemo/p20proto")

D = [
    ("p20_diesel_loco", "DIESEL_LOCO", 8, "GREEN", 6),
    ("p20_electric_loco", "ELECTRIC_LOCO", 8, "BLUE", 8),
    ("p20_mining_truck", "MINING_TRUCK", 8, "YELLOW", 6),
    ("p20_flatcar", "FLATCAR", 6, "GRAY", 0),
    ("p20_container", "CONTAINER", 5, "RED", 0),
    ("p20_rail_track", "RAIL_TRACK", 6, "LIGHT_GRAY", 0),
    ("p20_rail_switch", "RAIL_SWITCH", 6, "ORANGE", 4),
    ("p20_rail_signal", "RAIL_SIGNAL", 4, "LIME", 12),
    ("p20_level_crossing", "LEVEL_CROSSING", 5, "RED", 8),
    ("p20_turntable", "TURNTABLE", 7, "GRAY", 2),
    ("p20_coal_tender", "COAL_TENDER", 6, "BLACK", 0),
    ("p20_fueling_station", "FUELING_STATION", 5, "YELLOW", 6),
    ("p20_weighbridge", "WEIGHBRIDGE", 6, "LIGHT_GRAY", 4),
    ("p20_loading_hopper", "LOADING_HOPPER", 7, "ORANGE", 4),
    ("p20_unloader", "UNLOADER", 7, "CYAN", 4),
    ("p20_dispatch_tower", "DISPATCH_TOWER", 7, "BLUE", 10),
    ("p20_milestone", "MILESTONE", 3, "WHITE", 0),
    ("p20_sleeper", "SLEEPER", 4, "BROWN", 0),
    ("p20_maintenance_bay", "MAINTENANCE_BAY", 6, "GRAY", 6),
    ("p20_brake_test_bench", "BRAKE_TEST_BENCH", 5, "RED", 6),
]
assert len(D) == 20

fields = "\n".join(f"    public static final Block {f} = work({h}.0F, MapColor.{mc}, {li});" for _, f, h, mc, li in D)
regs = "\n".join(f"        reg(\"{bid}\", {f}, {i});" for i, (bid, f, h, mc, li) in enumerate(D))

src = f'''package com.owner.techdemo.p20proto;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.p20proto.entity.P20WorkBlockEntity;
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
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** 2.0 原型 1 — 20 个重载运输与动力机械方块。 */
public final class P20Blocks {{

    public static final IntProperty SIGNAL = IntProperty.of("p20_signal", 0, 3);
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

    public static boolean isP20(Block b) {{ return KINDS.containsKey(b); }}
    public static int kindOf(Block b) {{ return KINDS.getOrDefault(b, -1); }}
    public static boolean isP20Mains(Block b) {{ return KINDS.containsKey(b) && kindOf(b) < 3 || kindOf(b) >= 6 && kindOf(b) <= 19; }}
    public static boolean isP20Fluid(Block b) {{
        int k = kindOf(b);
        return k == 0 || k == 10 || k == 11 || k == 18;
    }}
    public static boolean isP20Thermal(Block b) {{
        int k = kindOf(b);
        return k == 0 || k == 1 || k == 18;
    }}

    public static final class WorkBlock extends Block implements BlockEntityProvider {{
        public WorkBlock(FabricBlockSettings settings) {{
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(SIGNAL, 0));
        }}

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {{
            builder.add(SIGNAL);
        }}

        @Override
        public boolean emitsRedstonePower(BlockState state) {{
            return state.get(SIGNAL) > 0;
        }}

        @Override
        public int getWeakRedstonePower(BlockState state, net.minecraft.world.BlockView view, BlockPos pos, net.minecraft.util.math.Direction dir) {{
            return state.get(SIGNAL) * 5;
        }}

        @Nullable @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {{
            return new P20WorkBlockEntity(pos, state, P20Blocks.kindOf(state.getBlock()));
        }}

        @Nullable @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {{
            return world.isClient ? null : (w, p, s, be) -> {{
                if (be instanceof P20WorkBlockEntity m) m.tick(w, p);
            }};
        }}
    }}

    private P20Blocks() {{}}
}}
'''
(ROOT / "P20Blocks.java").write_text(src, encoding="utf-8")
fields_found = re.findall(r"public static final Block (\w+) = work\(", src)
assert len(fields_found) == 20
be_src = '''package com.owner.techdemo.p20proto;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.p20proto.entity.P20WorkBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 2.0 原型 1 — 20 工位共用一类 BlockEntityType。 */
public final class P20BlockEntities {

    public static final BlockEntityType<P20WorkBlockEntity> WORK =
            BlockEntityType.Builder.create(
                    (p, s) -> new P20WorkBlockEntity(p, s, P20Blocks.kindOf(s.getBlock())),
                    ''' + ",\n                    ".join("P20Blocks." + f for f in fields_found) + ''')
                    .build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("p20_work"), WORK);
    }

    private P20BlockEntities() {}
}
'''
(ROOT / "P20BlockEntities.java").write_text(be_src, encoding="utf-8")
print("generated P20Blocks (20) + P20BlockEntities")

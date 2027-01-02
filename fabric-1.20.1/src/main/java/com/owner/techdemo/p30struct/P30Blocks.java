package com.owner.techdemo.p30struct;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.p30struct.entity.P30WorkBlockEntity;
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
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * 2.0 原型 3 — 22 种真实承重结构构件。
 * 每个构件带 p30_stress 状态（0 安全 / 1 警戒 / 2 超限 / 3 破坏）与红石输出。
 */
public final class P30Blocks {

    /** 应力等级：0 安全 1 警戒 2 超限 3 破坏 */
    public static final IntProperty STRESS = IntProperty.of("p30_stress", 0, 3);

    public enum Role { BEAM, COLUMN, SLAB, FOUNDATION, WALL, BRACE, TIE, JOINT, DAMPER, SENSOR, MONITOR }

    public record Spec(String id, String label, StructMaterials.Kind mat,
                       StructMaterials.Section section, Role role) {}

    public static final Spec[] SPECS = {
            new Spec("p30_steel_beam", "I20a 工字钢梁", StructMaterials.Kind.Q355B, StructMaterials.I20A, Role.BEAM),
            new Spec("p30_steel_column", "H300 型钢柱", StructMaterials.Kind.Q355B, StructMaterials.H300, Role.COLUMN),
            new Spec("p30_shs_column", "SHS100 方管柱", StructMaterials.Kind.S355JR, StructMaterials.SHS100, Role.COLUMN),
            new Spec("p30_truss_diagonal", "L100 桁架斜撑", StructMaterials.Kind.Q355B, StructMaterials.L100, Role.BRACE),
            new Spec("p30_gusset_joint", "高强螺栓节点板", StructMaterials.Kind.Q355B, StructMaterials.SHS100, Role.JOINT),
            new Spec("p30_rc_beam", "RC 300×600 梁", StructMaterials.Kind.C40, StructMaterials.RC_BEAM, Role.BEAM),
            new Spec("p30_rc_column", "RC Ø400 柱", StructMaterials.Kind.C40, StructMaterials.RC_COL, Role.COLUMN),
            new Spec("p30_rc_slab", "RC 120 mm 楼板", StructMaterials.Kind.C40, StructMaterials.RC_SLAB, Role.SLAB),
            new Spec("p30_concrete_footing", "扩展基础", StructMaterials.Kind.C40, StructMaterials.RC_SLAB, Role.FOUNDATION),
            new Spec("p30_pile_cap", "桩基承台", StructMaterials.Kind.C60, StructMaterials.RC_SLAB, Role.FOUNDATION),
            new Spec("p30_masonry_wall", "240 mm 承重砖墙", StructMaterials.Kind.MU10, StructMaterials.MASONRY, Role.WALL),
            new Spec("p30_glulam_beam", "GL24h 胶合木梁", StructMaterials.Kind.GL24H, StructMaterials.GLULAM_B, Role.BEAM),
            new Spec("p30_glulam_column", "GL24h 胶合木柱", StructMaterials.Kind.GL24H, StructMaterials.GLULAM_C, Role.COLUMN),
            new Spec("p30_deck_plate", "压型钢板组合楼板", StructMaterials.Kind.Q355B, StructMaterials.DECK, Role.SLAB),
            new Spec("p30_tie_rod", "Ø20 预应力拉杆", StructMaterials.Kind.Q355B, StructMaterials.TIE, Role.TIE),
            new Spec("p30_cable_anchor", "索锚具", StructMaterials.Kind.QT500, StructMaterials.SHS100, Role.JOINT),
            new Spec("p30_shear_wall", "RC 250 mm 剪力墙", StructMaterials.Kind.C40, StructMaterials.SHEAR_WALL, Role.WALL),
            new Spec("p30_damper", "黏滞阻尼器", StructMaterials.Kind.QT500, StructMaterials.SHS100, Role.DAMPER),
            new Spec("p30_expansion_joint", "伸缩缝装置", StructMaterials.Kind.AL6061, StructMaterials.SHS100, Role.JOINT),
            new Spec("p30_strain_gauge", "电阻应变片", StructMaterials.Kind.BFRP, StructMaterials.TIE, Role.SENSOR),
            new Spec("p30_load_cell", "荷载传感器", StructMaterials.Kind.QT500, StructMaterials.SHS100, Role.SENSOR),
            new Spec("p30_struct_monitor", "结构健康监测仪", StructMaterials.Kind.AL6061, StructMaterials.SHS100, Role.MONITOR)
    };

    private static final MapColor[] COLORS = {
            MapColor.GRAY, MapColor.GRAY, MapColor.LIGHT_GRAY, MapColor.ORANGE, MapColor.GOLD,
            MapColor.LIGHT_GRAY, MapColor.LIGHT_GRAY, MapColor.LIGHT_GRAY, MapColor.GRAY, MapColor.GRAY,
            MapColor.BROWN, MapColor.BROWN, MapColor.BROWN, MapColor.BLUE, MapColor.LIGHT_GRAY,
            MapColor.GOLD, MapColor.LIGHT_GRAY, MapColor.RED, MapColor.CYAN, MapColor.CYAN,
            MapColor.YELLOW, MapColor.CYAN
    };

    public static final Block[] ALL = new Block[SPECS.length];
    public static final Map<Block, Integer> KINDS = new HashMap<>();

    static {
        for (int i = 0; i < SPECS.length; i++) {
            Spec s = SPECS[i];
            ALL[i] = new WorkBlock(FabricBlockSettings.create()
                    .hardness(4.0F + (s.role == Role.FOUNDATION ? 4.0F : 0.0F))
                    .resistance(12.0F + (s.role == Role.FOUNDATION ? 8.0F : 0.0F))
                    .mapColor(COLORS[i])
                    .luminance(s.role == Role.MONITOR || s.role == Role.SENSOR ? 6 : 0));
        }
    }

    public static void register() {
        for (int i = 0; i < SPECS.length; i++) {
            String id = SPECS[i].id();
            Registry.register(Registries.BLOCK, TechDemo.id(id), ALL[i]);
            Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(ALL[i], new Item.Settings()));
            KINDS.put(ALL[i], i);
        }
    }

    public static boolean isP30(Block b) { return KINDS.containsKey(b); }
    public static int kindOf(Block b) { return KINDS.getOrDefault(b, -1); }
    public static Spec specOf(Block b) {
        int k = kindOf(b);
        return k < 0 ? null : SPECS[k];
    }
    public static boolean isP30Mains(Block b) {
        int k = kindOf(b);
        return k >= 0 && (SPECS[k].role() == Role.SENSOR || SPECS[k].role() == Role.MONITOR
                || SPECS[k].role() == Role.DAMPER);
    }
    public static boolean isP30Fluid(Block b) { return kindOf(b) == 17; } // 阻尼器冷却液
    public static boolean isP30Thermal(Block b) { return kindOf(b) == 17 || kindOf(b) == 18; }

    public static final class WorkBlock extends Block implements BlockEntityProvider {
        public WorkBlock(FabricBlockSettings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(STRESS, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(STRESS);
        }

        @Override
        public boolean emitsRedstonePower(BlockState state) {
            return state.get(STRESS) >= 1;
        }

        @Override
        public int getWeakRedstonePower(BlockState state, BlockView view, BlockPos pos, net.minecraft.util.math.Direction dir) {
            return state.get(STRESS) * 5;
        }

        @Nullable @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new P30WorkBlockEntity(pos, state, kindOf(state.getBlock()));
        }

        @Nullable @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
            return world.isClient ? null : (w, p, s, be) -> {
                if (be instanceof P30WorkBlockEntity m) m.tick(w, p);
            };
        }
    }

    private P30Blocks() {}
}

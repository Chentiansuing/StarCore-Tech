package com.owner.techdemo.pr6chem;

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
public final class Pr6Blocks {

    public static final Map<Block, Integer> KINDS = new HashMap<>();

    public static final Block ORE_SCREEN = work(5.0F, MapColor.GRAY, 2);
    public static final Block VIB_SCREEN = work(5.0F, MapColor.LIGHT_GRAY, 2);
    public static final Block TROMMEL = work(6.0F, MapColor.BROWN, 0);
    public static final Block DRIVEN_CRUSHING_WHEEL = work(6.0F, MapColor.GRAY, 4);
    public static final Block BRINE_DISSOLVER = work(5.0F, MapColor.WHITE, 2);
    public static final Block BRINE_SATURATOR = work(5.0F, MapColor.CYAN, 2);
    public static final Block BRINE_FILTER = work(4.0F, MapColor.LIGHT_GRAY, 2);
    public static final Block BRINE_EVAPORATOR = work(6.0F, MapColor.ORANGE, 8);
    public static final Block SALT_CENTRIFUGE = work(5.0F, MapColor.BLUE, 4);
    public static final Block SALT_DRYER = work(5.0F, MapColor.YELLOW, 6);
    public static final Block SALT_GRADING = work(4.0F, MapColor.LIGHT_GRAY, 2);
    public static final Block SALT_SILO = work(5.0F, MapColor.WHITE, 0);
    public static final Block CHEM_REACTOR = work(6.0F, MapColor.GREEN, 6);
    public static final Block TITRATION_BENCH = work(3.0F, MapColor.CYAN, 6);
    public static final Block PH_METER = work(3.0F, MapColor.LIME, 8);
    public static final Block ELECTROLYZER = work(6.0F, MapColor.BLUE, 8);
    public static final Block GAS_GENERATOR = work(5.0F, MapColor.GRAY, 4);
    public static final Block GAS_HOLDER = work(5.0F, MapColor.RED, 2);
    public static final Block CRYSTALLIZER = work(5.0F, MapColor.CYAN, 4);
    public static final Block DISTILLER = work(6.0F, MapColor.LIGHT_GRAY, 6);
    public static final Block PERIODIC_TABLE = work(4.0F, MapColor.BLUE, 10);
    public static final Block CHEM_ANALYZER = work(5.0F, MapColor.CYAN, 8);
    public static final Block INDUSTRIAL_PRINTER = work(4.0F, MapColor.WHITE, 6);
    public static final Block REPORT_ARCHIVER = work(5.0F, MapColor.GRAY, 4);
    public static final Block MAIL_ALERT = work(4.0F, MapColor.RED, 8);
    public static final Block SSAA_QUEUE_TERMINAL = work(4.0F, MapColor.CYAN, 8);
    public static final Block SSAA_TEMPLATE_BENCH = work(4.0F, MapColor.BLUE, 6);
    public static final Block BULK_REPORT_MACHINE = work(5.0F, MapColor.GREEN, 6);
    public static final Block TODO_BOARD = work(3.0F, MapColor.YELLOW, 6);
    public static final Block LABEL_PRESS = work(4.0F, MapColor.ORANGE, 4);
    public static final Block BLUEPRINT_PLOTTER = work(4.0F, MapColor.BLUE, 4);
    public static final Block CHEM_SAFETY_SHOWER = work(4.0F, MapColor.LIME, 6);

    private static Block work(float hardness, MapColor color, int light) {
        return new WorkBlock(FabricBlockSettings.create()
                .hardness(hardness).resistance(hardness * 2.0F).mapColor(color).luminance(light));
    }

    public static void register() {
        reg("pr6_ore_screen", ORE_SCREEN, 0);
        reg("pr6_vib_screen", VIB_SCREEN, 1);
        reg("pr6_trommel", TROMMEL, 2);
        reg("pr6_driven_crushing_wheel", DRIVEN_CRUSHING_WHEEL, 3);
        reg("pr6_brine_dissolver", BRINE_DISSOLVER, 4);
        reg("pr6_brine_saturator", BRINE_SATURATOR, 5);
        reg("pr6_brine_filter", BRINE_FILTER, 6);
        reg("pr6_brine_evaporator", BRINE_EVAPORATOR, 7);
        reg("pr6_salt_centrifuge", SALT_CENTRIFUGE, 8);
        reg("pr6_salt_dryer", SALT_DRYER, 9);
        reg("pr6_salt_grading", SALT_GRADING, 10);
        reg("pr6_salt_silo", SALT_SILO, 11);
        reg("pr6_chem_reactor", CHEM_REACTOR, 12);
        reg("pr6_titration_bench", TITRATION_BENCH, 13);
        reg("pr6_ph_meter", PH_METER, 14);
        reg("pr6_electrolyzer", ELECTROLYZER, 15);
        reg("pr6_gas_generator", GAS_GENERATOR, 16);
        reg("pr6_gas_holder", GAS_HOLDER, 17);
        reg("pr6_crystallizer", CRYSTALLIZER, 18);
        reg("pr6_distiller", DISTILLER, 19);
        reg("pr6_periodic_table", PERIODIC_TABLE, 20);
        reg("pr6_chem_analyzer", CHEM_ANALYZER, 21);
        reg("pr6_industrial_printer", INDUSTRIAL_PRINTER, 22);
        reg("pr6_report_archiver", REPORT_ARCHIVER, 23);
        reg("pr6_mail_alert", MAIL_ALERT, 24);
        reg("pr6_ssaa_queue_terminal", SSAA_QUEUE_TERMINAL, 25);
        reg("pr6_ssaa_template_bench", SSAA_TEMPLATE_BENCH, 26);
        reg("pr6_bulk_report_machine", BULK_REPORT_MACHINE, 27);
        reg("pr6_todo_board", TODO_BOARD, 28);
        reg("pr6_label_press", LABEL_PRESS, 29);
        reg("pr6_blueprint_plotter", BLUEPRINT_PLOTTER, 30);
        reg("pr6_chem_safety_shower", CHEM_SAFETY_SHOWER, 31);
    }

    private static void reg(String id, Block b, int kind) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(b, new Item.Settings()));
        KINDS.put(b, kind);
    }

    public static boolean isPr6(Block b) { return KINDS.containsKey(b); }
    public static int kindOf(Block b) { return KINDS.getOrDefault(b, -1); }
    public static boolean isPr6Mains(Block b) { return KINDS.containsKey(b); }
    /** 化工、溶解、盐水、气体、冷却、安全喷淋接流体网。 */
    public static boolean isPr6Fluid(Block b) {
        int k = kindOf(b);
        return (k >= 4 && k <= 10) || (k >= 12 && k <= 19) || k == 31;
    }
    /** 蒸发、干燥、反应、电解、蒸馏排热接热网。 */
    public static boolean isPr6Thermal(Block b) {
        int k = kindOf(b);
        return k == 7 || k == 9 || k == 12 || k == 15 || k == 19 || k == 23 || k == 27;
    }

    public static final class WorkBlock extends Block implements BlockEntityProvider {
        public WorkBlock(FabricBlockSettings settings) { super(settings); }

        @Nullable @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Pr6WorkBlockEntity(pos, state, Pr6Blocks.kindOf(state.getBlock()));
        }

        @Nullable @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
            return world.isClient ? null : (w, p, s, be) -> {
                if (be instanceof Pr6WorkBlockEntity m) m.tick(w, p);
            };
        }
    }

    private Pr6Blocks() {}
}

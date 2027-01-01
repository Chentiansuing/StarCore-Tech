package com.owner.techdemo.pr4media;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.pr4media.entity.Pr4WorkBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.world.BlockView;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** 1.3 Prerelease 4 — 64 个纯科技方块：影像/光盘/公式计算/矿石/绿石增强/运行状态。 */
public final class Pr4Blocks {

    public static final EnumProperty<Pr4Mechanics.State> STATE =
            EnumProperty.of("pr4_state", Pr4Mechanics.State.class);
    public static final Map<Block, Integer> KINDS = new HashMap<>();

    public static final Block PHOTO_CAMERA = work(3.0F, MapColor.CYAN, 4);
    public static final Block PHOTO_STUDIO = work(4.0F, MapColor.LIGHT_GRAY, 12);
    public static final Block PHOTO_DEVELOPER = work(4.0F, MapColor.RED, 4);
    public static final Block PHOTO_FRAME = work(2.0F, MapColor.GOLD, 0);
    public static final Block PHOTO_ALBUM = work(2.0F, MapColor.BROWN, 0);
    public static final Block PHOTO_WALL = work(3.0F, MapColor.LIGHT_GRAY, 0);
    public static final Block SLIDE_PROJECTOR = work(4.0F, MapColor.CYAN, 8);
    public static final Block PRINTING_PRESS = work(5.0F, MapColor.GRAY, 4);
    public static final Block PHOTO_SCANNER = work(4.0F, MapColor.CYAN, 4);
    public static final Block PHOTO_LABELER = work(3.0F, MapColor.YELLOW, 4);
    public static final Block OPTICAL_BENCH = work(4.0F, MapColor.LIGHT_GRAY, 0);
    public static final Block LENS_GRINDER = work(5.0F, MapColor.GRAY, 0);
    public static final Block LIGHT_METER = work(2.0F, MapColor.CYAN, 6);
    public static final Block GALLERY_DISPLAY = work(3.0F, MapColor.BLUE, 10);
    public static final Block DISC_BURNER = work(5.0F, MapColor.CYAN, 6);
    public static final Block DISC_READER = work(4.0F, MapColor.LIGHT_GRAY, 4);
    public static final Block DISC_DUPLICATOR = work(5.0F, MapColor.GRAY, 4);
    public static final Block DISC_ARCHIVE = work(6.0F, MapColor.BLUE, 2);
    public static final Block DISC_LABELER = work(3.0F, MapColor.YELLOW, 4);
    public static final Block DISC_RESURFACER = work(4.0F, MapColor.LIGHT_GRAY, 0);
    public static final Block LASER_PICKUP = work(3.0F, MapColor.RED, 6);
    public static final Block OPTICAL_DRIVE_RACK = work(6.0F, MapColor.GRAY, 4);
    public static final Block DATA_VERIFIER = work(5.0F, MapColor.CYAN, 4);
    public static final Block ARCHIVE_SERVER = work(7.0F, MapColor.BLUE, 6);
    public static final Block FORMULA_CALCULATOR = work(4.0F, MapColor.CYAN, 8);
    public static final Block FORMULA_KEYPAD = work(2.0F, MapColor.GRAY, 4);
    public static final Block FORMULA_DISPLAY = work(3.0F, MapColor.BLUE, 10);
    public static final Block UNIT_CONVERTER = work(4.0F, MapColor.LIGHT_GRAY, 4);
    public static final Block CONSTANT_TABLE = work(3.0F, MapColor.GOLD, 4);
    public static final Block FORMULA_PRINTER = work(4.0F, MapColor.GRAY, 4);
    public static final Block ORE_BAUXITE = work(3.0F, MapColor.ORANGE, 0);
    public static final Block ORE_LITHIUM = work(3.0F, MapColor.LIGHT_GRAY, 0);
    public static final Block ORE_TUNGSTEN = work(4.0F, MapColor.GRAY, 0);
    public static final Block ORE_TITANIUM = work(4.0F, MapColor.BLACK, 0);
    public static final Block ORE_CHROMIUM = work(4.0F, MapColor.BROWN, 0);
    public static final Block ORE_NICKEL = work(3.0F, MapColor.GREEN, 0);
    public static final Block ORE_ZINC = work(3.0F, MapColor.BLUE, 0);
    public static final Block ORE_PHOSPHORITE = work(3.0F, MapColor.BROWN, 0);
    public static final Block ORE_POTASH = work(2.0F, MapColor.RED, 0);
    public static final Block ORE_ROCKSALT = work(2.0F, MapColor.WHITE, 0);
    public static final Block ORE_QUARTZ = work(3.0F, MapColor.WHITE, 3);
    public static final Block ORE_MANGANESE = work(4.0F, MapColor.BLACK, 0);
    public static final Block ORE_RARE_EARTH = work(4.0F, MapColor.PURPLE, 4);
    public static final Block ORE_GRAPHITE = work(3.0F, MapColor.BLACK, 0);
    public static final Block GS_CAPACITOR = work(4.0F, MapColor.LIME, 6);
    public static final Block GS_BATTERY = work(5.0F, MapColor.GREEN, 6);
    public static final Block GS_GENERATOR = work(7.0F, MapColor.GREEN, 10);
    public static final Block GS_TURBINE = work(7.0F, MapColor.LIME, 8);
    public static final Block GS_AMPLIFIER = work(4.0F, MapColor.LIME, 6);
    public static final Block GS_FILTER = work(3.0F, MapColor.GREEN, 4);
    public static final Block GS_OSCILLATOR = work(4.0F, MapColor.LIME, 6);
    public static final Block GS_CLOCK = work(4.0F, MapColor.GREEN, 6);
    public static final Block GS_ALU = work(5.0F, MapColor.LIME, 8);
    public static final Block GS_MEMORY = work(5.0F, MapColor.GREEN, 6);
    public static final Block GS_BUS = work(3.0F, MapColor.LIME, 4);
    public static final Block GS_CONDUIT = work(3.0F, MapColor.GREEN, 4);
    public static final Block GS_LENS = work(3.0F, MapColor.LIME, 6);
    public static final Block GS_PRISM = work(3.0F, MapColor.CYAN, 8);
    public static final Block GS_CRYSTAL = work(5.0F, MapColor.LIME, 12);
    public static final Block GS_INDUCTOR = work(4.0F, MapColor.GREEN, 4);
    public static final Block GS_TRANSFORMER = work(6.0F, MapColor.GOLD, 6);
    public static final Block GS_RELAY_STATION = work(6.0F, MapColor.GREEN, 8);
    public static final Block STATUS_MONITOR = work(4.0F, MapColor.CYAN, 8);
    public static final Block STATE_BEACON = work(3.0F, MapColor.YELLOW, 14);

    private static Block work(float hardness, MapColor color, int light) {
        return new WorkBlock(FabricBlockSettings.create()
                .hardness(hardness).resistance(hardness * 2.0F).mapColor(color).luminance(light));
    }

    public static void register() {
        reg("pr4_photo_camera", PHOTO_CAMERA, 0);
        reg("pr4_photo_studio", PHOTO_STUDIO, 1);
        reg("pr4_photo_developer", PHOTO_DEVELOPER, 2);
        reg("pr4_photo_frame", PHOTO_FRAME, 3);
        reg("pr4_photo_album", PHOTO_ALBUM, 4);
        reg("pr4_photo_wall", PHOTO_WALL, 5);
        reg("pr4_slide_projector", SLIDE_PROJECTOR, 6);
        reg("pr4_printing_press", PRINTING_PRESS, 7);
        reg("pr4_photo_scanner", PHOTO_SCANNER, 8);
        reg("pr4_photo_labeler", PHOTO_LABELER, 9);
        reg("pr4_optical_bench", OPTICAL_BENCH, 10);
        reg("pr4_lens_grinder", LENS_GRINDER, 11);
        reg("pr4_light_meter", LIGHT_METER, 12);
        reg("pr4_gallery_display", GALLERY_DISPLAY, 13);
        reg("pr4_disc_burner", DISC_BURNER, 14);
        reg("pr4_disc_reader", DISC_READER, 15);
        reg("pr4_disc_duplicator", DISC_DUPLICATOR, 16);
        reg("pr4_disc_archive", DISC_ARCHIVE, 17);
        reg("pr4_disc_labeler", DISC_LABELER, 18);
        reg("pr4_disc_resurfacer", DISC_RESURFACER, 19);
        reg("pr4_laser_pickup", LASER_PICKUP, 20);
        reg("pr4_optical_drive_rack", OPTICAL_DRIVE_RACK, 21);
        reg("pr4_data_verifier", DATA_VERIFIER, 22);
        reg("pr4_archive_server", ARCHIVE_SERVER, 23);
        reg("pr4_formula_calculator", FORMULA_CALCULATOR, 24);
        reg("pr4_formula_keypad", FORMULA_KEYPAD, 25);
        reg("pr4_formula_display", FORMULA_DISPLAY, 26);
        reg("pr4_unit_converter", UNIT_CONVERTER, 27);
        reg("pr4_constant_table", CONSTANT_TABLE, 28);
        reg("pr4_formula_printer", FORMULA_PRINTER, 29);
        reg("pr4_ore_bauxite", ORE_BAUXITE, 30);
        reg("pr4_ore_lithium", ORE_LITHIUM, 31);
        reg("pr4_ore_tungsten", ORE_TUNGSTEN, 32);
        reg("pr4_ore_titanium", ORE_TITANIUM, 33);
        reg("pr4_ore_chromium", ORE_CHROMIUM, 34);
        reg("pr4_ore_nickel", ORE_NICKEL, 35);
        reg("pr4_ore_zinc", ORE_ZINC, 36);
        reg("pr4_ore_phosphorite", ORE_PHOSPHORITE, 37);
        reg("pr4_ore_potash", ORE_POTASH, 38);
        reg("pr4_ore_rocksalt", ORE_ROCKSALT, 39);
        reg("pr4_ore_quartz", ORE_QUARTZ, 40);
        reg("pr4_ore_manganese", ORE_MANGANESE, 41);
        reg("pr4_ore_rare_earth", ORE_RARE_EARTH, 42);
        reg("pr4_ore_graphite", ORE_GRAPHITE, 43);
        reg("pr4_gs_capacitor", GS_CAPACITOR, 44);
        reg("pr4_gs_battery", GS_BATTERY, 45);
        reg("pr4_gs_generator", GS_GENERATOR, 46);
        reg("pr4_gs_turbine", GS_TURBINE, 47);
        reg("pr4_gs_amplifier", GS_AMPLIFIER, 48);
        reg("pr4_gs_filter", GS_FILTER, 49);
        reg("pr4_gs_oscillator", GS_OSCILLATOR, 50);
        reg("pr4_gs_clock", GS_CLOCK, 51);
        reg("pr4_gs_alu", GS_ALU, 52);
        reg("pr4_gs_memory", GS_MEMORY, 53);
        reg("pr4_gs_bus", GS_BUS, 54);
        reg("pr4_gs_conduit", GS_CONDUIT, 55);
        reg("pr4_gs_lens", GS_LENS, 56);
        reg("pr4_gs_prism", GS_PRISM, 57);
        reg("pr4_gs_crystal", GS_CRYSTAL, 58);
        reg("pr4_gs_inductor", GS_INDUCTOR, 59);
        reg("pr4_gs_transformer", GS_TRANSFORMER, 60);
        reg("pr4_gs_relay_station", GS_RELAY_STATION, 61);
        reg("pr4_status_monitor", STATUS_MONITOR, 62);
        reg("pr4_state_beacon", STATE_BEACON, 63);
    }

    private static void reg(String id, Block b, int kind) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(b, new Item.Settings()));
        KINDS.put(b, kind);
    }

    public static boolean isPr4(Block b) { return KINDS.containsKey(b); }
    public static int kindOf(Block b) { return KINDS.getOrDefault(b, -1); }

    /** 影像/光盘/计算/绿石/状态设备接市电；矿石零耗电。 */
    public static boolean isPr4Mains(Block b) { return KINDS.containsKey(b) && kindOf(b) < 30; }
    public static boolean isPr4Fluid(Block b) {
        int k = kindOf(b);
        return k == 2 || k == 7 || k == 19 || k == 46 || k == 47 || k == 60;
    }
    public static boolean isPr4Thermal(Block b) {
        int k = kindOf(b);
        return k == 14 || k == 16 || k == 46 || k == 47 || k == 60 || k == 61;
    }

    public static final class WorkBlock extends Block implements BlockEntityProvider {
        public WorkBlock(FabricBlockSettings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(STATE, Pr4Mechanics.State.IDLE));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(STATE);
        }

        // 1.20.1 亮度由 Settings 静态定义；运行状态通过 pr4_state 属性 + 红石信号 + 状态灯可见

        @Override
        public boolean emitsRedstonePower(BlockState state) { return true; }

        @Override
        public int getWeakRedstonePower(BlockState state, BlockView view, BlockPos pos, net.minecraft.util.math.Direction dir) {
            return view instanceof World w && w.getBlockEntity(pos) instanceof Pr4WorkBlockEntity m
                    ? Pr4Mechanics.stateSignal(m.runtimeState) : 0;
        }

        @Nullable @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Pr4WorkBlockEntity(pos, state, Pr4Blocks.kindOf(state.getBlock()));
        }

        @Nullable @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
            return world.isClient ? null : (w, p, s, be) -> {
                if (be instanceof Pr4WorkBlockEntity m) m.tick(w, p);
            };
        }
    }

    private Pr4Blocks() {}
}

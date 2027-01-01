package com.owner.techdemo.pr5utility;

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
public final class Pr5Blocks {

    public static final Map<Block, Integer> KINDS = new HashMap<>();

    public static final Block REACTOR = work(6.0F, MapColor.GRAY, 4);
    public static final Block JACKET_REACTOR = work(6.0F, MapColor.LIGHT_GRAY, 4);
    public static final Block DISTILLATION = work(7.0F, MapColor.CYAN, 4);
    public static final Block FRACTIONATOR = work(7.0F, MapColor.BLUE, 4);
    public static final Block ABSORBER = work(6.0F, MapColor.GREEN, 2);
    public static final Block STRIPPER = work(6.0F, MapColor.LIME, 2);
    public static final Block HEAT_EXCHANGER = work(5.0F, MapColor.ORANGE, 4);
    public static final Block PLATE_EXCHANGER = work(5.0F, MapColor.LIGHT_GRAY, 2);
    public static final Block COOLER = work(4.0F, MapColor.CYAN, 2);
    public static final Block CONDENSER = work(5.0F, MapColor.BLUE, 4);
    public static final Block REBOILER = work(5.0F, MapColor.RED, 8);
    public static final Block CENTRIFUGAL_PUMP = work(4.0F, MapColor.GRAY, 2);
    public static final Block DIAPHRAGM_PUMP = work(4.0F, MapColor.GREEN, 2);
    public static final Block COMPRESSOR = work(6.0F, MapColor.GRAY, 4);
    public static final Block BLOWER = work(5.0F, MapColor.LIGHT_GRAY, 2);
    public static final Block STORAGE_TANK = work(5.0F, MapColor.WHITE, 0);
    public static final Block PRESSURE_TANK = work(6.0F, MapColor.RED, 0);
    public static final Block COOLING_TOWER = work(6.0F, MapColor.LIGHT_GRAY, 0);
    public static final Block DOSING_PUMP = work(3.0F, MapColor.YELLOW, 4);
    public static final Block LAB_ANALYZER = work(3.0F, MapColor.CYAN, 8);
    public static final Block ASRS_RACK = work(5.0F, MapColor.BLUE, 0);
    public static final Block STACK_CRANE = work(6.0F, MapColor.YELLOW, 4);
    public static final Block PALLET_INFEED = work(4.0F, MapColor.ORANGE, 4);
    public static final Block PALLET_OUTFEED = work(4.0F, MapColor.LIME, 4);
    public static final Block PALLETIZER = work(5.0F, MapColor.GRAY, 4);
    public static final Block WRAPPER = work(4.0F, MapColor.CYAN, 4);
    public static final Block SORTER = work(5.0F, MapColor.BLUE, 4);
    public static final Block WEIGHER = work(4.0F, MapColor.LIGHT_GRAY, 4);
    public static final Block BARCODE_SCANNER = work(3.0F, MapColor.RED, 6);
    public static final Block RFID_GATE = work(3.0F, MapColor.CYAN, 6);
    public static final Block AGV_DOCK = work(4.0F, MapColor.YELLOW, 4);
    public static final Block AGV_STATION = work(4.0F, MapColor.GREEN, 6);
    public static final Block CONVEYOR_MERGE = work(4.0F, MapColor.GRAY, 2);
    public static final Block CONVEYOR_DIVERT = work(4.0F, MapColor.GRAY, 2);
    public static final Block VERTICAL_LIFT = work(5.0F, MapColor.ORANGE, 4);
    public static final Block TURNTABLE = work(4.0F, MapColor.LIGHT_GRAY, 2);
    public static final Block LABEL_PRINTER = work(3.0F, MapColor.WHITE, 4);
    public static final Block PICK_LIGHT = work(3.0F, MapColor.YELLOW, 8);
    public static final Block CONTAINER = work(3.0F, MapColor.BROWN, 0);
    public static final Block DOCK_LEVELER = work(5.0F, MapColor.GRAY, 2);
    public static final Block STEPUP_TRANSFORMER = work(7.0F, MapColor.GRAY, 4);
    public static final Block STEPDOWN_TRANSFORMER = work(7.0F, MapColor.GRAY, 4);
    public static final Block SWITCHGEAR = work(6.0F, MapColor.LIGHT_GRAY, 4);
    public static final Block BREAKER = work(5.0F, MapColor.RED, 4);
    public static final Block RELAY_PANEL = work(5.0F, MapColor.CYAN, 6);
    public static final Block BUSBAR = work(6.0F, MapColor.ORANGE, 4);
    public static final Block CAPACITOR_BANK = work(5.0F, MapColor.BLUE, 4);
    public static final Block PF_METER = work(3.0F, MapColor.GREEN, 8);
    public static final Block POWER_ANALYZER = work(4.0F, MapColor.CYAN, 8);
    public static final Block DIESEL_GEN = work(8.0F, MapColor.YELLOW, 6);
    public static final Block GAS_TURBINE = work(8.0F, MapColor.ORANGE, 10);
    public static final Block HEAT_RECOVERY = work(7.0F, MapColor.RED, 8);
    public static final Block CHILLER = work(6.0F, MapColor.CYAN, 4);
    public static final Block PUMP_STATION = work(6.0F, MapColor.BLUE, 4);
    public static final Block SUBSTATION = work(8.0F, MapColor.GRAY, 4);
    public static final Block UPS = work(6.0F, MapColor.GREEN, 6);
    public static final Block LOAD_BANK = work(6.0F, MapColor.RED, 8);
    public static final Block GROUNDING = work(4.0F, MapColor.GREEN, 0);
    public static final Block SURGE_ARRESTOR = work(4.0F, MapColor.WHITE, 6);
    public static final Block SMART_METER = work(4.0F, MapColor.LIME, 8);

    private static Block work(float hardness, MapColor color, int light) {
        return new WorkBlock(FabricBlockSettings.create()
                .hardness(hardness).resistance(hardness * 2.0F).mapColor(color).luminance(light));
    }

    public static void register() {
        reg("pr5c_reactor", REACTOR, 0);
        reg("pr5c_jacket_reactor", JACKET_REACTOR, 1);
        reg("pr5c_distillation", DISTILLATION, 2);
        reg("pr5c_fractionator", FRACTIONATOR, 3);
        reg("pr5c_absorber", ABSORBER, 4);
        reg("pr5c_stripper", STRIPPER, 5);
        reg("pr5c_heat_exchanger", HEAT_EXCHANGER, 6);
        reg("pr5c_plate_exchanger", PLATE_EXCHANGER, 7);
        reg("pr5c_cooler", COOLER, 8);
        reg("pr5c_condenser", CONDENSER, 9);
        reg("pr5c_reboiler", REBOILER, 10);
        reg("pr5c_centrifugal_pump", CENTRIFUGAL_PUMP, 11);
        reg("pr5c_diaphragm_pump", DIAPHRAGM_PUMP, 12);
        reg("pr5c_compressor", COMPRESSOR, 13);
        reg("pr5c_blower", BLOWER, 14);
        reg("pr5c_storage_tank", STORAGE_TANK, 15);
        reg("pr5c_pressure_tank", PRESSURE_TANK, 16);
        reg("pr5c_cooling_tower", COOLING_TOWER, 17);
        reg("pr5c_dosing_pump", DOSING_PUMP, 18);
        reg("pr5c_lab_analyzer", LAB_ANALYZER, 19);
        reg("pr5w_asrs_rack", ASRS_RACK, 20);
        reg("pr5w_stack_crane", STACK_CRANE, 21);
        reg("pr5w_pallet_infeed", PALLET_INFEED, 22);
        reg("pr5w_pallet_outfeed", PALLET_OUTFEED, 23);
        reg("pr5w_palletizer", PALLETIZER, 24);
        reg("pr5w_wrapper", WRAPPER, 25);
        reg("pr5w_sorter", SORTER, 26);
        reg("pr5w_weigher", WEIGHER, 27);
        reg("pr5w_barcode_scanner", BARCODE_SCANNER, 28);
        reg("pr5w_rfid_gate", RFID_GATE, 29);
        reg("pr5w_agv_dock", AGV_DOCK, 30);
        reg("pr5w_agv_station", AGV_STATION, 31);
        reg("pr5w_conveyor_merge", CONVEYOR_MERGE, 32);
        reg("pr5w_conveyor_divert", CONVEYOR_DIVERT, 33);
        reg("pr5w_vertical_lift", VERTICAL_LIFT, 34);
        reg("pr5w_turntable", TURNTABLE, 35);
        reg("pr5w_label_printer", LABEL_PRINTER, 36);
        reg("pr5w_pick_light", PICK_LIGHT, 37);
        reg("pr5w_container", CONTAINER, 38);
        reg("pr5w_dock_leveler", DOCK_LEVELER, 39);
        reg("pr5e_stepup_transformer", STEPUP_TRANSFORMER, 40);
        reg("pr5e_stepdown_transformer", STEPDOWN_TRANSFORMER, 41);
        reg("pr5e_switchgear", SWITCHGEAR, 42);
        reg("pr5e_breaker", BREAKER, 43);
        reg("pr5e_relay_panel", RELAY_PANEL, 44);
        reg("pr5e_busbar", BUSBAR, 45);
        reg("pr5e_capacitor_bank", CAPACITOR_BANK, 46);
        reg("pr5e_pf_meter", PF_METER, 47);
        reg("pr5e_power_analyzer", POWER_ANALYZER, 48);
        reg("pr5e_diesel_gen", DIESEL_GEN, 49);
        reg("pr5e_gas_turbine", GAS_TURBINE, 50);
        reg("pr5e_heat_recovery", HEAT_RECOVERY, 51);
        reg("pr5e_chiller", CHILLER, 52);
        reg("pr5e_pump_station", PUMP_STATION, 53);
        reg("pr5e_substation", SUBSTATION, 54);
        reg("pr5e_ups", UPS, 55);
        reg("pr5e_load_bank", LOAD_BANK, 56);
        reg("pr5e_grounding", GROUNDING, 57);
        reg("pr5e_surge_arrestor", SURGE_ARRESTOR, 58);
        reg("pr5e_smart_meter", SMART_METER, 59);
    }

    private static void reg(String id, Block b, int kind) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(b, new Item.Settings()));
        KINDS.put(b, kind);
    }

    public static boolean isPr5(Block b) { return KINDS.containsKey(b); }
    public static int kindOf(Block b) { return KINDS.getOrDefault(b, -1); }

    /** 60 个设备全部接入市电求解器，其中柴油/燃气机组为电源。 */
    public static boolean isPr5Mains(Block b) { return KINDS.containsKey(b); }

    /** 化工流体与冷却水设备接入流体网。 */
    public static boolean isPr5Fluid(Block b) {
        int k = kindOf(b);
        return k >= 0 && k < 20 && k != 18;
    }

    /** 反应/换热/锅炉/ turbine 排热接入热网。 */
    public static boolean isPr5Thermal(Block b) {
        int k = kindOf(b);
        return (k >= 0 && k < 20) || k == 56 || k == 57 || k == 58 || k == 52;
    }

    public static final class WorkBlock extends Block implements BlockEntityProvider {
        public WorkBlock(FabricBlockSettings settings) { super(settings); }

        @Nullable @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Pr5WorkBlockEntity(pos, state, Pr5Blocks.kindOf(state.getBlock()));
        }

        @Nullable @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
            return world.isClient ? null : (w, p, s, be) -> {
                if (be instanceof Pr5WorkBlockEntity m) m.tick(w, p);
            };
        }
    }

    private Pr5Blocks() {}
}

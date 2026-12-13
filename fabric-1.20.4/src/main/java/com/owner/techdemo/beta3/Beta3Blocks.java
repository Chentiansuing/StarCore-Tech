package com.owner.techdemo.beta3;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.beta3.entity.*;
import com.owner.techdemo.block.MachineBlock;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/** Beta 3 方块 - 核电站 + 公司系列 80 种 */
public final class Beta3Blocks {

    // 核电站核心方块
    public static final Block REACTOR_CORE = new ReactorCore();
    public static final Block COOLING_TOWER = simple(8F, MapColor.LIGHT_BLUE);
    public static final Block CONTROL_ROD = simple(9F, MapColor.BLACK);
    public static final Block URANIUM_CENTRIFUGE = simple(7F, MapColor.GREEN);
    public static final Block STEAM_TURBINE = simple(7F, MapColor.WHITE);
    public static final Block REACTOR_CASING_B3 = simple(9F, MapColor.GRAY);
    public static final Block FUEL_ROD = simple(6F, MapColor.LIME);
    public static final Block RADIATION_DETECTOR = simple(3F, MapColor.YELLOW);

    // 公司系列 80 种
    public static final Block CORP_TERMINAL = new CorpTerminal();
    private static final String[] CORP_NAMES = {
        // 办公类 16
        "corp_desk", "corp_chair", "corp_cabinet", "corp_bookshelf", "corp_clock", "corp_whiteboard",
        "corp_printer", "corp_scanner", "corp_shredder", "corp_stapler", "corp_lamp", "corp_carpet",
        "corp_partition", "corp_plant", "corp_water_cooler", "corp_nameplate",
        // 财务类 16
        "corp_vault", "corp_atm", "corp_cash_register", "corp_safe", "corp_coin_stacker", "corp_teller_window",
        "corp_ledger", "corp_calculator", "corp_audit_terminal", "corp_exchange_machine", "corp_tax_office",
        "corp_payroll_terminal", "corp_invoice_printer", "corp_gold_reserve", "corp_accounting_desk", "corp_financial_server",
        // 物流类 16
        "corp_shipping_crate", "corp_loading_dock", "corp_forklift_dock", "corp_warehouse_rack", "corp_barcode_scanner",
        "corp_conveyor_hub", "corp_sorting_machine", "corp_package_wrapper", "corp_delivery_terminal", "corp_cargo_lift",
        "corp_dock_marker", "corp_freight_elevator", "corp_storage_pod", "corp_logistics_beacon", "corp_manifest_writer", "corp_sealing_machine",
        // 管理类 16
        "corp_boss_office", "corp_meeting_table", "corp_projector", "corp_hr_terminal", "corp_scheduler",
        "corp_performance_board", "corp_intercom", "corp_access_control", "corp_keycard_reader", "corp_surveillance_camera",
        "corp_security_desk", "corp_announcement_system", "corp_conference_room", "corp_executive_chair", "corp_strategy_map", "corp_ceo_terminal",
        // 装饰类 16
        "corp_logo_block", "corp_neon_sign", "corp_floor_tile", "corp_ceiling_light", "corp_glass_wall",
        "corp_marble_column", "corp_reception_desk", "corp_lounge_sofa", "corp_coffee_machine", "corp_vending_machine",
        "corp_billboard", "corp_banner", "corp_potted_plant", "corp_fountain", "corp_statue", "corp_roof_beacon",
    };
    // 公司物品（代币等，非方块）单独在 Beta3Items
    public static final java.util.List<Block> CORP_BLOCKS = new java.util.ArrayList<>();

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("reactor_core", REACTOR_CORE); reg("cooling_tower", COOLING_TOWER);
        reg("control_rod", CONTROL_ROD); reg("uranium_centrifuge", URANIUM_CENTRIFUGE);
        reg("steam_turbine", STEAM_TURBINE); reg("reactor_casing_b3", REACTOR_CASING_B3);
        reg("fuel_rod", FUEL_ROD); reg("radiation_detector", RADIATION_DETECTOR);
        reg("corp_terminal", CORP_TERMINAL);
        for (int i = 0; i < CORP_NAMES.length; i++) {
            Block b = simple(2F + (i % 5), new MapColor[]{MapColor.GRAY, MapColor.BLUE, MapColor.GOLD, MapColor.GREEN, MapColor.CYAN}[i % 5]);
            CORP_BLOCKS.add(b);
            reg(CORP_NAMES[i], b);
        }
    }

    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    public static final class ReactorCore extends MachineBlock<ReactorCoreBlockEntity> {
        public ReactorCore() { super(FabricBlockSettings.create().hardness(10F).luminance(15).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ReactorCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<ReactorCoreBlockEntity> getBlockEntityType() { return Beta3BlockEntities.REACTOR_CORE; }
        @Nullable @Override protected BlockEntityTicker<ReactorCoreBlockEntity> getServerTicker() { return ReactorCoreBlockEntity::tick; }
    }
    public static final class CorpTerminal extends MachineBlock<CorpTerminalBlockEntity> {
        public CorpTerminal() { super(FabricBlockSettings.create().hardness(6F).luminance(8).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new CorpTerminalBlockEntity(p,s); }
        @Override protected BlockEntityType<CorpTerminalBlockEntity> getBlockEntityType() { return Beta3BlockEntities.CORP_TERMINAL; }
        @Nullable @Override protected BlockEntityTicker<CorpTerminalBlockEntity> getServerTicker() { return null; }
    }
}

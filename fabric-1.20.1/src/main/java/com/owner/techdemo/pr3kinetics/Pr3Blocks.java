package com.owner.techdemo.pr3kinetics;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.pr3kinetics.entity.Pr3WorkBlockEntity;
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

/** 1.3 Prerelease 3 — 52 个 Create 风格实用机械方块（滑索/滑轮/电梯/传感/物流）。 */
public final class Pr3Blocks {

    public static final Map<Block, Integer> KINDS = new HashMap<>();

    private static Block work(float hardness, MapColor color, int light) {
        return new WorkBlock(FabricBlockSettings.create()
                .hardness(hardness).resistance(hardness * 2.0F).mapColor(color).luminance(light));
    }

    private static Block work(float hardness, MapColor color) { return work(hardness, color, 0); }

    // 用户点名的 21 个核心方块
    public static final Block ZIPLINE = work(3F, MapColor.GRAY);
    public static final Block ZIPLINE_ANCHOR = work(5F, MapColor.BROWN);
    public static final Block PULLEY_FIXED = work(5F, MapColor.GOLD);
    public static final Block PULLEY_MOVABLE = work(5F, MapColor.ORANGE);
    public static final Block CRUSHING_WHEEL = work(7F, MapColor.LIGHT_GRAY);
    public static final Block DISPLAY = work(3F, MapColor.CYAN, 6);
    public static final Block LOADING_FUNNEL = work(4F, MapColor.GRAY);
    public static final Block BRUSH = work(4F, MapColor.YELLOW);
    public static final Block PRESS = work(8F, MapColor.LIGHT_GRAY);
    public static final Block WORKSHOP_MANAGER = work(6F, MapColor.BLUE, 5);
    public static final Block ELEVATOR_CAR = work(6F, MapColor.LIGHT_GRAY);
    public static final Block ELEVATOR_RAIL = work(6F, MapColor.GRAY);
    public static final Block ELEVATOR_DRIVE = work(8F, MapColor.ORANGE);
    public static final Block ELEVATOR_COUNTERWEIGHT = work(7F, MapColor.BLACK);
    public static final Block ELEVATOR_CALL_PANEL = work(3F, MapColor.CYAN, 5);
    public static final Block ELEVATOR_DOOR = work(5F, MapColor.LIGHT_GRAY);
    public static final Block HOOK = work(4F, MapColor.GRAY);
    public static final Block ROPE = work(2F, MapColor.BROWN);
    public static final Block DOORBELL_INTERCOM = work(3F, MapColor.GOLD, 5);
    public static final Block SOUND_SENSOR = work(3F, MapColor.CYAN, 4);
    public static final Block PEEPHOLE = work(2F, MapColor.BLACK, 3);

    // 同风格实用机械 31 个
    public static final Block ROPE_WINCH = work(6F, MapColor.BROWN);
    public static final Block ROPE_COIL = work(2F, MapColor.BROWN);
    public static final Block COUNTERWEIGHT_BLOCK = work(8F, MapColor.BLACK);
    public static final Block PULLEY_BLOCK = work(6F, MapColor.GOLD);
    public static final Block CRANE_HOOK = work(5F, MapColor.RED);
    public static final Block BELT_FUNNEL = work(4F, MapColor.GRAY);
    public static final Block DRAWER = work(3F, MapColor.BROWN);
    public static final Block TOOL_RACK = work(3F, MapColor.BROWN);
    public static final Block BLUEPRINT_BOARD = work(2F, MapColor.BLUE);
    public static final Block MECHANICAL_ARM = work(6F, MapColor.ORANGE);
    public static final Block FOLDING_LADDER = work(3F, MapColor.BROWN);
    public static final Block INSPECTION_GAUGE = work(3F, MapColor.CYAN, 4);
    public static final Block TACHOMETER = work(3F, MapColor.CYAN, 4);
    public static final Block PRESSURE_GAUGE = work(3F, MapColor.CYAN, 4);
    public static final Block LOAD_CELL = work(4F, MapColor.GRAY);
    public static final Block PULL_SWITCH = work(2F, MapColor.RED);
    public static final Block SWITCH_BOX = work(4F, MapColor.GRAY);
    public static final Block INDICATOR_LAMP = work(2F, MapColor.LIME, 12);
    public static final Block WARNING_BEACON = work(3F, MapColor.RED, 12);
    public static final Block AIR_HORN = work(4F, MapColor.GOLD);
    public static final Block EXHAUST_FAN = work(4F, MapColor.GRAY);
    public static final Block SHOP_VACUUM = work(5F, MapColor.GRAY);
    public static final Block ITEM_SORTER = work(5F, MapColor.BLUE);
    public static final Block MECHANICAL_COUNTER = work(3F, MapColor.LIGHT_GRAY, 4);
    public static final Block AUTO_DOOR = work(5F, MapColor.LIGHT_GRAY);
    public static final Block SAFETY_GATE = work(6F, MapColor.YELLOW);
    public static final Block FLOOR_SCALE = work(5F, MapColor.GRAY);
    public static final Block WORKBENCH_LAMP = work(2F, MapColor.YELLOW, 14);
    public static final Block CONVEYOR_ROLLER = work(3F, MapColor.GRAY);
    public static final Block CHUTE = work(3F, MapColor.GRAY);
    public static final Block ROPE_LADDER = work(2F, MapColor.BROWN);

    public static void register() {
        reg("pr3_zipline", ZIPLINE);
        reg("pr3_zipline_anchor", ZIPLINE_ANCHOR);
        reg("pr3_pulley_fixed", PULLEY_FIXED);
        reg("pr3_pulley_movable", PULLEY_MOVABLE);
        reg("pr3_crushing_wheel", CRUSHING_WHEEL);
        reg("pr3_display", DISPLAY);
        reg("pr3_loading_funnel", LOADING_FUNNEL);
        reg("pr3_brush", BRUSH);
        reg("pr3_press", PRESS);
        reg("pr3_workshop_manager", WORKSHOP_MANAGER);
        reg("pr3_elevator_car", ELEVATOR_CAR);
        reg("pr3_elevator_rail", ELEVATOR_RAIL);
        reg("pr3_elevator_drive", ELEVATOR_DRIVE);
        reg("pr3_elevator_counterweight", ELEVATOR_COUNTERWEIGHT);
        reg("pr3_elevator_call_panel", ELEVATOR_CALL_PANEL);
        reg("pr3_elevator_door", ELEVATOR_DOOR);
        reg("pr3_hook", HOOK);
        reg("pr3_rope", ROPE);
        reg("pr3_doorbell_intercom", DOORBELL_INTERCOM);
        reg("pr3_sound_sensor", SOUND_SENSOR);
        reg("pr3_peephole", PEEPHOLE);
        reg("pr3_rope_winch", ROPE_WINCH);
        reg("pr3_rope_coil", ROPE_COIL);
        reg("pr3_counterweight_block", COUNTERWEIGHT_BLOCK);
        reg("pr3_pulley_block", PULLEY_BLOCK);
        reg("pr3_crane_hook", CRANE_HOOK);
        reg("pr3_belt_funnel", BELT_FUNNEL);
        reg("pr3_drawer", DRAWER);
        reg("pr3_tool_rack", TOOL_RACK);
        reg("pr3_blueprint_board", BLUEPRINT_BOARD);
        reg("pr3_mechanical_arm", MECHANICAL_ARM);
        reg("pr3_folding_ladder", FOLDING_LADDER);
        reg("pr3_inspection_gauge", INSPECTION_GAUGE);
        reg("pr3_tachometer", TACHOMETER);
        reg("pr3_pressure_gauge", PRESSURE_GAUGE);
        reg("pr3_load_cell", LOAD_CELL);
        reg("pr3_pull_switch", PULL_SWITCH);
        reg("pr3_switch_box", SWITCH_BOX);
        reg("pr3_indicator_lamp", INDICATOR_LAMP);
        reg("pr3_warning_beacon", WARNING_BEACON);
        reg("pr3_air_horn", AIR_HORN);
        reg("pr3_exhaust_fan", EXHAUST_FAN);
        reg("pr3_shop_vacuum", SHOP_VACUUM);
        reg("pr3_item_sorter", ITEM_SORTER);
        reg("pr3_mechanical_counter", MECHANICAL_COUNTER);
        reg("pr3_auto_door", AUTO_DOOR);
        reg("pr3_safety_gate", SAFETY_GATE);
        reg("pr3_floor_scale", FLOOR_SCALE);
        reg("pr3_workbench_lamp", WORKBENCH_LAMP);
        reg("pr3_conveyor_roller", CONVEYOR_ROLLER);
        reg("pr3_chute", CHUTE);
        reg("pr3_rope_ladder", ROPE_LADDER);
    }

    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(b, new Item.Settings()));
        KINDS.put(b, KINDS.size());
    }

    public static boolean isPr3(Block b) { return KINDS.containsKey(b); }
    public static int kindOf(Block b) { return KINDS.getOrDefault(b, -1); }

    /** 气动喇叭/吸尘器/排气扇接流体网。 */
    public static boolean isPr3Fluid(Block b) {
        return b == AIR_HORN || b == SHOP_VACUUM || b == EXHAUST_FAN || b == PRESS;
    }

    /** 粉碎轮/压制器/排气扇/车间台灯接热网。 */
    public static boolean isPr3Thermal(Block b) {
        return b == CRUSHING_WHEEL || b == PRESS || b == EXHAUST_FAN
                || b == ELEVATOR_DRIVE || b == WORKSHOP_MANAGER;
    }

    public static final class WorkBlock extends Block implements BlockEntityProvider {
        public WorkBlock(FabricBlockSettings settings) { super(settings); }

        @Nullable @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Pr3WorkBlockEntity(pos, state, Pr3Blocks.kindOf(state.getBlock()));
        }

        @Nullable @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
            return world.isClient ? null : (w, p, s, be) -> {
                if (be instanceof Pr3WorkBlockEntity m) m.tick(w, p);
            };
        }
    }

    private Pr3Blocks() {}
}

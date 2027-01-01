package com.owner.techdemo.relswitch;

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
public final class RelBlocks {

    public static final EnumProperty<RelState> STATE = EnumProperty.of("rel_state", RelState.class);
    public static final IntProperty MODE = IntProperty.of("rel_mode", 0, 3);
    public static final Map<Block, Integer> KINDS = new HashMap<>();

    public static final Block KNIFE_SWITCH = work(5.0F, MapColor.GRAY, 4);
    public static final Block DROPOUT_FUSE = work(4.0F, MapColor.WHITE, 2);
    public static final Block LOAD_SWITCH = work(6.0F, MapColor.LIGHT_GRAY, 4);
    public static final Block ISOLATOR = work(6.0F, MapColor.GRAY, 2);
    public static final Block EARTHING_SWITCH = work(5.0F, MapColor.GREEN, 4);
    public static final Block EMERGENCY_STOP = work(4.0F, MapColor.RED, 12);
    public static final Block ROTARY_SELECTOR = work(3.0F, MapColor.YELLOW, 6);
    public static final Block PUSH_BUTTON = work(3.0F, MapColor.LIGHT_GRAY, 6);
    public static final Block TOGGLE_LEVER = work(3.0F, MapColor.GRAY, 4);
    public static final Block STACK_LIGHT = work(3.0F, MapColor.LIME, 14);
    public static final Block ALARM_BUZZER = work(3.0F, MapColor.RED, 10);
    public static final Block RELAY_SOCKET = work(4.0F, MapColor.BLUE, 4);
    public static final Block CURRENT_TRANSFORMER = work(4.0F, MapColor.ORANGE, 2);
    public static final Block VOLTAGE_TRANSFORMER = work(4.0F, MapColor.ORANGE, 2);
    public static final Block POWER_LOGGER = work(4.0F, MapColor.CYAN, 8);
    public static final Block SWITCHGEAR_DRAWER = work(6.0F, MapColor.GRAY, 4);
    public static final Block BUSBAR_LINK = work(5.0F, MapColor.ORANGE, 2);
    public static final Block CABLE_TERMINATION = work(4.0F, MapColor.BLACK, 2);
    public static final Block EX_PROOF_SWITCH = work(7.0F, MapColor.YELLOW, 6);
    public static final Block REMOTE_SWITCH = work(4.0F, MapColor.CYAN, 8);
    public static final Block INTERLOCK_SWITCH = work(4.0F, MapColor.RED, 6);
    public static final Block LIMIT_SWITCH = work(3.0F, MapColor.YELLOW, 4);
    public static final Block PHOTOELECTRIC_SWITCH = work(3.0F, MapColor.CYAN, 8);
    public static final Block FLOAT_SWITCH = work(3.0F, MapColor.BLUE, 4);
    public static final Block PRESSURE_SWITCH = work(4.0F, MapColor.LIGHT_GRAY, 4);
    public static final Block THERMOSTAT_SWITCH = work(3.0F, MapColor.RED, 6);
    public static final Block FLOW_SWITCH = work(4.0F, MapColor.CYAN, 4);
    public static final Block LEVEL_GAUGE = work(3.0F, MapColor.LIME, 6);
    public static final Block HORN_STROBE = work(3.0F, MapColor.RED, 14);
    public static final Block SAFETY_RELAY = work(4.0F, MapColor.RED, 6);
    public static final Block TIMER_RELAY = work(4.0F, MapColor.YELLOW, 6);
    public static final Block PHASE_RELAY = work(4.0F, MapColor.BLUE, 6);
    public static final Block PHASE_LOSS = work(4.0F, MapColor.ORANGE, 6);
    public static final Block RCD_BREAKER = work(5.0F, MapColor.WHITE, 6);
    public static final Block SURGE_BOX = work(5.0F, MapColor.GREEN, 4);
    public static final Block PANEL_PLATE = work(3.0F, MapColor.GOLD, 2);

    private static Block work(float hardness, MapColor color, int light) {
        return new WorkBlock(FabricBlockSettings.create()
                .hardness(hardness).resistance(hardness * 2.0F).mapColor(color).luminance(light));
    }

    public static void register() {
        reg("rel_knife_switch", KNIFE_SWITCH, 0);
        reg("rel_dropout_fuse", DROPOUT_FUSE, 1);
        reg("rel_load_switch", LOAD_SWITCH, 2);
        reg("rel_isolator", ISOLATOR, 3);
        reg("rel_earthing_switch", EARTHING_SWITCH, 4);
        reg("rel_emergency_stop", EMERGENCY_STOP, 5);
        reg("rel_rotary_selector", ROTARY_SELECTOR, 6);
        reg("rel_push_button", PUSH_BUTTON, 7);
        reg("rel_toggle_lever", TOGGLE_LEVER, 8);
        reg("rel_stack_light", STACK_LIGHT, 9);
        reg("rel_alarm_buzzer", ALARM_BUZZER, 10);
        reg("rel_relay_socket", RELAY_SOCKET, 11);
        reg("rel_ct", CURRENT_TRANSFORMER, 12);
        reg("rel_vt", VOLTAGE_TRANSFORMER, 13);
        reg("rel_power_logger", POWER_LOGGER, 14);
        reg("rel_switchgear_drawer", SWITCHGEAR_DRAWER, 15);
        reg("rel_busbar_link", BUSBAR_LINK, 16);
        reg("rel_cable_termination", CABLE_TERMINATION, 17);
        reg("rel_ex_proof_switch", EX_PROOF_SWITCH, 18);
        reg("rel_remote_switch", REMOTE_SWITCH, 19);
        reg("rel_interlock_switch", INTERLOCK_SWITCH, 20);
        reg("rel_limit_switch", LIMIT_SWITCH, 21);
        reg("rel_photoelectric_switch", PHOTOELECTRIC_SWITCH, 22);
        reg("rel_float_switch", FLOAT_SWITCH, 23);
        reg("rel_pressure_switch", PRESSURE_SWITCH, 24);
        reg("rel_thermostat_switch", THERMOSTAT_SWITCH, 25);
        reg("rel_flow_switch", FLOW_SWITCH, 26);
        reg("rel_level_gauge", LEVEL_GAUGE, 27);
        reg("rel_horn_strobe", HORN_STROBE, 28);
        reg("rel_safety_relay", SAFETY_RELAY, 29);
        reg("rel_timer_relay", TIMER_RELAY, 30);
        reg("rel_phase_relay", PHASE_RELAY, 31);
        reg("rel_phase_loss", PHASE_LOSS, 32);
        reg("rel_rcd_breaker", RCD_BREAKER, 33);
        reg("rel_surge_box", SURGE_BOX, 34);
        reg("rel_panel_plate", PANEL_PLATE, 35);
    }

    private static void reg(String id, Block b, int kind) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(b, new Item.Settings()));
        KINDS.put(b, kind);
    }

    public static boolean isRel(Block b) { return KINDS.containsKey(b); }
    public static int kindOf(Block b) { return KINDS.getOrDefault(b, -1); }
    public static boolean isRelMains(Block b) { return KINDS.containsKey(b) && kindOf(b) < 20; }
    public static boolean isRelFluid(Block b) {
        int k = kindOf(b);
        return k == 23 || k == 26 || k == 27;
    }
    public static boolean isRelThermal(Block b) {
        int k = kindOf(b);
        return k == 25 || k == 30 || k == 0 || k == 2;
    }

    public static final class WorkBlock extends Block implements BlockEntityProvider {
        public WorkBlock(FabricBlockSettings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState()
                    .with(STATE, RelState.OPEN).with(MODE, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(STATE, MODE);
        }

        // 1.20.1 亮度由 Settings 静态定义；开关状态通过 rel_state 属性与红石信号可见

        @Override
        public boolean emitsRedstonePower(BlockState state) {
            return state.get(STATE) == RelState.CLOSED || state.get(STATE) == RelState.TEST;
        }

        @Override
        public int getWeakRedstonePower(BlockState state, BlockView view, BlockPos pos, net.minecraft.util.math.Direction dir) {
            return state.get(STATE) == RelState.CLOSED ? 15
                    : state.get(STATE) == RelState.TEST ? Math.max(1, state.get(MODE) * 4) : 0;
        }

        @Nullable @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new RelWorkBlockEntity(pos, state, RelBlocks.kindOf(state.getBlock()));
        }

        @Nullable @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
            return world.isClient ? null : (w, p, s, be) -> {
                if (be instanceof RelWorkBlockEntity m) m.tick(w, p);
            };
        }
    }

    private RelBlocks() {}
}

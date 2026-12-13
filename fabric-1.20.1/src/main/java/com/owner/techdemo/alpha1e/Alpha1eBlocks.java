package com.owner.techdemo.alpha1e;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha1e.entity.*;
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

/** build203a 精密控制与物流时序 - 9 功能块 + 18 科技部件。纯科技。BE 引用只在方法内。 */
public final class Alpha1eBlocks {

    // 9 功能块
    public static final Block ITEM_THRESHOLD_SWITCH = new ItemThresholdSwitch();
    public static final Block SEQUENCER = new Sequencer();
    public static final Block ITEM_COUNTER = new ItemCounter();
    public static final Block FLOW_VALVE = new FlowValve();
    public static final Block PULSE_ENCODER = new PulseEncoder();
    public static final Block CYCLE_TIMER = new CycleTimer();
    public static final Block STOCK_MONITOR = new StockMonitor();
    public static final Block ITEM_REQUEST_TERMINAL = new ItemRequestTerminal();
    public static final Block STRESS_GAUGE = new StressGauge();

    // 物流时序部件
    public static final Block PRIORITY_MERGER = simple(4F, MapColor.RED);
    public static final Block FILTER_PIPE = simple(3F, MapColor.LIGHT_GRAY);
    public static final Block PRECISION_HOPPER = simple(4F, MapColor.IRON_GRAY);
    public static final Block RATE_LIMITER = simple(4F, MapColor.ORANGE);
    public static final Block TIMED_DISPENSER = simple(5F, MapColor.GOLD);
    public static final Block DELAY_RELAY = simple(3F, MapColor.YELLOW);
    public static final Block PULSE_COUNTER = simple(3F, MapColor.LIME);

    // 传动与控制
    public static final Block TORQUE_CONVERTER = simple(6F, MapColor.GRAY);
    public static final Block SERVO_VALVE = simple(5F, MapColor.CYAN);
    public static final Block LOGIC_CABLE = simple(2F, MapColor.PURPLE);
    public static final Block MECHANICAL_AND_GATE = simple(4F, MapColor.BLUE);
    public static final Block SIGNAL_CONVERTER = simple(4F, MapColor.MAGENTA);
    public static final Block TIMING_CRYSTAL = new Block(FabricBlockSettings.create().hardness(5F).luminance(12).mapColor(MapColor.CYAN));
    public static final Block CONTROL_PANEL_ADVANCED = simple(6F, MapColor.STONE_GRAY);
    public static final Block READOUT_DISPLAY = new Block(FabricBlockSettings.create().hardness(3F).luminance(10).mapColor(MapColor.LIME));
    public static final Block DATA_SERVER_ADV = simple(6F, MapColor.BLUE);
    public static final Block DIAGNOSTIC_TERMINAL = simple(5F, MapColor.GRAY);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("item_threshold_switch", ITEM_THRESHOLD_SWITCH); reg("sequencer", SEQUENCER);
        reg("item_counter", ITEM_COUNTER); reg("flow_valve", FLOW_VALVE);
        reg("pulse_encoder", PULSE_ENCODER); reg("cycle_timer", CYCLE_TIMER);
        reg("stock_monitor", STOCK_MONITOR); reg("item_request_terminal", ITEM_REQUEST_TERMINAL);
        reg("stress_gauge", STRESS_GAUGE);
        reg("priority_merger", PRIORITY_MERGER); reg("filter_pipe", FILTER_PIPE);
        reg("precision_hopper", PRECISION_HOPPER); reg("rate_limiter", RATE_LIMITER);
        reg("timed_dispenser", TIMED_DISPENSER); reg("delay_relay", DELAY_RELAY);
        reg("pulse_counter", PULSE_COUNTER);
        reg("torque_converter", TORQUE_CONVERTER); reg("servo_valve", SERVO_VALVE);
        reg("logic_cable", LOGIC_CABLE); reg("mechanical_and_gate", MECHANICAL_AND_GATE);
        reg("signal_converter", SIGNAL_CONVERTER); reg("timing_crystal", TIMING_CRYSTAL);
        reg("control_panel_advanced", CONTROL_PANEL_ADVANCED); reg("readout_display", READOUT_DISPLAY);
        reg("data_server_adv", DATA_SERVER_ADV); reg("diagnostic_terminal", DIAGNOSTIC_TERMINAL);
    }

    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    public static final class ItemThresholdSwitch extends MachineBlock<ItemThresholdSwitchBlockEntity> {
        public ItemThresholdSwitch() { super(FabricBlockSettings.create().hardness(4F).luminance(5).mapColor(MapColor.RED)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ItemThresholdSwitchBlockEntity(p,s); }
        @Override protected BlockEntityType<ItemThresholdSwitchBlockEntity> getBlockEntityType() { return Alpha1eBlockEntities.ITEM_THRESHOLD_SWITCH; }
        @Nullable @Override protected BlockEntityTicker<ItemThresholdSwitchBlockEntity> getServerTicker() { return ItemThresholdSwitchBlockEntity::tick; }
    }
    public static final class Sequencer extends MachineBlock<SequencerBlockEntity> {
        public Sequencer() { super(FabricBlockSettings.create().hardness(4F).luminance(6).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SequencerBlockEntity(p,s); }
        @Override protected BlockEntityType<SequencerBlockEntity> getBlockEntityType() { return Alpha1eBlockEntities.SEQUENCER; }
        @Nullable @Override protected BlockEntityTicker<SequencerBlockEntity> getServerTicker() { return SequencerBlockEntity::tick; }
    }
    public static final class ItemCounter extends MachineBlock<ItemCounterBlockEntity> {
        public ItemCounter() { super(FabricBlockSettings.create().hardness(4F).luminance(4).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ItemCounterBlockEntity(p,s); }
        @Override protected BlockEntityType<ItemCounterBlockEntity> getBlockEntityType() { return Alpha1eBlockEntities.ITEM_COUNTER; }
        @Nullable @Override protected BlockEntityTicker<ItemCounterBlockEntity> getServerTicker() { return ItemCounterBlockEntity::tick; }
    }
    public static final class FlowValve extends MachineBlock<FlowValveBlockEntity> {
        public FlowValve() { super(FabricBlockSettings.create().hardness(4F).luminance(3).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new FlowValveBlockEntity(p,s); }
        @Override protected BlockEntityType<FlowValveBlockEntity> getBlockEntityType() { return Alpha1eBlockEntities.FLOW_VALVE; }
        @Nullable @Override protected BlockEntityTicker<FlowValveBlockEntity> getServerTicker() { return FlowValveBlockEntity::tick; }
    }
    public static final class PulseEncoder extends MachineBlock<PulseEncoderBlockEntity> {
        public PulseEncoder() { super(FabricBlockSettings.create().hardness(4F).luminance(5).mapColor(MapColor.MAGENTA)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PulseEncoderBlockEntity(p,s); }
        @Override protected BlockEntityType<PulseEncoderBlockEntity> getBlockEntityType() { return Alpha1eBlockEntities.PULSE_ENCODER; }
        @Nullable @Override protected BlockEntityTicker<PulseEncoderBlockEntity> getServerTicker() { return PulseEncoderBlockEntity::tick; }
    }
    public static final class CycleTimer extends MachineBlock<CycleTimerBlockEntity> {
        public CycleTimer() { super(FabricBlockSettings.create().hardness(4F).luminance(4).mapColor(MapColor.YELLOW)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new CycleTimerBlockEntity(p,s); }
        @Override protected BlockEntityType<CycleTimerBlockEntity> getBlockEntityType() { return Alpha1eBlockEntities.CYCLE_TIMER; }
        @Nullable @Override protected BlockEntityTicker<CycleTimerBlockEntity> getServerTicker() { return CycleTimerBlockEntity::tick; }
    }
    public static final class StockMonitor extends MachineBlock<StockMonitorBlockEntity> {
        public StockMonitor() { super(FabricBlockSettings.create().hardness(4F).luminance(6).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new StockMonitorBlockEntity(p,s); }
        @Override protected BlockEntityType<StockMonitorBlockEntity> getBlockEntityType() { return Alpha1eBlockEntities.STOCK_MONITOR; }
        @Nullable @Override protected BlockEntityTicker<StockMonitorBlockEntity> getServerTicker() { return StockMonitorBlockEntity::tick; }
    }
    public static final class ItemRequestTerminal extends MachineBlock<ItemRequestTerminalBlockEntity> {
        public ItemRequestTerminal() { super(FabricBlockSettings.create().hardness(5F).luminance(7).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ItemRequestTerminalBlockEntity(p,s); }
        @Override protected BlockEntityType<ItemRequestTerminalBlockEntity> getBlockEntityType() { return Alpha1eBlockEntities.ITEM_REQUEST_TERMINAL; }
        @Nullable @Override protected BlockEntityTicker<ItemRequestTerminalBlockEntity> getServerTicker() { return ItemRequestTerminalBlockEntity::tick; }
    }
    public static final class StressGauge extends MachineBlock<StressGaugeBlockEntity> {
        public StressGauge() { super(FabricBlockSettings.create().hardness(4F).luminance(5).mapColor(MapColor.LIGHT_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new StressGaugeBlockEntity(p,s); }
        @Override protected BlockEntityType<StressGaugeBlockEntity> getBlockEntityType() { return Alpha1eBlockEntities.STRESS_GAUGE; }
        @Nullable @Override protected BlockEntityTicker<StressGaugeBlockEntity> getServerTicker() { return StressGaugeBlockEntity::tick; }
    }
}

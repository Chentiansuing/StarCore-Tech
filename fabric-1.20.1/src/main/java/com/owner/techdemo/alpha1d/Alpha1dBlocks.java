package com.owner.techdemo.alpha1d;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha1d.entity.*;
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

/** build193a 红石特大更新 - 8 功能块 + 32 红石电路装饰块。BE 引用只在方法内。 */
public final class Alpha1dBlocks {

    // 8 功能方块
    public static final Block PULSE_GENERATOR = new PulseGenerator();
    public static final Block FREQUENCY_DIVIDER = new FrequencyDivider();
    public static final Block REDSTONE_COUNTER = new RedstoneCounter();
    public static final Block REDSTONE_TIMER = new RedstoneTimer();
    public static final Block SIGNAL_AMPLIFIER = new SignalAmplifier();
    public static final Block LOGIC_PROCESSOR = new LogicProcessor();
    public static final Block WIRELESS_TRANSMITTER = new WirelessTransmitter();
    public static final Block WIRELESS_RECEIVER = new WirelessReceiver();

    // 逻辑门系列
    public static final Block GATE_AND = simple(3F, MapColor.RED);
    public static final Block GATE_OR = simple(3F, MapColor.ORANGE);
    public static final Block GATE_NOT = simple(3F, MapColor.PURPLE);
    public static final Block GATE_XOR = simple(3F, MapColor.MAGENTA);
    public static final Block GATE_NAND = simple(3F, MapColor.RED);
    public static final Block GATE_NOR = simple(3F, MapColor.ORANGE);
    public static final Block GATE_XNOR = simple(3F, MapColor.PURPLE);

    // 存储/时序系列
    public static final Block LATCH_RS = simple(3F, MapColor.BLUE);
    public static final Block FLIP_FLOP_D = simple(3F, MapColor.CYAN);
    public static final Block SHIFT_REGISTER = simple(4F, MapColor.LIGHT_BLUE);
    public static final Block MEMORY_CELL = simple(4F, MapColor.BLUE);

    // 脉冲/时钟系列
    public static final Block CLOCK_GENERATOR = simple(3F, MapColor.YELLOW);
    public static final Block PULSE_FORMER = simple(3F, MapColor.GOLD);
    public static final Block DELAY_LINE = simple(3F, MapColor.YELLOW);
    public static final Block EDGE_DETECTOR = simple(3F, MapColor.ORANGE);

    // 传输/分配系列
    public static final Block REDSTONE_SPLITTER = simple(3F, MapColor.RED);
    public static final Block REDSTONE_MERGER = simple(3F, MapColor.RED);
    public static final Block REDSTONE_BRIDGE = simple(3F, MapColor.BROWN);
    public static final Block REDSTONE_FILTER = simple(3F, MapColor.GRAY);
    public static final Block REDSTONE_INVERTER = simple(3F, MapColor.PURPLE);
    public static final Block REDSTONE_DIODE = simple(3F, MapColor.RED);

    // 显示/指示系列
    public static final Block REDSTONE_LAMP_ADV = new Block(FabricBlockSettings.create().hardness(0.8F).luminance(15).mapColor(MapColor.YELLOW));
    public static final Block SEVEN_SEGMENT = new Block(FabricBlockSettings.create().hardness(1F).luminance(12).mapColor(MapColor.RED));
    public static final Block SIGNAL_LIGHT = new Block(FabricBlockSettings.create().hardness(0.8F).luminance(15).mapColor(MapColor.LIME));
    public static final Block REDSTONE_DISPLAY = new Block(FabricBlockSettings.create().hardness(1F).luminance(10).mapColor(MapColor.CYAN));

    // 装饰/结构系列
    public static final Block REDSTONE_WIRE_BLOCK = simple(2F, MapColor.RED);
    public static final Block REDSTONE_CONDUIT = simple(3F, MapColor.BROWN);
    public static final Block REDSTONE_PANEL = simple(4F, MapColor.GRAY);
    public static final Block REDSTONE_TILE = simple(3F, MapColor.RED);
    public static final Block CIRCUIT_BOARD = simple(3F, MapColor.GREEN);
    public static final Block COPPER_WIRE_BLOCK = simple(3F, MapColor.ORANGE);
    public static final Block REPEATER_HOUSING = simple(4F, MapColor.STONE_GRAY);
    public static final Block REDSTONE_JUNCTION = simple(3F, MapColor.RED);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("pulse_generator", PULSE_GENERATOR); reg("frequency_divider", FREQUENCY_DIVIDER);
        reg("redstone_counter", REDSTONE_COUNTER); reg("redstone_timer", REDSTONE_TIMER);
        reg("signal_amplifier", SIGNAL_AMPLIFIER); reg("logic_processor", LOGIC_PROCESSOR);
        reg("wireless_transmitter", WIRELESS_TRANSMITTER); reg("wireless_receiver", WIRELESS_RECEIVER);
        reg("gate_and", GATE_AND); reg("gate_or", GATE_OR); reg("gate_not", GATE_NOT);
        reg("gate_xor", GATE_XOR); reg("gate_nand", GATE_NAND); reg("gate_nor", GATE_NOR); reg("gate_xnor", GATE_XNOR);
        reg("latch_rs", LATCH_RS); reg("flip_flop_d", FLIP_FLOP_D);
        reg("shift_register", SHIFT_REGISTER); reg("memory_cell", MEMORY_CELL);
        reg("clock_generator", CLOCK_GENERATOR); reg("pulse_former", PULSE_FORMER);
        reg("delay_line", DELAY_LINE); reg("edge_detector", EDGE_DETECTOR);
        reg("redstone_splitter", REDSTONE_SPLITTER); reg("redstone_merger", REDSTONE_MERGER);
        reg("redstone_bridge", REDSTONE_BRIDGE); reg("redstone_filter", REDSTONE_FILTER);
        reg("redstone_inverter", REDSTONE_INVERTER); reg("redstone_diode", REDSTONE_DIODE);
        reg("redstone_lamp_adv", REDSTONE_LAMP_ADV); reg("seven_segment", SEVEN_SEGMENT);
        reg("signal_light", SIGNAL_LIGHT); reg("redstone_display", REDSTONE_DISPLAY);
        reg("redstone_wire_block", REDSTONE_WIRE_BLOCK); reg("redstone_conduit", REDSTONE_CONDUIT);
        reg("redstone_panel", REDSTONE_PANEL); reg("redstone_tile", REDSTONE_TILE);
        reg("redstone_circuit_board", CIRCUIT_BOARD); reg("copper_wire_block", COPPER_WIRE_BLOCK);
        reg("repeater_housing", REPEATER_HOUSING); reg("redstone_junction", REDSTONE_JUNCTION);
    }

    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    // 功能方块：BE 引用只在方法内
    public static final class PulseGenerator extends MachineBlock<PulseGeneratorBlockEntity> {
        public PulseGenerator() { super(FabricBlockSettings.create().hardness(3F).luminance(4).mapColor(MapColor.RED)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PulseGeneratorBlockEntity(p,s); }
        @Override protected BlockEntityType<PulseGeneratorBlockEntity> getBlockEntityType() { return Alpha1dBlockEntities.PULSE_GENERATOR; }
        @Nullable @Override protected BlockEntityTicker<PulseGeneratorBlockEntity> getServerTicker() { return PulseGeneratorBlockEntity::tick; }
    }
    public static final class FrequencyDivider extends MachineBlock<FrequencyDividerBlockEntity> {
        public FrequencyDivider() { super(FabricBlockSettings.create().hardness(3F).luminance(4).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new FrequencyDividerBlockEntity(p,s); }
        @Override protected BlockEntityType<FrequencyDividerBlockEntity> getBlockEntityType() { return Alpha1dBlockEntities.FREQUENCY_DIVIDER; }
        @Nullable @Override protected BlockEntityTicker<FrequencyDividerBlockEntity> getServerTicker() { return FrequencyDividerBlockEntity::tick; }
    }
    public static final class RedstoneCounter extends MachineBlock<RedstoneCounterBlockEntity> {
        public RedstoneCounter() { super(FabricBlockSettings.create().hardness(3F).luminance(6).mapColor(MapColor.YELLOW)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RedstoneCounterBlockEntity(p,s); }
        @Override protected BlockEntityType<RedstoneCounterBlockEntity> getBlockEntityType() { return Alpha1dBlockEntities.REDSTONE_COUNTER; }
        @Nullable @Override protected BlockEntityTicker<RedstoneCounterBlockEntity> getServerTicker() { return RedstoneCounterBlockEntity::tick; }
    }
    public static final class RedstoneTimer extends MachineBlock<RedstoneTimerBlockEntity> {
        public RedstoneTimer() { super(FabricBlockSettings.create().hardness(3F).luminance(4).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RedstoneTimerBlockEntity(p,s); }
        @Override protected BlockEntityType<RedstoneTimerBlockEntity> getBlockEntityType() { return Alpha1dBlockEntities.REDSTONE_TIMER; }
        @Nullable @Override protected BlockEntityTicker<RedstoneTimerBlockEntity> getServerTicker() { return RedstoneTimerBlockEntity::tick; }
    }
    public static final class SignalAmplifier extends MachineBlock<SignalAmplifierBlockEntity> {
        public SignalAmplifier() { super(FabricBlockSettings.create().hardness(3F).luminance(5).mapColor(MapColor.RED)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SignalAmplifierBlockEntity(p,s); }
        @Override protected BlockEntityType<SignalAmplifierBlockEntity> getBlockEntityType() { return Alpha1dBlockEntities.SIGNAL_AMPLIFIER; }
        @Nullable @Override protected BlockEntityTicker<SignalAmplifierBlockEntity> getServerTicker() { return SignalAmplifierBlockEntity::tick; }
    }
    public static final class LogicProcessor extends MachineBlock<LogicProcessorBlockEntity> {
        public LogicProcessor() { super(FabricBlockSettings.create().hardness(4F).luminance(6).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new LogicProcessorBlockEntity(p,s); }
        @Override protected BlockEntityType<LogicProcessorBlockEntity> getBlockEntityType() { return Alpha1dBlockEntities.LOGIC_PROCESSOR; }
        @Nullable @Override protected BlockEntityTicker<LogicProcessorBlockEntity> getServerTicker() { return LogicProcessorBlockEntity::tick; }
    }
    public static final class WirelessTransmitter extends MachineBlock<WirelessTransmitterBlockEntity> {
        public WirelessTransmitter() { super(FabricBlockSettings.create().hardness(3F).luminance(5).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new WirelessTransmitterBlockEntity(p,s); }
        @Override protected BlockEntityType<WirelessTransmitterBlockEntity> getBlockEntityType() { return Alpha1dBlockEntities.WIRELESS_TRANSMITTER; }
        @Nullable @Override protected BlockEntityTicker<WirelessTransmitterBlockEntity> getServerTicker() { return WirelessTransmitterBlockEntity::tick; }
    }
    public static final class WirelessReceiver extends MachineBlock<WirelessReceiverBlockEntity> {
        public WirelessReceiver() { super(FabricBlockSettings.create().hardness(3F).luminance(5).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new WirelessReceiverBlockEntity(p,s); }
        @Override protected BlockEntityType<WirelessReceiverBlockEntity> getBlockEntityType() { return Alpha1dBlockEntities.WIRELESS_RECEIVER; }
        @Nullable @Override protected BlockEntityTicker<WirelessReceiverBlockEntity> getServerTicker() { return WirelessReceiverBlockEntity::tick; }
    }
}

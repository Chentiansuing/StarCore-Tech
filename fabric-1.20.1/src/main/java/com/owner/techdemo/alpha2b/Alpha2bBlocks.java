package com.owner.techdemo.alpha2b;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha2b.entity.*;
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

/** Alpha2 build51a 计算机与数据处理 - 10 功能块 + 22 计算部件。纯科技。 */
public final class Alpha2bBlocks {
    // 10 功能块
    public static final Block COMPUTE_CORE = new ComputeCore();
    public static final Block COMPUTE_CPU = new ComputeCpu();
    public static final Block COMPUTE_GPU = new ComputeGpu();
    public static final Block COMPUTE_MEMORY = new ComputeMemory();
    public static final Block PROGRAM_ENCODER = new ProgramEncoder();
    public static final Block DATA_PROCESSOR = new DataProcessor();
    public static final Block DATA_ANALYZER = new DataAnalyzer();
    public static final Block AUTOMATA_CORE = new AutomataCore();
    public static final Block ROBOT_BRAIN = new RobotBrain();
    public static final Block QUANTUM_PROCESSOR = new QuantumProcessor();

    // 计算部件
    public static final Block COMPUTE_BUS = simple(4F, MapColor.CYAN);
    public static final Block COMPUTE_REGISTRY = simple(5F, MapColor.LIGHT_BLUE);
    public static final Block COMPUTE_CLOCK = new Block(FabricBlockSettings.create().hardness(4F).luminance(9).mapColor(MapColor.YELLOW));
    public static final Block COMPUTE_CACHE = simple(5F, MapColor.PURPLE);
    public static final Block COMPUTE_ALU = simple(6F, MapColor.MAGENTA);
    public static final Block PROGRAM_CARD = simple(2F, MapColor.BLUE);
    public static final Block PROGRAM_READER = simple(4F, MapColor.LIME);
    public static final Block DATA_DRIVE = simple(6F, MapColor.GRAY);
    public static final Block DATA_TERMINAL = new Block(FabricBlockSettings.create().hardness(4F).luminance(11).mapColor(MapColor.CYAN));
    public static final Block DATA_STORAGE_ADV = simple(7F, MapColor.BLUE);
    public static final Block DATA_LOGGER = simple(4F, MapColor.LIME);
    public static final Block CIRCUIT_NANOCOMPUTE = simple(7F, MapColor.PURPLE);
    public static final Block CIRCUIT_LOGIC_BOARD = simple(4F, MapColor.GREEN);
    public static final Block CIRCUIT_BUS_ADV = simple(3F, MapColor.CYAN);
    public static final Block AUTOMATA_ARM = simple(6F, MapColor.LIGHT_GRAY);
    public static final Block AUTOMATA_CONTROLLER = simple(7F, MapColor.PURPLE);
    public static final Block SENSOR_ARRAY_ADV = simple(5F, MapColor.CYAN);
    public static final Block SENSOR_OPTICAL = new Block(FabricBlockSettings.create().hardness(3F).luminance(10).mapColor(MapColor.WHITE));
    public static final Block SENSOR_THERMAL = simple(4F, MapColor.RED);
    public static final Block ROBOT_CHASSIS_MK2 = simple(8F, MapColor.STONE_GRAY);
    public static final Block NEURAL_INTERFACE = simple(9F, MapColor.MAGENTA);
    public static final Block MAINFRAME_CASING = simple(9F, MapColor.GRAY);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("compute_core", COMPUTE_CORE); reg("compute_cpu", COMPUTE_CPU);
        reg("compute_gpu", COMPUTE_GPU); reg("compute_memory", COMPUTE_MEMORY);
        reg("program_encoder", PROGRAM_ENCODER); reg("data_processor", DATA_PROCESSOR);
        reg("data_analyzer", DATA_ANALYZER); reg("automata_core", AUTOMATA_CORE);
        reg("robot_brain", ROBOT_BRAIN); reg("quantum_processor", QUANTUM_PROCESSOR);
        reg("compute_bus", COMPUTE_BUS); reg("compute_registry", COMPUTE_REGISTRY);
        reg("compute_clock", COMPUTE_CLOCK); reg("compute_cache", COMPUTE_CACHE);
        reg("compute_alu", COMPUTE_ALU); reg("program_card", PROGRAM_CARD);
        reg("program_reader", PROGRAM_READER); reg("data_drive", DATA_DRIVE);
        reg("data_terminal", DATA_TERMINAL); reg("data_storage_adv", DATA_STORAGE_ADV);
        reg("data_logger", DATA_LOGGER); reg("circuit_nanocompute", CIRCUIT_NANOCOMPUTE);
        reg("circuit_logic_board", CIRCUIT_LOGIC_BOARD); reg("circuit_bus_adv", CIRCUIT_BUS_ADV);
        reg("automata_arm", AUTOMATA_ARM); reg("automata_controller", AUTOMATA_CONTROLLER);
        reg("sensor_array_adv", SENSOR_ARRAY_ADV); reg("sensor_optical", SENSOR_OPTICAL);
        reg("sensor_thermal", SENSOR_THERMAL); reg("robot_chassis_mk2", ROBOT_CHASSIS_MK2);
        reg("neural_interface", NEURAL_INTERFACE); reg("mainframe_casing", MAINFRAME_CASING);
    }
    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    public static final class ComputeCore extends MachineBlock<ComputeCoreBlockEntity> {
        public ComputeCore() { super(FabricBlockSettings.create().hardness(9F).luminance(12).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ComputeCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<ComputeCoreBlockEntity> getBlockEntityType() { return Alpha2bBlockEntities.COMPUTE_CORE; }
        @Nullable @Override protected BlockEntityTicker<ComputeCoreBlockEntity> getServerTicker() { return ComputeCoreBlockEntity::tick; }
    }
    public static final class ComputeCpu extends MachineBlock<ComputeCpuBlockEntity> {
        public ComputeCpu() { super(FabricBlockSettings.create().hardness(7F).luminance(6).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ComputeCpuBlockEntity(p,s); }
        @Override protected BlockEntityType<ComputeCpuBlockEntity> getBlockEntityType() { return Alpha2bBlockEntities.COMPUTE_CPU; }
        @Nullable @Override protected BlockEntityTicker<ComputeCpuBlockEntity> getServerTicker() { return ComputeCpuBlockEntity::tick; }
    }
    public static final class ComputeGpu extends MachineBlock<ComputeGpuBlockEntity> {
        public ComputeGpu() { super(FabricBlockSettings.create().hardness(7F).luminance(8).mapColor(MapColor.MAGENTA)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ComputeGpuBlockEntity(p,s); }
        @Override protected BlockEntityType<ComputeGpuBlockEntity> getBlockEntityType() { return Alpha2bBlockEntities.COMPUTE_GPU; }
        @Nullable @Override protected BlockEntityTicker<ComputeGpuBlockEntity> getServerTicker() { return ComputeGpuBlockEntity::tick; }
    }
    public static final class ComputeMemory extends MachineBlock<ComputeMemoryBlockEntity> {
        public ComputeMemory() { super(FabricBlockSettings.create().hardness(5F).luminance(4).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ComputeMemoryBlockEntity(p,s); }
        @Override protected BlockEntityType<ComputeMemoryBlockEntity> getBlockEntityType() { return Alpha2bBlockEntities.COMPUTE_MEMORY; }
        @Nullable @Override protected BlockEntityTicker<ComputeMemoryBlockEntity> getServerTicker() { return ComputeMemoryBlockEntity::tick; }
    }
    public static final class ProgramEncoder extends MachineBlock<ProgramEncoderBlockEntity> {
        public ProgramEncoder() { super(FabricBlockSettings.create().hardness(6F).luminance(7).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ProgramEncoderBlockEntity(p,s); }
        @Override protected BlockEntityType<ProgramEncoderBlockEntity> getBlockEntityType() { return Alpha2bBlockEntities.PROGRAM_ENCODER; }
        @Nullable @Override protected BlockEntityTicker<ProgramEncoderBlockEntity> getServerTicker() { return ProgramEncoderBlockEntity::tick; }
    }
    public static final class DataProcessor extends MachineBlock<DataProcessorBlockEntity> {
        public DataProcessor() { super(FabricBlockSettings.create().hardness(6F).luminance(8).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DataProcessorBlockEntity(p,s); }
        @Override protected BlockEntityType<DataProcessorBlockEntity> getBlockEntityType() { return Alpha2bBlockEntities.DATA_PROCESSOR; }
        @Nullable @Override protected BlockEntityTicker<DataProcessorBlockEntity> getServerTicker() { return DataProcessorBlockEntity::tick; }
    }
    public static final class DataAnalyzer extends MachineBlock<DataAnalyzerBlockEntity> {
        public DataAnalyzer() { super(FabricBlockSettings.create().hardness(5F).luminance(9).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DataAnalyzerBlockEntity(p,s); }
        @Override protected BlockEntityType<DataAnalyzerBlockEntity> getBlockEntityType() { return Alpha2bBlockEntities.DATA_ANALYZER; }
        @Nullable @Override protected BlockEntityTicker<DataAnalyzerBlockEntity> getServerTicker() { return DataAnalyzerBlockEntity::tick; }
    }
    public static final class AutomataCore extends MachineBlock<AutomataCoreBlockEntity> {
        public AutomataCore() { super(FabricBlockSettings.create().hardness(8F).luminance(10).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AutomataCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<AutomataCoreBlockEntity> getBlockEntityType() { return Alpha2bBlockEntities.AUTOMATA_CORE; }
        @Nullable @Override protected BlockEntityTicker<AutomataCoreBlockEntity> getServerTicker() { return AutomataCoreBlockEntity::tick; }
    }
    public static final class RobotBrain extends MachineBlock<RobotBrainBlockEntity> {
        public RobotBrain() { super(FabricBlockSettings.create().hardness(8F).luminance(11).mapColor(MapColor.MAGENTA)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RobotBrainBlockEntity(p,s); }
        @Override protected BlockEntityType<RobotBrainBlockEntity> getBlockEntityType() { return Alpha2bBlockEntities.ROBOT_BRAIN; }
        @Nullable @Override protected BlockEntityTicker<RobotBrainBlockEntity> getServerTicker() { return RobotBrainBlockEntity::tick; }
    }
    public static final class QuantumProcessor extends MachineBlock<QuantumProcessorBlockEntity> {
        public QuantumProcessor() { super(FabricBlockSettings.create().hardness(12F).luminance(15).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new QuantumProcessorBlockEntity(p,s); }
        @Override protected BlockEntityType<QuantumProcessorBlockEntity> getBlockEntityType() { return Alpha2bBlockEntities.QUANTUM_PROCESSOR; }
        @Nullable @Override protected BlockEntityTicker<QuantumProcessorBlockEntity> getServerTicker() { return QuantumProcessorBlockEntity::tick; }
    }
}

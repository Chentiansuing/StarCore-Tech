package com.owner.techdemo.alpha2c;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha2c.entity.*;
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

/** Alpha2 build103a 量子存储与物质压缩 - 10 功能块 + 23 部件。纯科技。 */
public final class Alpha2cBlocks {
    // 10 功能块
    public static final Block QUANTUM_STORAGE_CORE = new QuantumStorageCore();
    public static final Block QUANTUM_DRIVE = new QuantumDrive();
    public static final Block QUANTUM_ENTANGLER = new QuantumEntangler();
    public static final Block MATTER_COMPRESSOR = new MatterCompressor();
    public static final Block VOID_COMPRESSOR = new VoidCompressor();
    public static final Block DIMENSIONAL_SILO = new DimensionalSilo();
    public static final Block SINGULARITY_CORE = new SingularityCore();
    public static final Block SPATIAL_ANCHOR = new SpatialAnchor();
    public static final Block PHASE_REGULATOR = new PhaseRegulator();
    public static final Block QUANTUM_TERMINAL = new QuantumTerminal();

    // 量子存储部件
    public static final Block QUANTUM_CELL_1M = simple(6F, MapColor.CYAN);
    public static final Block QUANTUM_CELL_4M = simple(7F, MapColor.BLUE);
    public static final Block QUANTUM_CELL_16M = simple(8F, MapColor.PURPLE);
    public static final Block QUANTUM_INTERFACE = simple(6F, MapColor.LIGHT_BLUE);
    public static final Block QUANTUM_RELAY = simple(5F, MapColor.MAGENTA);
    public static final Block QUANTUM_LOCK = simple(8F, MapColor.BLUE);
    public static final Block MAINFRAME_CORE = new Block(FabricBlockSettings.create().hardness(12F).luminance(15).mapColor(MapColor.CYAN));

    // 压缩/物质
    public static final Block COMPRESSION_CHAMBER = simple(8F, MapColor.GRAY);
    public static final Block COMPRESSION_FIELD = new Block(FabricBlockSettings.create().hardness(4F).luminance(9).mapColor(MapColor.PURPLE));
    public static final Block COMPRESSION_MATRIX = simple(9F, MapColor.BLUE);
    public static final Block DENSE_BLOCK = simple(12F, MapColor.STONE_GRAY);
    public static final Block MATTER_DECOMPRESSOR = simple(8F, MapColor.ORANGE);
    public static final Block MATTER_SCANNER = new Block(FabricBlockSettings.create().hardness(5F).luminance(10).mapColor(MapColor.CYAN));

    // 虚空/奇点
    public static final Block VOID_EXTRACTOR_MK2 = simple(10F, MapColor.BLACK);
    public static final Block VOID_STORAGE = simple(9F, MapColor.PURPLE);
    public static final Block SINGULARITY_CONTAINMENT = new Block(FabricBlockSettings.create().hardness(14F).luminance(12).mapColor(MapColor.BLACK));
    public static final Block SINGULARITY_GENERATOR = simple(12F, MapColor.MAGENTA);

    // 空间/相位
    public static final Block SPATIAL_LOCKER = simple(8F, MapColor.BLUE);
    public static final Block SPATIAL_STORAGE = simple(9F, MapColor.LIGHT_BLUE);
    public static final Block PHASE_SHIFT_CORE = new Block(FabricBlockSettings.create().hardness(10F).luminance(13).mapColor(MapColor.PURPLE));
    public static final Block PHASE_STORAGE = simple(8F, MapColor.MAGENTA);

    // 无限存储
    public static final Block INFINITE_CHEST = simple(10F, MapColor.GOLD);
    public static final Block INFINITE_TANK = simple(10F, MapColor.BLUE);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("quantum_storage_core", QUANTUM_STORAGE_CORE); reg("quantum_drive", QUANTUM_DRIVE);
        reg("quantum_entangler", QUANTUM_ENTANGLER); reg("matter_compressor", MATTER_COMPRESSOR);
        reg("void_compressor", VOID_COMPRESSOR); reg("dimensional_silo", DIMENSIONAL_SILO);
        reg("singularity_core", SINGULARITY_CORE); reg("spatial_anchor", SPATIAL_ANCHOR);
        reg("phase_regulator", PHASE_REGULATOR); reg("quantum_terminal", QUANTUM_TERMINAL);
        reg("quantum_cell_1m", QUANTUM_CELL_1M); reg("quantum_cell_4m", QUANTUM_CELL_4M);
        reg("quantum_cell_16m", QUANTUM_CELL_16M); reg("quantum_interface", QUANTUM_INTERFACE);
        reg("quantum_relay", QUANTUM_RELAY); reg("quantum_lock", QUANTUM_LOCK);
        reg("mainframe_core", MAINFRAME_CORE);
        reg("compression_chamber", COMPRESSION_CHAMBER); reg("compression_field", COMPRESSION_FIELD);
        reg("compression_matrix", COMPRESSION_MATRIX); reg("dense_block", DENSE_BLOCK);
        reg("matter_decompressor", MATTER_DECOMPRESSOR); reg("matter_scanner", MATTER_SCANNER);
        reg("void_extractor_mk2", VOID_EXTRACTOR_MK2); reg("void_storage", VOID_STORAGE);
        reg("singularity_containment", SINGULARITY_CONTAINMENT); reg("singularity_generator", SINGULARITY_GENERATOR);
        reg("spatial_locker", SPATIAL_LOCKER); reg("spatial_storage", SPATIAL_STORAGE);
        reg("phase_shift_core", PHASE_SHIFT_CORE); reg("phase_storage", PHASE_STORAGE);
        reg("infinite_chest", INFINITE_CHEST); reg("infinite_tank", INFINITE_TANK);
    }
    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    public static final class QuantumStorageCore extends MachineBlock<QuantumStorageCoreBlockEntity> {
        public QuantumStorageCore() { super(FabricBlockSettings.create().hardness(12F).luminance(15).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new QuantumStorageCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<QuantumStorageCoreBlockEntity> getBlockEntityType() { return Alpha2cBlockEntities.QUANTUM_STORAGE_CORE; }
        @Nullable @Override protected BlockEntityTicker<QuantumStorageCoreBlockEntity> getServerTicker() { return QuantumStorageCoreBlockEntity::tick; }
    }
    public static final class QuantumDrive extends MachineBlock<QuantumDriveBlockEntity> {
        public QuantumDrive() { super(FabricBlockSettings.create().hardness(9F).luminance(9).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new QuantumDriveBlockEntity(p,s); }
        @Override protected BlockEntityType<QuantumDriveBlockEntity> getBlockEntityType() { return Alpha2cBlockEntities.QUANTUM_DRIVE; }
        @Nullable @Override protected BlockEntityTicker<QuantumDriveBlockEntity> getServerTicker() { return QuantumDriveBlockEntity::tick; }
    }
    public static final class QuantumEntangler extends MachineBlock<QuantumEntanglerBlockEntity> {
        public QuantumEntangler() { super(FabricBlockSettings.create().hardness(10F).luminance(11).mapColor(MapColor.MAGENTA)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new QuantumEntanglerBlockEntity(p,s); }
        @Override protected BlockEntityType<QuantumEntanglerBlockEntity> getBlockEntityType() { return Alpha2cBlockEntities.QUANTUM_ENTANGLER; }
        @Nullable @Override protected BlockEntityTicker<QuantumEntanglerBlockEntity> getServerTicker() { return QuantumEntanglerBlockEntity::tick; }
    }
    public static final class MatterCompressor extends MachineBlock<MatterCompressorBlockEntity> {
        public MatterCompressor() { super(FabricBlockSettings.create().hardness(10F).luminance(8).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new MatterCompressorBlockEntity(p,s); }
        @Override protected BlockEntityType<MatterCompressorBlockEntity> getBlockEntityType() { return Alpha2cBlockEntities.MATTER_COMPRESSOR; }
        @Nullable @Override protected BlockEntityTicker<MatterCompressorBlockEntity> getServerTicker() { return MatterCompressorBlockEntity::tick; }
    }
    public static final class VoidCompressor extends MachineBlock<VoidCompressorBlockEntity> {
        public VoidCompressor() { super(FabricBlockSettings.create().hardness(11F).luminance(6).mapColor(MapColor.BLACK)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new VoidCompressorBlockEntity(p,s); }
        @Override protected BlockEntityType<VoidCompressorBlockEntity> getBlockEntityType() { return Alpha2cBlockEntities.VOID_COMPRESSOR; }
        @Nullable @Override protected BlockEntityTicker<VoidCompressorBlockEntity> getServerTicker() { return VoidCompressorBlockEntity::tick; }
    }
    public static final class DimensionalSilo extends MachineBlock<DimensionalSiloBlockEntity> {
        public DimensionalSilo() { super(FabricBlockSettings.create().hardness(12F).luminance(10).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DimensionalSiloBlockEntity(p,s); }
        @Override protected BlockEntityType<DimensionalSiloBlockEntity> getBlockEntityType() { return Alpha2cBlockEntities.DIMENSIONAL_SILO; }
        @Nullable @Override protected BlockEntityTicker<DimensionalSiloBlockEntity> getServerTicker() { return DimensionalSiloBlockEntity::tick; }
    }
    public static final class SingularityCore extends MachineBlock<SingularityCoreBlockEntity> {
        public SingularityCore() { super(FabricBlockSettings.create().hardness(14F).luminance(15).mapColor(MapColor.BLACK)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SingularityCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<SingularityCoreBlockEntity> getBlockEntityType() { return Alpha2cBlockEntities.SINGULARITY_CORE; }
        @Nullable @Override protected BlockEntityTicker<SingularityCoreBlockEntity> getServerTicker() { return SingularityCoreBlockEntity::tick; }
    }
    public static final class SpatialAnchor extends MachineBlock<SpatialAnchorBlockEntity> {
        public SpatialAnchor() { super(FabricBlockSettings.create().hardness(10F).luminance(9).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SpatialAnchorBlockEntity(p,s); }
        @Override protected BlockEntityType<SpatialAnchorBlockEntity> getBlockEntityType() { return Alpha2cBlockEntities.SPATIAL_ANCHOR; }
        @Nullable @Override protected BlockEntityTicker<SpatialAnchorBlockEntity> getServerTicker() { return SpatialAnchorBlockEntity::tick; }
    }
    public static final class PhaseRegulator extends MachineBlock<PhaseRegulatorBlockEntity> {
        public PhaseRegulator() { super(FabricBlockSettings.create().hardness(9F).luminance(11).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PhaseRegulatorBlockEntity(p,s); }
        @Override protected BlockEntityType<PhaseRegulatorBlockEntity> getBlockEntityType() { return Alpha2cBlockEntities.PHASE_REGULATOR; }
        @Nullable @Override protected BlockEntityTicker<PhaseRegulatorBlockEntity> getServerTicker() { return PhaseRegulatorBlockEntity::tick; }
    }
    public static final class QuantumTerminal extends MachineBlock<QuantumTerminalBlockEntity> {
        public QuantumTerminal() { super(FabricBlockSettings.create().hardness(6F).luminance(12).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new QuantumTerminalBlockEntity(p,s); }
        @Override protected BlockEntityType<QuantumTerminalBlockEntity> getBlockEntityType() { return Alpha2cBlockEntities.QUANTUM_TERMINAL; }
        @Nullable @Override protected BlockEntityTicker<QuantumTerminalBlockEntity> getServerTicker() { return QuantumTerminalBlockEntity::tick; }
    }
}

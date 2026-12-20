package com.owner.techdemo.quantum13;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.quantum13.entity.*;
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

/** 1.3 Prototype 2 — Quantum Computing. Pure tech. */
public final class Quantum13Blocks {
    public static final Block QUANTUM_CORE = new QuantumCoreBlock();
    public static final Block QUANTUM_PROCESSOR = new QuantumProcessorBlock();
    public static final Block ENTANGLEMENT_GENERATOR = new EntanglementGeneratorBlock();
    public static final Block MATTER_COMPRESSOR = new MatterCompressorBlock();
    public static final Block QUANTUM_SCANNER = new QuantumScannerBlock();
    public static final Block QUANTUM_STORAGE = new QuantumStorageBlock();
    public static final Block QUANTUM_DUST = simple(6.0F, MapColor.PURPLE);
    public static final Block QUANTUM_INGOT = simple(7.0F, MapColor.MAGENTA);
    public static final Block QUANTUM_LENS = simple(8.0F, MapColor.CYAN);
    private static Block simple(float h, MapColor c) { return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c)); }
    public static void register() {
        reg("quantum_core", QUANTUM_CORE);
        reg("q13_quantum_processor", QUANTUM_PROCESSOR);
        reg("entanglement_generator", ENTANGLEMENT_GENERATOR);
        reg("q13_matter_compressor", MATTER_COMPRESSOR);
        reg("quantum_scanner", QUANTUM_SCANNER);
        reg("q13_quantum_storage", QUANTUM_STORAGE);
        reg("quantum_dust", QUANTUM_DUST);
        reg("quantum_ingot", QUANTUM_INGOT);
        reg("quantum_lens", QUANTUM_LENS);
    }
    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    public static final class QuantumCoreBlock extends MachineBlock<QuantumCoreBlockEntity> {
        public QuantumCoreBlock() { super(FabricBlockSettings.create().hardness(8.0F).luminance(10).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new QuantumCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<QuantumCoreBlockEntity> getBlockEntityType() { return Quantum13BlockEntities.QUANTUM_CORE; }
        @Nullable @Override protected BlockEntityTicker<QuantumCoreBlockEntity> getServerTicker() { return QuantumCoreBlockEntity::tick; }
    }

    public static final class QuantumProcessorBlock extends MachineBlock<QuantumProcessorBlockEntity> {
        public QuantumProcessorBlock() { super(FabricBlockSettings.create().hardness(9.0F).luminance(12).mapColor(MapColor.MAGENTA)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new QuantumProcessorBlockEntity(p,s); }
        @Override protected BlockEntityType<QuantumProcessorBlockEntity> getBlockEntityType() { return Quantum13BlockEntities.QUANTUM_PROCESSOR; }
        @Nullable @Override protected BlockEntityTicker<QuantumProcessorBlockEntity> getServerTicker() { return QuantumProcessorBlockEntity::tick; }
    }

    public static final class EntanglementGeneratorBlock extends MachineBlock<EntanglementGeneratorBlockEntity> {
        public EntanglementGeneratorBlock() { super(FabricBlockSettings.create().hardness(10.0F).luminance(14).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new EntanglementGeneratorBlockEntity(p,s); }
        @Override protected BlockEntityType<EntanglementGeneratorBlockEntity> getBlockEntityType() { return Quantum13BlockEntities.ENTANGLEMENT_GENERATOR; }
        @Nullable @Override protected BlockEntityTicker<EntanglementGeneratorBlockEntity> getServerTicker() { return EntanglementGeneratorBlockEntity::tick; }
    }

    public static final class MatterCompressorBlock extends MachineBlock<MatterCompressorBlockEntity> {
        public MatterCompressorBlock() { super(FabricBlockSettings.create().hardness(9.0F).luminance(8).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new MatterCompressorBlockEntity(p,s); }
        @Override protected BlockEntityType<MatterCompressorBlockEntity> getBlockEntityType() { return Quantum13BlockEntities.MATTER_COMPRESSOR; }
        @Nullable @Override protected BlockEntityTicker<MatterCompressorBlockEntity> getServerTicker() { return MatterCompressorBlockEntity::tick; }
    }

    public static final class QuantumScannerBlock extends MachineBlock<QuantumScannerBlockEntity> {
        public QuantumScannerBlock() { super(FabricBlockSettings.create().hardness(7.0F).luminance(6).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new QuantumScannerBlockEntity(p,s); }
        @Override protected BlockEntityType<QuantumScannerBlockEntity> getBlockEntityType() { return Quantum13BlockEntities.QUANTUM_SCANNER; }
        @Nullable @Override protected BlockEntityTicker<QuantumScannerBlockEntity> getServerTicker() { return QuantumScannerBlockEntity::tick; }
    }

    public static final class QuantumStorageBlock extends MachineBlock<QuantumStorageBlockEntity> {
        public QuantumStorageBlock() { super(FabricBlockSettings.create().hardness(8.0F).luminance(9).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new QuantumStorageBlockEntity(p,s); }
        @Override protected BlockEntityType<QuantumStorageBlockEntity> getBlockEntityType() { return Quantum13BlockEntities.QUANTUM_STORAGE; }
        @Nullable @Override protected BlockEntityTicker<QuantumStorageBlockEntity> getServerTicker() { return QuantumStorageBlockEntity::tick; }
    }
    private Quantum13Blocks() {}
}

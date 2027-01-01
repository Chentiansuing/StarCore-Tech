/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings
 *  net.minecraft.item.BlockItem
 *  net.minecraft.item.Item.Settings
 *  net.minecraft.block.Block
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.registry.Registry
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.entity.BlockEntityType
 *  net.minecraft.block.BlockState
 *  net.minecraft.util.Identifier
 *  net.minecraft.block.MapColor
 *  net.minecraft.block.AbstractBlock.Settings
 *  net.minecraft.block.entity.BlockEntityTicker
 *  net.minecraft.registry.Registries
 *  org.jetbrains.annotations.Nullable
 */
package com.owner.techdemo.quantum13;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.quantum13.Quantum13BlockEntities;
import com.owner.techdemo.quantum13.entity.EntanglementGeneratorBlockEntity;
import com.owner.techdemo.quantum13.entity.MatterCompressorBlockEntity;
import com.owner.techdemo.quantum13.entity.QuantumCoreBlockEntity;
import com.owner.techdemo.quantum13.entity.QuantumProcessorBlockEntity;
import com.owner.techdemo.quantum13.entity.QuantumScannerBlockEntity;
import com.owner.techdemo.quantum13.entity.QuantumStorageBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;
import net.minecraft.block.MapColor;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import org.jetbrains.annotations.Nullable;

public final class Quantum13Blocks {
    public static final net.minecraft.block.Block QUANTUM_CORE = new QuantumCoreBlock();
    public static final net.minecraft.block.Block QUANTUM_PROCESSOR = new QuantumProcessorBlock();
    public static final net.minecraft.block.Block ENTANGLEMENT_GENERATOR = new EntanglementGeneratorBlock();
    public static final net.minecraft.block.Block MATTER_COMPRESSOR = new MatterCompressorBlock();
    public static final net.minecraft.block.Block QUANTUM_SCANNER = new QuantumScannerBlock();
    public static final net.minecraft.block.Block QUANTUM_STORAGE = new QuantumStorageBlock();
    public static final net.minecraft.block.Block QUANTUM_DUST = Quantum13Blocks.simple(6.0f, net.minecraft.block.MapColor.PURPLE);
    public static final net.minecraft.block.Block QUANTUM_INGOT = Quantum13Blocks.simple(7.0f, net.minecraft.block.MapColor.MAGENTA);
    public static final net.minecraft.block.Block QUANTUM_LENS = Quantum13Blocks.simple(8.0f, net.minecraft.block.MapColor.CYAN);

    private static net.minecraft.block.Block simple(float h, net.minecraft.block.MapColor c) {
        return new net.minecraft.block.Block((net.minecraft.block.AbstractBlock.Settings)FabricBlockSettings.create().hardness(h).resistance(h * 2.0f).mapColor(c));
    }

    public static void register() {
        Quantum13Blocks.reg("quantum_core", QUANTUM_CORE);
        Quantum13Blocks.reg("q13_quantum_processor", QUANTUM_PROCESSOR);
        Quantum13Blocks.reg("entanglement_generator", ENTANGLEMENT_GENERATOR);
        Quantum13Blocks.reg("q13_matter_compressor", MATTER_COMPRESSOR);
        Quantum13Blocks.reg("quantum_scanner", QUANTUM_SCANNER);
        Quantum13Blocks.reg("q13_quantum_storage", QUANTUM_STORAGE);
        Quantum13Blocks.reg("quantum_dust", QUANTUM_DUST);
        Quantum13Blocks.reg("quantum_ingot", QUANTUM_INGOT);
        Quantum13Blocks.reg("quantum_lens", QUANTUM_LENS);
    }

    private static void reg(String id, net.minecraft.block.Block block) {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)block);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private Quantum13Blocks() {
    }

    public static final class QuantumCoreBlock
    extends MachineBlock<QuantumCoreBlockEntity> {
        public QuantumCoreBlock() {
            super(FabricBlockSettings.create().hardness(8.0f).luminance(10).mapColor(net.minecraft.block.MapColor.PURPLE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new QuantumCoreBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<QuantumCoreBlockEntity> getBlockEntityType() {
            return Quantum13BlockEntities.QUANTUM_CORE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<QuantumCoreBlockEntity> getServerTicker() {
            return QuantumCoreBlockEntity::tick;
        }
    }

    public static final class QuantumProcessorBlock
    extends MachineBlock<QuantumProcessorBlockEntity> {
        public QuantumProcessorBlock() {
            super(FabricBlockSettings.create().hardness(9.0f).luminance(12).mapColor(net.minecraft.block.MapColor.MAGENTA));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new QuantumProcessorBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<QuantumProcessorBlockEntity> getBlockEntityType() {
            return Quantum13BlockEntities.QUANTUM_PROCESSOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<QuantumProcessorBlockEntity> getServerTicker() {
            return QuantumProcessorBlockEntity::tick;
        }
    }

    public static final class EntanglementGeneratorBlock
    extends MachineBlock<EntanglementGeneratorBlockEntity> {
        public EntanglementGeneratorBlock() {
            super(FabricBlockSettings.create().hardness(10.0f).luminance(14).mapColor(net.minecraft.block.MapColor.BLUE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new EntanglementGeneratorBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<EntanglementGeneratorBlockEntity> getBlockEntityType() {
            return Quantum13BlockEntities.ENTANGLEMENT_GENERATOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<EntanglementGeneratorBlockEntity> getServerTicker() {
            return EntanglementGeneratorBlockEntity::tick;
        }
    }

    public static final class MatterCompressorBlock
    extends MachineBlock<MatterCompressorBlockEntity> {
        public MatterCompressorBlock() {
            super(FabricBlockSettings.create().hardness(9.0f).luminance(8).mapColor(net.minecraft.block.MapColor.GRAY));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new MatterCompressorBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<MatterCompressorBlockEntity> getBlockEntityType() {
            return Quantum13BlockEntities.MATTER_COMPRESSOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<MatterCompressorBlockEntity> getServerTicker() {
            return MatterCompressorBlockEntity::tick;
        }
    }

    public static final class QuantumScannerBlock
    extends MachineBlock<QuantumScannerBlockEntity> {
        public QuantumScannerBlock() {
            super(FabricBlockSettings.create().hardness(7.0f).luminance(6).mapColor(net.minecraft.block.MapColor.CYAN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new QuantumScannerBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<QuantumScannerBlockEntity> getBlockEntityType() {
            return Quantum13BlockEntities.QUANTUM_SCANNER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<QuantumScannerBlockEntity> getServerTicker() {
            return QuantumScannerBlockEntity::tick;
        }
    }

    public static final class QuantumStorageBlock
    extends MachineBlock<QuantumStorageBlockEntity> {
        public QuantumStorageBlock() {
            super(FabricBlockSettings.create().hardness(8.0f).luminance(9).mapColor(net.minecraft.block.MapColor.PURPLE));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new QuantumStorageBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<QuantumStorageBlockEntity> getBlockEntityType() {
            return Quantum13BlockEntities.QUANTUM_STORAGE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<QuantumStorageBlockEntity> getServerTicker() {
            return QuantumStorageBlockEntity::tick;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.registry.Registry
 *  net.minecraft.block.entity.BlockEntityType
 *  net.minecraft.block.entity.BlockEntityType.Builder
 *  net.minecraft.util.Identifier
 *  net.minecraft.registry.Registries
 */
package com.owner.techdemo.quantum13;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.quantum13.Quantum13Blocks;
import com.owner.techdemo.quantum13.entity.EntanglementGeneratorBlockEntity;
import com.owner.techdemo.quantum13.entity.MatterCompressorBlockEntity;
import com.owner.techdemo.quantum13.entity.QuantumCoreBlockEntity;
import com.owner.techdemo.quantum13.entity.QuantumProcessorBlockEntity;
import com.owner.techdemo.quantum13.entity.QuantumScannerBlockEntity;
import com.owner.techdemo.quantum13.entity.QuantumStorageBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public final class Quantum13BlockEntities {
    public static final net.minecraft.block.entity.BlockEntityType<QuantumCoreBlockEntity> QUANTUM_CORE = net.minecraft.block.entity.BlockEntityType.Builder.create(QuantumCoreBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Quantum13Blocks.QUANTUM_CORE}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<QuantumProcessorBlockEntity> QUANTUM_PROCESSOR = net.minecraft.block.entity.BlockEntityType.Builder.create(QuantumProcessorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Quantum13Blocks.QUANTUM_PROCESSOR}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<EntanglementGeneratorBlockEntity> ENTANGLEMENT_GENERATOR = net.minecraft.block.entity.BlockEntityType.Builder.create(EntanglementGeneratorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Quantum13Blocks.ENTANGLEMENT_GENERATOR}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<MatterCompressorBlockEntity> MATTER_COMPRESSOR = net.minecraft.block.entity.BlockEntityType.Builder.create(MatterCompressorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Quantum13Blocks.MATTER_COMPRESSOR}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<QuantumScannerBlockEntity> QUANTUM_SCANNER = net.minecraft.block.entity.BlockEntityType.Builder.create(QuantumScannerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Quantum13Blocks.QUANTUM_SCANNER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<QuantumStorageBlockEntity> QUANTUM_STORAGE = net.minecraft.block.entity.BlockEntityType.Builder.create(QuantumStorageBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Quantum13Blocks.QUANTUM_STORAGE}).build(null);

    public static void register() {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("quantum_core"), QUANTUM_CORE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("q13_quantum_processor"), QUANTUM_PROCESSOR);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("entanglement_generator"), ENTANGLEMENT_GENERATOR);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("q13_matter_compressor"), MATTER_COMPRESSOR);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("quantum_scanner"), QUANTUM_SCANNER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("q13_quantum_storage"), QUANTUM_STORAGE);
    }

    private Quantum13BlockEntities() {
    }
}


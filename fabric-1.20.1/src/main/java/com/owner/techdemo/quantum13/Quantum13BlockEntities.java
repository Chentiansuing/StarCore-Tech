package com.owner.techdemo.quantum13;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.quantum13.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Prototype 2 — quantum BE registration */
public final class Quantum13BlockEntities {
    public static final BlockEntityType<QuantumCoreBlockEntity> QUANTUM_CORE =
        BlockEntityType.Builder.create(QuantumCoreBlockEntity::new, Quantum13Blocks.QUANTUM_CORE).build(null);
    public static final BlockEntityType<QuantumProcessorBlockEntity> QUANTUM_PROCESSOR =
        BlockEntityType.Builder.create(QuantumProcessorBlockEntity::new, Quantum13Blocks.QUANTUM_PROCESSOR).build(null);
    public static final BlockEntityType<EntanglementGeneratorBlockEntity> ENTANGLEMENT_GENERATOR =
        BlockEntityType.Builder.create(EntanglementGeneratorBlockEntity::new, Quantum13Blocks.ENTANGLEMENT_GENERATOR).build(null);
    public static final BlockEntityType<MatterCompressorBlockEntity> MATTER_COMPRESSOR =
        BlockEntityType.Builder.create(MatterCompressorBlockEntity::new, Quantum13Blocks.MATTER_COMPRESSOR).build(null);
    public static final BlockEntityType<QuantumScannerBlockEntity> QUANTUM_SCANNER =
        BlockEntityType.Builder.create(QuantumScannerBlockEntity::new, Quantum13Blocks.QUANTUM_SCANNER).build(null);
    public static final BlockEntityType<QuantumStorageBlockEntity> QUANTUM_STORAGE =
        BlockEntityType.Builder.create(QuantumStorageBlockEntity::new, Quantum13Blocks.QUANTUM_STORAGE).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("quantum_core"), QUANTUM_CORE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("q13_quantum_processor"), QUANTUM_PROCESSOR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("entanglement_generator"), ENTANGLEMENT_GENERATOR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("q13_matter_compressor"), MATTER_COMPRESSOR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("quantum_scanner"), QUANTUM_SCANNER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("q13_quantum_storage"), QUANTUM_STORAGE);
    }
    private Quantum13BlockEntities() {}
}

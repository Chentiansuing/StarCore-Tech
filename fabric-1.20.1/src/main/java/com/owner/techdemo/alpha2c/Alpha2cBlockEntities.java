package com.owner.techdemo.alpha2c;

import com.owner.techdemo.alpha2c.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Alpha2 build103a 量子存储方块实体注册 */
public final class Alpha2cBlockEntities {
    public static final BlockEntityType<QuantumStorageCoreBlockEntity> QUANTUM_STORAGE_CORE =
            BlockEntityType.Builder.create(QuantumStorageCoreBlockEntity::new, Alpha2cBlocks.QUANTUM_STORAGE_CORE).build(null);
    public static final BlockEntityType<QuantumDriveBlockEntity> QUANTUM_DRIVE =
            BlockEntityType.Builder.create(QuantumDriveBlockEntity::new, Alpha2cBlocks.QUANTUM_DRIVE).build(null);
    public static final BlockEntityType<QuantumEntanglerBlockEntity> QUANTUM_ENTANGLER =
            BlockEntityType.Builder.create(QuantumEntanglerBlockEntity::new, Alpha2cBlocks.QUANTUM_ENTANGLER).build(null);
    public static final BlockEntityType<MatterCompressorBlockEntity> MATTER_COMPRESSOR =
            BlockEntityType.Builder.create(MatterCompressorBlockEntity::new, Alpha2cBlocks.MATTER_COMPRESSOR).build(null);
    public static final BlockEntityType<VoidCompressorBlockEntity> VOID_COMPRESSOR =
            BlockEntityType.Builder.create(VoidCompressorBlockEntity::new, Alpha2cBlocks.VOID_COMPRESSOR).build(null);
    public static final BlockEntityType<DimensionalSiloBlockEntity> DIMENSIONAL_SILO =
            BlockEntityType.Builder.create(DimensionalSiloBlockEntity::new, Alpha2cBlocks.DIMENSIONAL_SILO).build(null);
    public static final BlockEntityType<SingularityCoreBlockEntity> SINGULARITY_CORE =
            BlockEntityType.Builder.create(SingularityCoreBlockEntity::new, Alpha2cBlocks.SINGULARITY_CORE).build(null);
    public static final BlockEntityType<SpatialAnchorBlockEntity> SPATIAL_ANCHOR =
            BlockEntityType.Builder.create(SpatialAnchorBlockEntity::new, Alpha2cBlocks.SPATIAL_ANCHOR).build(null);
    public static final BlockEntityType<PhaseRegulatorBlockEntity> PHASE_REGULATOR =
            BlockEntityType.Builder.create(PhaseRegulatorBlockEntity::new, Alpha2cBlocks.PHASE_REGULATOR).build(null);
    public static final BlockEntityType<QuantumTerminalBlockEntity> QUANTUM_TERMINAL =
            BlockEntityType.Builder.create(QuantumTerminalBlockEntity::new, Alpha2cBlocks.QUANTUM_TERMINAL).build(null);

    public static void register() {
        reg("quantum_storage_core", QUANTUM_STORAGE_CORE); reg("quantum_drive", QUANTUM_DRIVE);
        reg("quantum_entangler", QUANTUM_ENTANGLER); reg("matter_compressor", MATTER_COMPRESSOR);
        reg("void_compressor", VOID_COMPRESSOR); reg("dimensional_silo", DIMENSIONAL_SILO);
        reg("singularity_core", SINGULARITY_CORE); reg("spatial_anchor", SPATIAL_ANCHOR);
        reg("phase_regulator", PHASE_REGULATOR); reg("quantum_terminal", QUANTUM_TERMINAL);
    }
    private static void reg(String id, BlockEntityType<?> t) { Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t); }
    private Alpha2cBlockEntities() {}
}

package com.owner.techdemo.alpha2b;

import com.owner.techdemo.alpha2b.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Alpha2 build51a 计算机方块实体注册 */
public final class Alpha2bBlockEntities {
    public static final BlockEntityType<ComputeCoreBlockEntity> COMPUTE_CORE =
            BlockEntityType.Builder.create(ComputeCoreBlockEntity::new, Alpha2bBlocks.COMPUTE_CORE).build(null);
    public static final BlockEntityType<ComputeCpuBlockEntity> COMPUTE_CPU =
            BlockEntityType.Builder.create(ComputeCpuBlockEntity::new, Alpha2bBlocks.COMPUTE_CPU).build(null);
    public static final BlockEntityType<ComputeGpuBlockEntity> COMPUTE_GPU =
            BlockEntityType.Builder.create(ComputeGpuBlockEntity::new, Alpha2bBlocks.COMPUTE_GPU).build(null);
    public static final BlockEntityType<ComputeMemoryBlockEntity> COMPUTE_MEMORY =
            BlockEntityType.Builder.create(ComputeMemoryBlockEntity::new, Alpha2bBlocks.COMPUTE_MEMORY).build(null);
    public static final BlockEntityType<ProgramEncoderBlockEntity> PROGRAM_ENCODER =
            BlockEntityType.Builder.create(ProgramEncoderBlockEntity::new, Alpha2bBlocks.PROGRAM_ENCODER).build(null);
    public static final BlockEntityType<DataProcessorBlockEntity> DATA_PROCESSOR =
            BlockEntityType.Builder.create(DataProcessorBlockEntity::new, Alpha2bBlocks.DATA_PROCESSOR).build(null);
    public static final BlockEntityType<DataAnalyzerBlockEntity> DATA_ANALYZER =
            BlockEntityType.Builder.create(DataAnalyzerBlockEntity::new, Alpha2bBlocks.DATA_ANALYZER).build(null);
    public static final BlockEntityType<AutomataCoreBlockEntity> AUTOMATA_CORE =
            BlockEntityType.Builder.create(AutomataCoreBlockEntity::new, Alpha2bBlocks.AUTOMATA_CORE).build(null);
    public static final BlockEntityType<RobotBrainBlockEntity> ROBOT_BRAIN =
            BlockEntityType.Builder.create(RobotBrainBlockEntity::new, Alpha2bBlocks.ROBOT_BRAIN).build(null);
    public static final BlockEntityType<QuantumProcessorBlockEntity> QUANTUM_PROCESSOR =
            BlockEntityType.Builder.create(QuantumProcessorBlockEntity::new, Alpha2bBlocks.QUANTUM_PROCESSOR).build(null);

    public static void register() {
        reg("compute_core", COMPUTE_CORE); reg("compute_cpu", COMPUTE_CPU);
        reg("compute_gpu", COMPUTE_GPU); reg("compute_memory", COMPUTE_MEMORY);
        reg("program_encoder", PROGRAM_ENCODER); reg("data_processor", DATA_PROCESSOR);
        reg("data_analyzer", DATA_ANALYZER); reg("automata_core", AUTOMATA_CORE);
        reg("robot_brain", ROBOT_BRAIN); reg("quantum_processor", QUANTUM_PROCESSOR);
    }
    private static void reg(String id, BlockEntityType<?> t) { Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t); }
    private Alpha2bBlockEntities() {}
}

package com.owner.techdemo.alpha4;

import com.owner.techdemo.alpha4.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Alpha 4 方块实体注册 */
public final class Alpha4BlockEntities {

    private static final java.util.Map<String, BlockEntityType<ProcessorBlockEntity>> PROCESSOR_TYPES = new java.util.HashMap<>();
    private static BlockEntityType<ProcessorBlockEntity> processorType(String k) { return PROCESSOR_TYPES.get(k); }

    public static final BlockEntityType<FactoryCoreBlockEntity> FACTORY_CORE =
            BlockEntityType.Builder.create(FactoryCoreBlockEntity::new, Alpha4Blocks.FACTORY_CORE).build(null);
    public static final BlockEntityType<RoboticArmBlockEntity> ROBOTIC_ARM =
            BlockEntityType.Builder.create(RoboticArmBlockEntity::new, Alpha4Blocks.ROBOTIC_ARM).build(null);
    public static final BlockEntityType<ProcessorBlockEntity> CRUSHER_MK2 =
            BlockEntityType.Builder.create((p,s) -> new ProcessorBlockEntity(p,s,"crushing",processorType("crushing")), Alpha4Blocks.CRUSHER_MK2).build(null);
    public static final BlockEntityType<ProcessorBlockEntity> REFINERY =
            BlockEntityType.Builder.create((p,s) -> new ProcessorBlockEntity(p,s,"refining",processorType("refining")), Alpha4Blocks.REFINERY).build(null);
    public static final BlockEntityType<ProcessorBlockEntity> ASSEMBLER_MK2 =
            BlockEntityType.Builder.create((p,s) -> new ProcessorBlockEntity(p,s,"assembling",processorType("assembling")), Alpha4Blocks.ASSEMBLER_MK2).build(null);
    public static final BlockEntityType<VehicleChassisBlockEntity> VEHICLE_CHASSIS =
            BlockEntityType.Builder.create(VehicleChassisBlockEntity::new, Alpha4Blocks.VEHICLE_CHASSIS).build(null);
    public static final BlockEntityType<AutoBuilderBlockEntity> AUTO_BUILDER =
            BlockEntityType.Builder.create(AutoBuilderBlockEntity::new, Alpha4Blocks.AUTO_BUILDER).build(null);

    public static void register() {
        PROCESSOR_TYPES.put("crushing", CRUSHER_MK2);
        PROCESSOR_TYPES.put("refining", REFINERY);
        PROCESSOR_TYPES.put("assembling", ASSEMBLER_MK2);
        reg("factory_core", FACTORY_CORE);
        reg("robotic_arm", ROBOTIC_ARM);
        reg("crusher_mk2", CRUSHER_MK2);
        reg("refinery", REFINERY);
        reg("assembler_mk2", ASSEMBLER_MK2);
        reg("vehicle_chassis", VEHICLE_CHASSIS);
        reg("auto_builder", AUTO_BUILDER);
    }

    private static void reg(String id, BlockEntityType<?> t) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t);
    }

    private Alpha4BlockEntities() {}
}

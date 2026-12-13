package com.owner.techdemo.beta2;

import com.owner.techdemo.beta2.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Beta 2 方块实体注册 */
public final class Beta2BlockEntities {

    public static final BlockEntityType<EcoCoreBlockEntity> ECO_CORE =
            BlockEntityType.Builder.create(EcoCoreBlockEntity::new, Beta2Blocks.ECO_CORE).build(null);
    public static final BlockEntityType<BoostedProcessorBlockEntity> BOOSTED_PROCESSOR =
            BlockEntityType.Builder.create(BoostedProcessorBlockEntity::new, Beta2Blocks.BOOSTED_PROCESSOR).build(null);
    public static final BlockEntityType<DimensionAnchorBlockEntity> DIMENSION_ANCHOR =
            BlockEntityType.Builder.create(DimensionAnchorBlockEntity::new, Beta2Blocks.DIMENSION_ANCHOR).build(null);

    public static void register() {
        reg("eco_core", ECO_CORE);
        reg("boosted_processor", BOOSTED_PROCESSOR);
        reg("dimension_anchor", DIMENSION_ANCHOR);
    }

    private static void reg(String id, BlockEntityType<?> t) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t);
    }

    private Beta2BlockEntities() {}
}

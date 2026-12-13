package com.owner.techdemo.alpha1x;

import com.owner.techdemo.alpha1x.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.1 方块实体注册 */
public final class Alpha1xBlockEntities {

    public static final BlockEntityType<SmartFarmBlockEntity> SMART_FARM =
            BlockEntityType.Builder.create(SmartFarmBlockEntity::new, Alpha1xBlocks.SMART_FARM).build(null);
    public static final BlockEntityType<AiCoreBlockEntity> AI_CORE =
            BlockEntityType.Builder.create(AiCoreBlockEntity::new, Alpha1xBlocks.AI_CORE).build(null);
    public static final BlockEntityType<DronePadBlockEntity> DRONE_PAD =
            BlockEntityType.Builder.create(DronePadBlockEntity::new, Alpha1xBlocks.DRONE_PAD).build(null);

    public static void register() {
        reg("smart_farm", SMART_FARM);
        reg("ai_core", AI_CORE);
        reg("drone_pad", DRONE_PAD);
    }

    private static void reg(String id, BlockEntityType<?> t) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t);
    }

    private Alpha1xBlockEntities() {}
}

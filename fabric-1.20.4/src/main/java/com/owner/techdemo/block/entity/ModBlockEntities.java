package com.owner.techdemo.block.entity;

import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * 方块实体类型注册 - Demo 2。
 */
public final class ModBlockEntities {

    public static final BlockEntityType<TechCoreBlockEntity> TECH_CORE =
            BlockEntityType.Builder.create(TechCoreBlockEntity::new, TechDemo.TECH_CORE).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("tech_core"), TECH_CORE);
    }

    private ModBlockEntities() {
    }
}

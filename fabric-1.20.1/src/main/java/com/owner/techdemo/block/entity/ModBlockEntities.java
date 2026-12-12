package com.owner.techdemo.block.entity;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.ModBlocks;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * 全部方块实体类型注册（Demo 2 + Demo 3）。
 */
public final class ModBlockEntities {

    // Demo 2
    public static final BlockEntityType<TechCoreBlockEntity> TECH_CORE =
            BlockEntityType.Builder.create(TechCoreBlockEntity::new, TechDemo.TECH_CORE).build(null);

    // Demo 3
    public static final BlockEntityType<AdvancedHopperBlockEntity> ADVANCED_HOPPER =
            BlockEntityType.Builder.create(AdvancedHopperBlockEntity::new, ModBlocks.ADVANCED_HOPPER).build(null);
    public static final BlockEntityType<SharedChestBlockEntity> SHARED_CHEST =
            BlockEntityType.Builder.create(SharedChestBlockEntity::new, ModBlocks.SHARED_CHEST).build(null);
    public static final BlockEntityType<ConveyorBlockEntity> CONVEYOR =
            BlockEntityType.Builder.create(ConveyorBlockEntity::new, ModBlocks.CONVEYOR).build(null);
    public static final BlockEntityType<TeleporterBlockEntity> TELEPORTER =
            BlockEntityType.Builder.create(TeleporterBlockEntity::new, ModBlocks.TELEPORTER).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("tech_core"), TECH_CORE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("advanced_hopper"), ADVANCED_HOPPER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("shared_chest"), SHARED_CHEST);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("conveyor"), CONVEYOR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("teleporter"), TELEPORTER);
    }

    private ModBlockEntities() {
    }
}

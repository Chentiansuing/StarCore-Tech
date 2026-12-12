package com.owner.techdemo.pa1;

import com.owner.techdemo.pa1.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Pre-Alpha 1 方块实体类型注册 */
public final class PA1BlockEntities {

    public static final BlockEntityType<ItemViewerBlockEntity> ITEM_VIEWER =
            BlockEntityType.Builder.create(ItemViewerBlockEntity::new, PA1Blocks.ITEM_VIEWER).build(null);
    public static final BlockEntityType<AdvancedFurnaceBlockEntity> ADVANCED_FURNACE =
            BlockEntityType.Builder.create(AdvancedFurnaceBlockEntity::new, PA1Blocks.ADVANCED_FURNACE).build(null);
    public static final BlockEntityType<ExplosionGeneratorBlockEntity> EXPLOSION_GENERATOR =
            BlockEntityType.Builder.create(ExplosionGeneratorBlockEntity::new, PA1Blocks.EXPLOSION_GENERATOR).build(null);
    public static final BlockEntityType<MegaSharedChestBlockEntity> MEGA_CHEST =
            BlockEntityType.Builder.create(MegaSharedChestBlockEntity::new, PA1Blocks.MEGA_CHEST).build(null);
    public static final BlockEntityType<PowerStationBlockEntity> POWER_STATION =
            BlockEntityType.Builder.create(PowerStationBlockEntity::new, PA1Blocks.POWER_STATION).build(null);
    public static final BlockEntityType<HeaterBlockEntity> HEATER =
            BlockEntityType.Builder.create(HeaterBlockEntity::new, PA1Blocks.BLOCK_HEATER).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, com.owner.techdemo.TechDemo.id("item_viewer"), ITEM_VIEWER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, com.owner.techdemo.TechDemo.id("advanced_furnace"), ADVANCED_FURNACE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, com.owner.techdemo.TechDemo.id("explosion_generator"), EXPLOSION_GENERATOR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, com.owner.techdemo.TechDemo.id("mega_shared_chest"), MEGA_CHEST);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, com.owner.techdemo.TechDemo.id("power_station"), POWER_STATION);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, com.owner.techdemo.TechDemo.id("block_heater"), HEATER);
    }

    private PA1BlockEntities() {}
}

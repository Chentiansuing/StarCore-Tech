package com.owner.techdemo.block.entity;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.ModBlocks;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * 全部方块实体类型注册（Demo 2 + Demo 3 + Demo 4）。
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

    // Demo 4
    public static final BlockEntityType<LargeChestBlockEntity> LARGE_CHEST =
            BlockEntityType.Builder.create(LargeChestBlockEntity::new, ModBlocks.LARGE_CHEST).build(null);
    public static final BlockEntityType<BatteryBlockEntity> BATTERY_BASIC =
            BlockEntityType.Builder.create((pos, state) -> new BatteryBlockEntity(pos, state,
                    com.owner.techdemo.storage.StorageTier.BASIC), ModBlocks.BATTERY_BASIC).build(null);
    public static final BlockEntityType<BatteryBlockEntity> BATTERY_ADVANCED =
            BlockEntityType.Builder.create((pos, state) -> new BatteryBlockEntity(pos, state,
                    com.owner.techdemo.storage.StorageTier.ADVANCED), ModBlocks.BATTERY_ADVANCED).build(null);
    public static final BlockEntityType<BatteryBlockEntity> BATTERY_ULTIMATE =
            BlockEntityType.Builder.create((pos, state) -> new BatteryBlockEntity(pos, state,
                    com.owner.techdemo.storage.StorageTier.ULTIMATE), ModBlocks.BATTERY_ULTIMATE).build(null);
    public static final BlockEntityType<FluidTankBlockEntity> FLUID_TANK =
            BlockEntityType.Builder.create(FluidTankBlockEntity::new, ModBlocks.FLUID_TANK).build(null);
    public static final BlockEntityType<AutoFurnaceBlockEntity> AUTO_FURNACE =
            BlockEntityType.Builder.create(AutoFurnaceBlockEntity::new, ModBlocks.AUTO_FURNACE).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("tech_core"), TECH_CORE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("advanced_hopper"), ADVANCED_HOPPER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("shared_chest"), SHARED_CHEST);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("conveyor"), CONVEYOR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("teleporter"), TELEPORTER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("large_chest"), LARGE_CHEST);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("battery_basic"), BATTERY_BASIC);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("battery_advanced"), BATTERY_ADVANCED);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("battery_ultimate"), BATTERY_ULTIMATE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("fluid_tank"), FLUID_TANK);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("auto_furnace"), AUTO_FURNACE);
    }

    private ModBlockEntities() {
    }
}

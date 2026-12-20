package com.owner.techdemo.greenstone;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.greenstone.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Prototype 1 — 绿石系统 · 红石的速度/稳定性升级 */
public final class GreenstoneBlockEntities {
    public static final BlockEntityType<GreenstoneTorchBlockEntity> GREENSTONE_TORCH =
        BlockEntityType.Builder.create(GreenstoneTorchBlockEntity::new, GreenstoneBlocks.GREENSTONE_TORCH).build(null);
    public static final BlockEntityType<GreenstoneWireBlockEntity> GREENSTONE_WIRE =
        BlockEntityType.Builder.create(GreenstoneWireBlockEntity::new, GreenstoneBlocks.GREENSTONE_WIRE).build(null);
    public static final BlockEntityType<GreenstoneRepeaterBlockEntity> GREENSTONE_REPEATER =
        BlockEntityType.Builder.create(GreenstoneRepeaterBlockEntity::new, GreenstoneBlocks.GREENSTONE_REPEATER).build(null);
    public static final BlockEntityType<GreenstoneComparatorBlockEntity> GREENSTONE_COMPARATOR =
        BlockEntityType.Builder.create(GreenstoneComparatorBlockEntity::new, GreenstoneBlocks.GREENSTONE_COMPARATOR).build(null);
    public static final BlockEntityType<GreenstonePistonBlockEntity> GREENSTONE_PISTON =
        BlockEntityType.Builder.create(GreenstonePistonBlockEntity::new, GreenstoneBlocks.GREENSTONE_PISTON).build(null);
    public static final BlockEntityType<GreenstoneLampBlockEntity> GREENSTONE_LAMP =
        BlockEntityType.Builder.create(GreenstoneLampBlockEntity::new, GreenstoneBlocks.GREENSTONE_LAMP).build(null);
    public static final BlockEntityType<GreenstonePlateBlockEntity> GREENSTONE_PLATE =
        BlockEntityType.Builder.create(GreenstonePlateBlockEntity::new, GreenstoneBlocks.GREENSTONE_PLATE).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_torch"), GREENSTONE_TORCH);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_wire"), GREENSTONE_WIRE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_repeater"), GREENSTONE_REPEATER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_comparator"), GREENSTONE_COMPARATOR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_piston"), GREENSTONE_PISTON);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_lamp"), GREENSTONE_LAMP);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_plate"), GREENSTONE_PLATE);
    }
    private GreenstoneBlockEntities() {}
}

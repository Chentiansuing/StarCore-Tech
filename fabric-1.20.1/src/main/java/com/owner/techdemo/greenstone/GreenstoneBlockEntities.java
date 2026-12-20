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

    public static final BlockEntityType<GreenstoneDiodeBlockEntity> GREENSTONE_DIODE =
        BlockEntityType.Builder.create(GreenstoneDiodeBlockEntity::new, GreenstoneBlocks.GREENSTONE_DIODE).build(null);
    public static final BlockEntityType<GreenstoneLatchBlockEntity> GREENSTONE_LATCH =
        BlockEntityType.Builder.create(GreenstoneLatchBlockEntity::new, GreenstoneBlocks.GREENSTONE_LATCH).build(null);
    public static final BlockEntityType<GreenstoneSplitterBlockEntity> GREENSTONE_SPLITTER =
        BlockEntityType.Builder.create(GreenstoneSplitterBlockEntity::new, GreenstoneBlocks.GREENSTONE_SPLITTER).build(null);
    public static final BlockEntityType<GreenstoneRelayArrayBlockEntity> GREENSTONE_RELAY_ARRAY =
        BlockEntityType.Builder.create(GreenstoneRelayArrayBlockEntity::new, GreenstoneBlocks.GREENSTONE_RELAY_ARRAY).build(null);
    public static final BlockEntityType<GreenstoneAndGateBlockEntity> GREENSTONE_AND_GATE =
        BlockEntityType.Builder.create(GreenstoneAndGateBlockEntity::new, GreenstoneBlocks.GREENSTONE_AND_GATE).build(null);
    public static final BlockEntityType<GreenstoneOrGateBlockEntity> GREENSTONE_OR_GATE =
        BlockEntityType.Builder.create(GreenstoneOrGateBlockEntity::new, GreenstoneBlocks.GREENSTONE_OR_GATE).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_torch"), GREENSTONE_TORCH);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_wire"), GREENSTONE_WIRE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_repeater"), GREENSTONE_REPEATER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_comparator"), GREENSTONE_COMPARATOR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_piston"), GREENSTONE_PISTON);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_lamp"), GREENSTONE_LAMP);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_plate"), GREENSTONE_PLATE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_diode"), GREENSTONE_DIODE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_latch"), GREENSTONE_LATCH);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_splitter"), GREENSTONE_SPLITTER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_relay_array"), GREENSTONE_RELAY_ARRAY);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_and_gate"), GREENSTONE_AND_GATE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("greenstone_or_gate"), GREENSTONE_OR_GATE);
    }
    private GreenstoneBlockEntities() {}
}

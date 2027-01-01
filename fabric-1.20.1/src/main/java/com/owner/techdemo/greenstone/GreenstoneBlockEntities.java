/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.registry.Registry
 *  net.minecraft.block.entity.BlockEntityType
 *  net.minecraft.block.entity.BlockEntityType.Builder
 *  net.minecraft.util.Identifier
 *  net.minecraft.registry.Registries
 */
package com.owner.techdemo.greenstone;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.greenstone.GreenstoneBlocks;
import com.owner.techdemo.greenstone.entity.GreenstoneAndGateBlockEntity;
import com.owner.techdemo.greenstone.entity.GreenstoneComparatorBlockEntity;
import com.owner.techdemo.greenstone.entity.GreenstoneDiodeBlockEntity;
import com.owner.techdemo.greenstone.entity.GreenstoneLampBlockEntity;
import com.owner.techdemo.greenstone.entity.GreenstoneLatchBlockEntity;
import com.owner.techdemo.greenstone.entity.GreenstoneOrGateBlockEntity;
import com.owner.techdemo.greenstone.entity.GreenstonePistonBlockEntity;
import com.owner.techdemo.greenstone.entity.GreenstonePlateBlockEntity;
import com.owner.techdemo.greenstone.entity.GreenstoneRelayArrayBlockEntity;
import com.owner.techdemo.greenstone.entity.GreenstoneRepeaterBlockEntity;
import com.owner.techdemo.greenstone.entity.GreenstoneSplitterBlockEntity;
import com.owner.techdemo.greenstone.entity.GreenstoneTorchBlockEntity;
import com.owner.techdemo.greenstone.entity.GreenstoneWireBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public final class GreenstoneBlockEntities {
    public static final net.minecraft.block.entity.BlockEntityType<GreenstoneTorchBlockEntity> GREENSTONE_TORCH = net.minecraft.block.entity.BlockEntityType.Builder.create(GreenstoneTorchBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{GreenstoneBlocks.GREENSTONE_TORCH}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GreenstoneWireBlockEntity> GREENSTONE_WIRE = net.minecraft.block.entity.BlockEntityType.Builder.create(GreenstoneWireBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{GreenstoneBlocks.GREENSTONE_WIRE}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GreenstoneRepeaterBlockEntity> GREENSTONE_REPEATER = net.minecraft.block.entity.BlockEntityType.Builder.create(GreenstoneRepeaterBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{GreenstoneBlocks.GREENSTONE_REPEATER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GreenstoneComparatorBlockEntity> GREENSTONE_COMPARATOR = net.minecraft.block.entity.BlockEntityType.Builder.create(GreenstoneComparatorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{GreenstoneBlocks.GREENSTONE_COMPARATOR}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GreenstonePistonBlockEntity> GREENSTONE_PISTON = net.minecraft.block.entity.BlockEntityType.Builder.create(GreenstonePistonBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{GreenstoneBlocks.GREENSTONE_PISTON}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GreenstoneLampBlockEntity> GREENSTONE_LAMP = net.minecraft.block.entity.BlockEntityType.Builder.create(GreenstoneLampBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{GreenstoneBlocks.GREENSTONE_LAMP}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GreenstonePlateBlockEntity> GREENSTONE_PLATE = net.minecraft.block.entity.BlockEntityType.Builder.create(GreenstonePlateBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{GreenstoneBlocks.GREENSTONE_PLATE}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GreenstoneDiodeBlockEntity> GREENSTONE_DIODE = net.minecraft.block.entity.BlockEntityType.Builder.create(GreenstoneDiodeBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{GreenstoneBlocks.GREENSTONE_DIODE}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GreenstoneLatchBlockEntity> GREENSTONE_LATCH = net.minecraft.block.entity.BlockEntityType.Builder.create(GreenstoneLatchBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{GreenstoneBlocks.GREENSTONE_LATCH}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GreenstoneSplitterBlockEntity> GREENSTONE_SPLITTER = net.minecraft.block.entity.BlockEntityType.Builder.create(GreenstoneSplitterBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{GreenstoneBlocks.GREENSTONE_SPLITTER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GreenstoneRelayArrayBlockEntity> GREENSTONE_RELAY_ARRAY = net.minecraft.block.entity.BlockEntityType.Builder.create(GreenstoneRelayArrayBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{GreenstoneBlocks.GREENSTONE_RELAY_ARRAY}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GreenstoneAndGateBlockEntity> GREENSTONE_AND_GATE = net.minecraft.block.entity.BlockEntityType.Builder.create(GreenstoneAndGateBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{GreenstoneBlocks.GREENSTONE_AND_GATE}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<GreenstoneOrGateBlockEntity> GREENSTONE_OR_GATE = net.minecraft.block.entity.BlockEntityType.Builder.create(GreenstoneOrGateBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{GreenstoneBlocks.GREENSTONE_OR_GATE}).build(null);

    public static void register() {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("greenstone_torch"), GREENSTONE_TORCH);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("greenstone_wire"), GREENSTONE_WIRE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("greenstone_repeater"), GREENSTONE_REPEATER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("greenstone_comparator"), GREENSTONE_COMPARATOR);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("greenstone_piston"), GREENSTONE_PISTON);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("greenstone_lamp"), GREENSTONE_LAMP);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("greenstone_plate"), GREENSTONE_PLATE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("greenstone_diode"), GREENSTONE_DIODE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("greenstone_latch"), GREENSTONE_LATCH);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("greenstone_splitter"), GREENSTONE_SPLITTER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("greenstone_relay_array"), GREENSTONE_RELAY_ARRAY);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("greenstone_and_gate"), GREENSTONE_AND_GATE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("greenstone_or_gate"), GREENSTONE_OR_GATE);
    }

    private GreenstoneBlockEntities() {
    }
}


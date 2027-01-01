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
package com.owner.techdemo.nano1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.nano1.Nano1Blocks;
import com.owner.techdemo.nano1.entity.NanoAssemblerBlockEntity;
import com.owner.techdemo.nano1.entity.NanoControllerBlockEntity;
import com.owner.techdemo.nano1.entity.NanoDisassemblerBlockEntity;
import com.owner.techdemo.nano1.entity.NanoFabricatorBlockEntity;
import com.owner.techdemo.nano1.entity.NanoInjectorBlockEntity;
import com.owner.techdemo.nano1.entity.NanoPurifierBlockEntity;
import com.owner.techdemo.nano1.entity.NanoReplicatorBlockEntity;
import com.owner.techdemo.nano1.entity.NanoScannerBlockEntity;
import com.owner.techdemo.nano1.entity.NanoStorageBlockEntity;
import com.owner.techdemo.nano1.entity.NanoSynthesizerBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public final class Nano1BlockEntities {
    public static final net.minecraft.block.entity.BlockEntityType<NanoAssemblerBlockEntity> NANO_ASSEMBLER = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoAssemblerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_ASSEMBLER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<NanoDisassemblerBlockEntity> NANO_DISASSEMBLER = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoDisassemblerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_DISASSEMBLER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<NanoFabricatorBlockEntity> NANO_FABRICATOR = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoFabricatorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_FABRICATOR}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<NanoReplicatorBlockEntity> NANO_REPLICATOR = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoReplicatorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_REPLICATOR}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<NanoScannerBlockEntity> NANO_SCANNER = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoScannerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_SCANNER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<NanoInjectorBlockEntity> NANO_INJECTOR = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoInjectorBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_INJECTOR}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<NanoPurifierBlockEntity> NANO_PURIFIER = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoPurifierBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_PURIFIER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<NanoSynthesizerBlockEntity> NANO_SYNTHESIZER = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoSynthesizerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_SYNTHESIZER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<NanoStorageBlockEntity> NANO_STORAGE = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoStorageBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_STORAGE}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<NanoControllerBlockEntity> NANO_CONTROLLER = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoControllerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_CONTROLLER}).build(null);

    public static void register() {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_assembler"), NANO_ASSEMBLER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_disassembler"), NANO_DISASSEMBLER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_fabricator"), NANO_FABRICATOR);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_replicator"), NANO_REPLICATOR);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_scanner"), NANO_SCANNER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_injector"), NANO_INJECTOR);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_purifier"), NANO_PURIFIER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_synthesizer"), NANO_SYNTHESIZER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_storage"), NANO_STORAGE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_controller"), NANO_CONTROLLER);
    }

    private Nano1BlockEntities() {
    }
}


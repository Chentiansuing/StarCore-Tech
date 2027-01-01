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
import com.owner.techdemo.nano1.entity.NanoPurifierBlockEntity;
import com.owner.techdemo.nano1.entity.NanoScannerBlockEntity;
import com.owner.techdemo.nano1.entity.NanoStorageBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public final class Nano1BlockEntities {
    public static final net.minecraft.block.entity.BlockEntityType<NanoAssemblerBlockEntity> NANO_ASSEMBLER = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoAssemblerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_ASSEMBLER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<NanoScannerBlockEntity> NANO_SCANNER = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoScannerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_SCANNER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<NanoPurifierBlockEntity> NANO_PURIFIER = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoPurifierBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_PURIFIER}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<NanoStorageBlockEntity> NANO_STORAGE = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoStorageBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_STORAGE}).build(null);
    public static final net.minecraft.block.entity.BlockEntityType<NanoControllerBlockEntity> NANO_CONTROLLER = net.minecraft.block.entity.BlockEntityType.Builder.create(NanoControllerBlockEntity::new, (net.minecraft.block.Block[])new net.minecraft.block.Block[]{Nano1Blocks.NANO_CONTROLLER}).build(null);

    public static void register() {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_assembler"), NANO_ASSEMBLER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_scanner"), NANO_SCANNER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_purifier"), NANO_PURIFIER);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_storage"), NANO_STORAGE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE, (net.minecraft.util.Identifier)TechDemo.id("nano_controller"), NANO_CONTROLLER);
    }

    private Nano1BlockEntities() {
    }
}


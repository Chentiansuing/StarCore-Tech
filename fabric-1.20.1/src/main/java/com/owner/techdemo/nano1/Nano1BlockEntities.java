package com.owner.techdemo.nano1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.nano1.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.2 Alpha 1 — block entity registration */
public final class Nano1BlockEntities {
    public static final BlockEntityType<NanoAssemblerBlockEntity> NANO_ASSEMBLER =
        BlockEntityType.Builder.create(NanoAssemblerBlockEntity::new, Nano1Blocks.NANO_ASSEMBLER).build(null);
    public static final BlockEntityType<NanoDisassemblerBlockEntity> NANO_DISASSEMBLER =
        BlockEntityType.Builder.create(NanoDisassemblerBlockEntity::new, Nano1Blocks.NANO_DISASSEMBLER).build(null);
    public static final BlockEntityType<NanoFabricatorBlockEntity> NANO_FABRICATOR =
        BlockEntityType.Builder.create(NanoFabricatorBlockEntity::new, Nano1Blocks.NANO_FABRICATOR).build(null);
    public static final BlockEntityType<NanoReplicatorBlockEntity> NANO_REPLICATOR =
        BlockEntityType.Builder.create(NanoReplicatorBlockEntity::new, Nano1Blocks.NANO_REPLICATOR).build(null);
    public static final BlockEntityType<NanoScannerBlockEntity> NANO_SCANNER =
        BlockEntityType.Builder.create(NanoScannerBlockEntity::new, Nano1Blocks.NANO_SCANNER).build(null);
    public static final BlockEntityType<NanoInjectorBlockEntity> NANO_INJECTOR =
        BlockEntityType.Builder.create(NanoInjectorBlockEntity::new, Nano1Blocks.NANO_INJECTOR).build(null);
    public static final BlockEntityType<NanoPurifierBlockEntity> NANO_PURIFIER =
        BlockEntityType.Builder.create(NanoPurifierBlockEntity::new, Nano1Blocks.NANO_PURIFIER).build(null);
    public static final BlockEntityType<NanoSynthesizerBlockEntity> NANO_SYNTHESIZER =
        BlockEntityType.Builder.create(NanoSynthesizerBlockEntity::new, Nano1Blocks.NANO_SYNTHESIZER).build(null);
    public static final BlockEntityType<NanoStorageBlockEntity> NANO_STORAGE =
        BlockEntityType.Builder.create(NanoStorageBlockEntity::new, Nano1Blocks.NANO_STORAGE).build(null);
    public static final BlockEntityType<NanoControllerBlockEntity> NANO_CONTROLLER =
        BlockEntityType.Builder.create(NanoControllerBlockEntity::new, Nano1Blocks.NANO_CONTROLLER).build(null);

    public static void register() {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("nano_assembler"), NANO_ASSEMBLER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("nano_disassembler"), NANO_DISASSEMBLER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("nano_fabricator"), NANO_FABRICATOR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("nano_replicator"), NANO_REPLICATOR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("nano_scanner"), NANO_SCANNER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("nano_injector"), NANO_INJECTOR);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("nano_purifier"), NANO_PURIFIER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("nano_synthesizer"), NANO_SYNTHESIZER);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("nano_storage"), NANO_STORAGE);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("nano_controller"), NANO_CONTROLLER);
    }
    private Nano1BlockEntities() {}
}

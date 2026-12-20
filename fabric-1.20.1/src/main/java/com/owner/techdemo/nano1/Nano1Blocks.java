package com.owner.techdemo.nano1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.nano1.entity.*;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/** 1.2 Alpha 1 — Nanotech & Molecular Manufacturing. 10 machines + 4 parts. Pure tech. */
public final class Nano1Blocks {
    public static final Block NANO_ASSEMBLER = new NanoAssemblerBlock();
    public static final Block NANO_DISASSEMBLER = new NanoDisassemblerBlock();
    public static final Block NANO_FABRICATOR = new NanoFabricatorBlock();
    public static final Block NANO_REPLICATOR = new NanoReplicatorBlock();
    public static final Block NANO_SCANNER = new NanoScannerBlock();
    public static final Block NANO_INJECTOR = new NanoInjectorBlock();
    public static final Block NANO_PURIFIER = new NanoPurifierBlock();
    public static final Block NANO_SYNTHESIZER = new NanoSynthesizerBlock();
    public static final Block NANO_STORAGE = new NanoStorageBlock();
    public static final Block NANO_CONTROLLER = new NanoControllerBlock();
    public static final Block NANO_CATALYST = simple(7.0F, MapColor.PURPLE);
    public static final Block NANO_FILTER = simple(6.0F, MapColor.LIME);
    public static final Block NANO_PRECISION_TIP = simple(8.0F, MapColor.CYAN);
    public static final Block NANO_MOLECULAR_BOND = simple(9.0F, MapColor.LIGHT_BLUE);

    private static Block simple(float h, MapColor c) { return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c)); }
    public static void register() {
        reg("nano_assembler", NANO_ASSEMBLER);
        reg("nano_disassembler", NANO_DISASSEMBLER);
        reg("nano_fabricator", NANO_FABRICATOR);
        reg("nano_replicator", NANO_REPLICATOR);
        reg("nano_scanner", NANO_SCANNER);
        reg("nano_injector", NANO_INJECTOR);
        reg("nano_purifier", NANO_PURIFIER);
        reg("nano_synthesizer", NANO_SYNTHESIZER);
        reg("nano_storage", NANO_STORAGE);
        reg("nano_controller", NANO_CONTROLLER);
        reg("nano_catalyst", NANO_CATALYST);
        reg("nano_filter", NANO_FILTER);
        reg("nano_precision_tip", NANO_PRECISION_TIP);
        reg("nano_molecular_bond", NANO_MOLECULAR_BOND);
    }
    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    public static final class NanoAssemblerBlock extends MachineBlock<NanoAssemblerBlockEntity> {
        public NanoAssemblerBlock() { super(FabricBlockSettings.create().hardness(9.0F).luminance(12).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NanoAssemblerBlockEntity(p,s); }
        @Override protected BlockEntityType<NanoAssemblerBlockEntity> getBlockEntityType() { return Nano1BlockEntities.NANO_ASSEMBLER; }
        @Nullable @Override protected BlockEntityTicker<NanoAssemblerBlockEntity> getServerTicker() { return NanoAssemblerBlockEntity::tick; }
    }

    public static final class NanoDisassemblerBlock extends MachineBlock<NanoDisassemblerBlockEntity> {
        public NanoDisassemblerBlock() { super(FabricBlockSettings.create().hardness(9.0F).luminance(11).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NanoDisassemblerBlockEntity(p,s); }
        @Override protected BlockEntityType<NanoDisassemblerBlockEntity> getBlockEntityType() { return Nano1BlockEntities.NANO_DISASSEMBLER; }
        @Nullable @Override protected BlockEntityTicker<NanoDisassemblerBlockEntity> getServerTicker() { return NanoDisassemblerBlockEntity::tick; }
    }

    public static final class NanoFabricatorBlock extends MachineBlock<NanoFabricatorBlockEntity> {
        public NanoFabricatorBlock() { super(FabricBlockSettings.create().hardness(11.0F).luminance(14).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NanoFabricatorBlockEntity(p,s); }
        @Override protected BlockEntityType<NanoFabricatorBlockEntity> getBlockEntityType() { return Nano1BlockEntities.NANO_FABRICATOR; }
        @Nullable @Override protected BlockEntityTicker<NanoFabricatorBlockEntity> getServerTicker() { return NanoFabricatorBlockEntity::tick; }
    }

    public static final class NanoReplicatorBlock extends MachineBlock<NanoReplicatorBlockEntity> {
        public NanoReplicatorBlock() { super(FabricBlockSettings.create().hardness(13.0F).luminance(15).mapColor(MapColor.MAGENTA)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NanoReplicatorBlockEntity(p,s); }
        @Override protected BlockEntityType<NanoReplicatorBlockEntity> getBlockEntityType() { return Nano1BlockEntities.NANO_REPLICATOR; }
        @Nullable @Override protected BlockEntityTicker<NanoReplicatorBlockEntity> getServerTicker() { return NanoReplicatorBlockEntity::tick; }
    }

    public static final class NanoScannerBlock extends MachineBlock<NanoScannerBlockEntity> {
        public NanoScannerBlock() { super(FabricBlockSettings.create().hardness(7.0F).luminance(13).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NanoScannerBlockEntity(p,s); }
        @Override protected BlockEntityType<NanoScannerBlockEntity> getBlockEntityType() { return Nano1BlockEntities.NANO_SCANNER; }
        @Nullable @Override protected BlockEntityTicker<NanoScannerBlockEntity> getServerTicker() { return NanoScannerBlockEntity::tick; }
    }

    public static final class NanoInjectorBlock extends MachineBlock<NanoInjectorBlockEntity> {
        public NanoInjectorBlock() { super(FabricBlockSettings.create().hardness(8.0F).luminance(10).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NanoInjectorBlockEntity(p,s); }
        @Override protected BlockEntityType<NanoInjectorBlockEntity> getBlockEntityType() { return Nano1BlockEntities.NANO_INJECTOR; }
        @Nullable @Override protected BlockEntityTicker<NanoInjectorBlockEntity> getServerTicker() { return NanoInjectorBlockEntity::tick; }
    }

    public static final class NanoPurifierBlock extends MachineBlock<NanoPurifierBlockEntity> {
        public NanoPurifierBlock() { super(FabricBlockSettings.create().hardness(9.0F).luminance(11).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NanoPurifierBlockEntity(p,s); }
        @Override protected BlockEntityType<NanoPurifierBlockEntity> getBlockEntityType() { return Nano1BlockEntities.NANO_PURIFIER; }
        @Nullable @Override protected BlockEntityTicker<NanoPurifierBlockEntity> getServerTicker() { return NanoPurifierBlockEntity::tick; }
    }

    public static final class NanoSynthesizerBlock extends MachineBlock<NanoSynthesizerBlockEntity> {
        public NanoSynthesizerBlock() { super(FabricBlockSettings.create().hardness(10.0F).luminance(13).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NanoSynthesizerBlockEntity(p,s); }
        @Override protected BlockEntityType<NanoSynthesizerBlockEntity> getBlockEntityType() { return Nano1BlockEntities.NANO_SYNTHESIZER; }
        @Nullable @Override protected BlockEntityTicker<NanoSynthesizerBlockEntity> getServerTicker() { return NanoSynthesizerBlockEntity::tick; }
    }

    public static final class NanoStorageBlock extends MachineBlock<NanoStorageBlockEntity> {
        public NanoStorageBlock() { super(FabricBlockSettings.create().hardness(12.0F).luminance(9).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NanoStorageBlockEntity(p,s); }
        @Override protected BlockEntityType<NanoStorageBlockEntity> getBlockEntityType() { return Nano1BlockEntities.NANO_STORAGE; }
        @Nullable @Override protected BlockEntityTicker<NanoStorageBlockEntity> getServerTicker() { return NanoStorageBlockEntity::tick; }
    }

    public static final class NanoControllerBlock extends MachineBlock<NanoControllerBlockEntity> {
        public NanoControllerBlock() { super(FabricBlockSettings.create().hardness(12.0F).luminance(14).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NanoControllerBlockEntity(p,s); }
        @Override protected BlockEntityType<NanoControllerBlockEntity> getBlockEntityType() { return Nano1BlockEntities.NANO_CONTROLLER; }
        @Nullable @Override protected BlockEntityTicker<NanoControllerBlockEntity> getServerTicker() { return NanoControllerBlockEntity::tick; }
    }
    private Nano1Blocks() {}
}

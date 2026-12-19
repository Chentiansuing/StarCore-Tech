package com.owner.techdemo.loginet;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.loginet.entity.*;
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

/**
 * 1.2 Beta 1.1 build83a — 智能物流仓储：统一账本 + 分布式存储 + 自动存取 + 请求终端。
 */
public final class LogiNetBlocks {

    public static final Block CORE = new MachineBlock<StorageCoreBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(12).mapColor(MapColor.CYAN)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new StorageCoreBlockEntity(p, s); }
        @Override protected BlockEntityType<StorageCoreBlockEntity> getBlockEntityType() { return LogiNetBlockEntities.CORE; }
        @Nullable @Override protected BlockEntityTicker<StorageCoreBlockEntity> getServerTicker() { return StorageCoreBlockEntity::tick; }
    };

    public static final Block CELL = new MachineBlock<StorageCellBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(6).mapColor(MapColor.LIGHT_BLUE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new StorageCellBlockEntity(p, s); }
        @Override protected BlockEntityType<StorageCellBlockEntity> getBlockEntityType() { return LogiNetBlockEntities.CELL; }
        @Nullable @Override protected BlockEntityTicker<StorageCellBlockEntity> getServerTicker() { return StorageCellBlockEntity::tick; }
    };

    public static final Block IMPORT = new MachineBlock<ImportBusBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(7).mapColor(MapColor.GREEN)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ImportBusBlockEntity(p, s); }
        @Override protected BlockEntityType<ImportBusBlockEntity> getBlockEntityType() { return LogiNetBlockEntities.IMPORT; }
        @Nullable @Override protected BlockEntityTicker<ImportBusBlockEntity> getServerTicker() { return ImportBusBlockEntity::tick; }
    };

    public static final Block EXPORT = new MachineBlock<ExportBusBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(7).mapColor(MapColor.ORANGE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ExportBusBlockEntity(p, s); }
        @Override protected BlockEntityType<ExportBusBlockEntity> getBlockEntityType() { return LogiNetBlockEntities.EXPORT; }
        @Nullable @Override protected BlockEntityTicker<ExportBusBlockEntity> getServerTicker() { return ExportBusBlockEntity::tick; }
    };

    public static final Block FILTER = new MachineBlock<FilterBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(5).mapColor(MapColor.PURPLE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new FilterBlockEntity(p, s); }
        @Override protected BlockEntityType<FilterBlockEntity> getBlockEntityType() { return LogiNetBlockEntities.FILTER; }
        @Nullable @Override protected BlockEntityTicker<FilterBlockEntity> getServerTicker() { return FilterBlockEntity::tick; }
    };

    public static final Block TERMINAL = new MachineBlock<RequestTerminalBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(12).mapColor(MapColor.BLUE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RequestTerminalBlockEntity(p, s); }
        @Override protected BlockEntityType<RequestTerminalBlockEntity> getBlockEntityType() { return LogiNetBlockEntities.TERMINAL; }
        @Nullable @Override protected BlockEntityTicker<RequestTerminalBlockEntity> getServerTicker() { return RequestTerminalBlockEntity::tick; }
    };

    public static final Block LINK = new MachineBlock<ItemLinkBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(6).mapColor(MapColor.MAGENTA)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ItemLinkBlockEntity(p, s); }
        @Override protected BlockEntityType<ItemLinkBlockEntity> getBlockEntityType() { return LogiNetBlockEntities.LINK; }
        @Nullable @Override protected BlockEntityTicker<ItemLinkBlockEntity> getServerTicker() { return ItemLinkBlockEntity::tick; }
    };

    public static final Block SORTER = new MachineBlock<SorterBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(6).mapColor(MapColor.GOLD)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SorterBlockEntity(p, s); }
        @Override protected BlockEntityType<SorterBlockEntity> getBlockEntityType() { return LogiNetBlockEntities.SORTER; }
        @Nullable @Override protected BlockEntityTicker<SorterBlockEntity> getServerTicker() { return SorterBlockEntity::tick; }
    };

    public static final Block BUFFER = new MachineBlock<BufferBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(3).mapColor(MapColor.IRON_GRAY)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new BufferBlockEntity(p, s); }
        @Override protected BlockEntityType<BufferBlockEntity> getBlockEntityType() { return LogiNetBlockEntities.BUFFER; }
        @Nullable @Override protected BlockEntityTicker<BufferBlockEntity> getServerTicker() { return BufferBlockEntity::tick; }
    };

    public static final Block CONTROLLER = new MachineBlock<LogiControllerBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(9).mapColor(MapColor.RED)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new LogiControllerBlockEntity(p, s); }
        @Override protected BlockEntityType<LogiControllerBlockEntity> getBlockEntityType() { return LogiNetBlockEntities.CONTROLLER; }
        @Nullable @Override protected BlockEntityTicker<LogiControllerBlockEntity> getServerTicker() { return LogiControllerBlockEntity::tick; }
    };

    public static final Block DRIVE = new MachineBlock<DriveBayBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(5).mapColor(MapColor.STONE_GRAY)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DriveBayBlockEntity(p, s); }
        @Override protected BlockEntityType<DriveBayBlockEntity> getBlockEntityType() { return LogiNetBlockEntities.DRIVE; }
        @Nullable @Override protected BlockEntityTicker<DriveBayBlockEntity> getServerTicker() { return DriveBayBlockEntity::tick; }
    };

    public static final Block ACCESS = new MachineBlock<AccessTerminalBlockEntity>(
            FabricBlockSettings.create().hardness(8F).luminance(8).mapColor(MapColor.LIGHT_BLUE)) {
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AccessTerminalBlockEntity(p, s); }
        @Override protected BlockEntityType<AccessTerminalBlockEntity> getBlockEntityType() { return LogiNetBlockEntities.ACCESS; }
        @Nullable @Override protected BlockEntityTicker<AccessTerminalBlockEntity> getServerTicker() { return AccessTerminalBlockEntity::tick; }
    };

    public static void register() {
        reg("logi_storage_core", CORE);
        reg("logi_storage_cell", CELL);
        reg("logi_import_bus", IMPORT);
        reg("logi_export_bus", EXPORT);
        reg("logi_filter", FILTER);
        reg("logi_request_terminal", TERMINAL);
        reg("logi_item_link", LINK);
        reg("logi_sorter", SORTER);
        reg("logi_buffer", BUFFER);
        reg("logi_controller", CONTROLLER);
        reg("logi_drive_bay", DRIVE);
        reg("logi_access_terminal", ACCESS);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id),
                new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private LogiNetBlocks() {}
}

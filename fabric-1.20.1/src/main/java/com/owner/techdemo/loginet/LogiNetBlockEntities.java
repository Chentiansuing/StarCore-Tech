package com.owner.techdemo.loginet;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.loginet.entity.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.2 Beta 1.1 build83a — logistics network block entities */
public final class LogiNetBlockEntities {

    public static final BlockEntityType<StorageCoreBlockEntity> CORE =
            BlockEntityType.Builder.create(StorageCoreBlockEntity::new, LogiNetBlocks.CORE).build(null);
    public static final BlockEntityType<StorageCellBlockEntity> CELL =
            BlockEntityType.Builder.create(StorageCellBlockEntity::new, LogiNetBlocks.CELL).build(null);
    public static final BlockEntityType<ImportBusBlockEntity> IMPORT =
            BlockEntityType.Builder.create(ImportBusBlockEntity::new, LogiNetBlocks.IMPORT).build(null);
    public static final BlockEntityType<ExportBusBlockEntity> EXPORT =
            BlockEntityType.Builder.create(ExportBusBlockEntity::new, LogiNetBlocks.EXPORT).build(null);
    public static final BlockEntityType<FilterBlockEntity> FILTER =
            BlockEntityType.Builder.create(FilterBlockEntity::new, LogiNetBlocks.FILTER).build(null);
    public static final BlockEntityType<RequestTerminalBlockEntity> TERMINAL =
            BlockEntityType.Builder.create(RequestTerminalBlockEntity::new, LogiNetBlocks.TERMINAL).build(null);
    public static final BlockEntityType<ItemLinkBlockEntity> LINK =
            BlockEntityType.Builder.create(ItemLinkBlockEntity::new, LogiNetBlocks.LINK).build(null);
    public static final BlockEntityType<SorterBlockEntity> SORTER =
            BlockEntityType.Builder.create(SorterBlockEntity::new, LogiNetBlocks.SORTER).build(null);
    public static final BlockEntityType<BufferBlockEntity> BUFFER =
            BlockEntityType.Builder.create(BufferBlockEntity::new, LogiNetBlocks.BUFFER).build(null);
    public static final BlockEntityType<LogiControllerBlockEntity> CONTROLLER =
            BlockEntityType.Builder.create(LogiControllerBlockEntity::new, LogiNetBlocks.CONTROLLER).build(null);
    public static final BlockEntityType<DriveBayBlockEntity> DRIVE =
            BlockEntityType.Builder.create(DriveBayBlockEntity::new, LogiNetBlocks.DRIVE).build(null);
    public static final BlockEntityType<AccessTerminalBlockEntity> ACCESS =
            BlockEntityType.Builder.create(AccessTerminalBlockEntity::new, LogiNetBlocks.ACCESS).build(null);

    public static void register() {
        reg("logi_storage_core", CORE); reg("logi_storage_cell", CELL);
        reg("logi_import_bus", IMPORT); reg("logi_export_bus", EXPORT);
        reg("logi_filter", FILTER); reg("logi_request_terminal", TERMINAL);
        reg("logi_item_link", LINK); reg("logi_sorter", SORTER);
        reg("logi_buffer", BUFFER); reg("logi_controller", CONTROLLER);
        reg("logi_drive_bay", DRIVE); reg("logi_access_terminal", ACCESS);
    }

    private static void reg(String id, BlockEntityType<?> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private LogiNetBlockEntities() {}
}

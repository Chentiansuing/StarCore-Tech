/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings
 *  net.minecraft.item.BlockItem
 *  net.minecraft.item.Item.Settings
 *  net.minecraft.block.Block
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.registry.Registry
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.entity.BlockEntityType
 *  net.minecraft.block.BlockState
 *  net.minecraft.util.Identifier
 *  net.minecraft.block.MapColor
 *  net.minecraft.block.entity.BlockEntityTicker
 *  net.minecraft.registry.Registries
 *  org.jetbrains.annotations.Nullable
 */
package com.owner.techdemo.loginet;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.loginet.LogiNetBlockEntities;
import com.owner.techdemo.loginet.entity.AccessTerminalBlockEntity;
import com.owner.techdemo.loginet.entity.BufferBlockEntity;
import com.owner.techdemo.loginet.entity.DriveBayBlockEntity;
import com.owner.techdemo.loginet.entity.ExportBusBlockEntity;
import com.owner.techdemo.loginet.entity.FilterBlockEntity;
import com.owner.techdemo.loginet.entity.ImportBusBlockEntity;
import com.owner.techdemo.loginet.entity.ItemLinkBlockEntity;
import com.owner.techdemo.loginet.entity.LogiControllerBlockEntity;
import com.owner.techdemo.loginet.entity.RequestTerminalBlockEntity;
import com.owner.techdemo.loginet.entity.SorterBlockEntity;
import com.owner.techdemo.loginet.entity.StorageCellBlockEntity;
import com.owner.techdemo.loginet.entity.StorageCoreBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.registry.Registry;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import org.jetbrains.annotations.Nullable;

public final class LogiNetBlocks {
    public static final net.minecraft.block.Block CORE = new MachineBlock<StorageCoreBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(12).mapColor(net.minecraft.block.MapColor.CYAN)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new StorageCoreBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<StorageCoreBlockEntity> getBlockEntityType() {
            return LogiNetBlockEntities.CORE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<StorageCoreBlockEntity> getServerTicker() {
            return StorageCoreBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block CELL = new MachineBlock<StorageCellBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(6).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new StorageCellBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<StorageCellBlockEntity> getBlockEntityType() {
            return LogiNetBlockEntities.CELL;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<StorageCellBlockEntity> getServerTicker() {
            return StorageCellBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block IMPORT = new MachineBlock<ImportBusBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(7).mapColor(net.minecraft.block.MapColor.GREEN)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new ImportBusBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<ImportBusBlockEntity> getBlockEntityType() {
            return LogiNetBlockEntities.IMPORT;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<ImportBusBlockEntity> getServerTicker() {
            return ImportBusBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block EXPORT = new MachineBlock<ExportBusBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(7).mapColor(net.minecraft.block.MapColor.ORANGE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new ExportBusBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<ExportBusBlockEntity> getBlockEntityType() {
            return LogiNetBlockEntities.EXPORT;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<ExportBusBlockEntity> getServerTicker() {
            return ExportBusBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block FILTER = new MachineBlock<FilterBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(5).mapColor(net.minecraft.block.MapColor.PURPLE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new FilterBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<FilterBlockEntity> getBlockEntityType() {
            return LogiNetBlockEntities.FILTER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<FilterBlockEntity> getServerTicker() {
            return FilterBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block TERMINAL = new MachineBlock<RequestTerminalBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(12).mapColor(net.minecraft.block.MapColor.BLUE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new RequestTerminalBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<RequestTerminalBlockEntity> getBlockEntityType() {
            return LogiNetBlockEntities.TERMINAL;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<RequestTerminalBlockEntity> getServerTicker() {
            return RequestTerminalBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block LINK = new MachineBlock<ItemLinkBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(6).mapColor(net.minecraft.block.MapColor.MAGENTA)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new ItemLinkBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<ItemLinkBlockEntity> getBlockEntityType() {
            return LogiNetBlockEntities.LINK;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<ItemLinkBlockEntity> getServerTicker() {
            return ItemLinkBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block SORTER = new MachineBlock<SorterBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(6).mapColor(net.minecraft.block.MapColor.GOLD)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new SorterBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<SorterBlockEntity> getBlockEntityType() {
            return LogiNetBlockEntities.SORTER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<SorterBlockEntity> getServerTicker() {
            return SorterBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block BUFFER = new MachineBlock<BufferBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(3).mapColor(net.minecraft.block.MapColor.IRON_GRAY)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new BufferBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<BufferBlockEntity> getBlockEntityType() {
            return LogiNetBlockEntities.BUFFER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<BufferBlockEntity> getServerTicker() {
            return BufferBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block CONTROLLER = new MachineBlock<LogiControllerBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(9).mapColor(net.minecraft.block.MapColor.RED)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new LogiControllerBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<LogiControllerBlockEntity> getBlockEntityType() {
            return LogiNetBlockEntities.CONTROLLER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<LogiControllerBlockEntity> getServerTicker() {
            return LogiControllerBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block DRIVE = new MachineBlock<DriveBayBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(5).mapColor(net.minecraft.block.MapColor.STONE_GRAY)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new DriveBayBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<DriveBayBlockEntity> getBlockEntityType() {
            return LogiNetBlockEntities.DRIVE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<DriveBayBlockEntity> getServerTicker() {
            return DriveBayBlockEntity::tick;
        }
    };
    public static final net.minecraft.block.Block ACCESS = new MachineBlock<AccessTerminalBlockEntity>(FabricBlockSettings.create().hardness(8.0f).luminance(8).mapColor(net.minecraft.block.MapColor.LIGHT_BLUE)){

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new AccessTerminalBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<AccessTerminalBlockEntity> getBlockEntityType() {
            return LogiNetBlockEntities.ACCESS;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<AccessTerminalBlockEntity> getServerTicker() {
            return AccessTerminalBlockEntity::tick;
        }
    };

    public static void register() {
        LogiNetBlocks.reg("logi_storage_core", CORE);
        LogiNetBlocks.reg("logi_storage_cell", CELL);
        LogiNetBlocks.reg("logi_import_bus", IMPORT);
        LogiNetBlocks.reg("logi_export_bus", EXPORT);
        LogiNetBlocks.reg("logi_filter", FILTER);
        LogiNetBlocks.reg("logi_request_terminal", TERMINAL);
        LogiNetBlocks.reg("logi_item_link", LINK);
        LogiNetBlocks.reg("logi_sorter", SORTER);
        LogiNetBlocks.reg("logi_buffer", BUFFER);
        LogiNetBlocks.reg("logi_controller", CONTROLLER);
        LogiNetBlocks.reg("logi_drive_bay", DRIVE);
        LogiNetBlocks.reg("logi_access_terminal", ACCESS);
    }

    private static void reg(String id, net.minecraft.block.Block block) {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)block);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private LogiNetBlocks() {
    }
}


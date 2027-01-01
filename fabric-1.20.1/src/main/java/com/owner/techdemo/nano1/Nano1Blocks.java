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
 *  net.minecraft.block.AbstractBlock.Settings
 *  net.minecraft.block.entity.BlockEntityTicker
 *  net.minecraft.registry.Registries
 *  org.jetbrains.annotations.Nullable
 */
package com.owner.techdemo.nano1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.nano1.Nano1BlockEntities;
import com.owner.techdemo.nano1.entity.NanoAssemblerBlockEntity;
import com.owner.techdemo.nano1.entity.NanoControllerBlockEntity;
import com.owner.techdemo.nano1.entity.NanoPurifierBlockEntity;
import com.owner.techdemo.nano1.entity.NanoScannerBlockEntity;
import com.owner.techdemo.nano1.entity.NanoStorageBlockEntity;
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
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import org.jetbrains.annotations.Nullable;

public final class Nano1Blocks {
    public static final net.minecraft.block.Block NANO_ASSEMBLER = new NanoAssemblerBlock();
    public static final net.minecraft.block.Block NANO_SCANNER = new NanoScannerBlock();
    public static final net.minecraft.block.Block NANO_PURIFIER = new NanoPurifierBlock();
    public static final net.minecraft.block.Block NANO_STORAGE = new NanoStorageBlock();
    public static final net.minecraft.block.Block NANO_CONTROLLER = new NanoControllerBlock();
    public static final net.minecraft.block.Block NANO_FILTER = Nano1Blocks.simple(6.0f, net.minecraft.block.MapColor.LIME);
    public static final net.minecraft.block.Block NANO_PRECISION_TIP = Nano1Blocks.simple(8.0f, net.minecraft.block.MapColor.CYAN);

    private static net.minecraft.block.Block simple(float h, net.minecraft.block.MapColor c) {
        return new net.minecraft.block.Block((net.minecraft.block.AbstractBlock.Settings)FabricBlockSettings.create().hardness(h).resistance(h * 2.0f).mapColor(c));
    }

    public static void register() {
        Nano1Blocks.reg("nano_assembler", NANO_ASSEMBLER);
        Nano1Blocks.reg("nano_scanner", NANO_SCANNER);
        Nano1Blocks.reg("nano_purifier", NANO_PURIFIER);
        Nano1Blocks.reg("nano_storage", NANO_STORAGE);
        Nano1Blocks.reg("nano_controller", NANO_CONTROLLER);
        Nano1Blocks.reg("nano_filter", NANO_FILTER);
        Nano1Blocks.reg("nano_precision_tip", NANO_PRECISION_TIP);
    }

    private static void reg(String id, net.minecraft.block.Block block) {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)block);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private Nano1Blocks() {
    }

    public static final class NanoAssemblerBlock
    extends MachineBlock<NanoAssemblerBlockEntity> {
        public NanoAssemblerBlock() {
            super(FabricBlockSettings.create().hardness(9.0f).luminance(12).mapColor(net.minecraft.block.MapColor.CYAN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new NanoAssemblerBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<NanoAssemblerBlockEntity> getBlockEntityType() {
            return Nano1BlockEntities.NANO_ASSEMBLER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<NanoAssemblerBlockEntity> getServerTicker() {
            return NanoAssemblerBlockEntity::tick;
        }
    }




    public static final class NanoScannerBlock
    extends MachineBlock<NanoScannerBlockEntity> {
        public NanoScannerBlock() {
            super(FabricBlockSettings.create().hardness(7.0f).luminance(13).mapColor(net.minecraft.block.MapColor.GREEN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new NanoScannerBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<NanoScannerBlockEntity> getBlockEntityType() {
            return Nano1BlockEntities.NANO_SCANNER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<NanoScannerBlockEntity> getServerTicker() {
            return NanoScannerBlockEntity::tick;
        }
    }


    public static final class NanoPurifierBlock
    extends MachineBlock<NanoPurifierBlockEntity> {
        public NanoPurifierBlock() {
            super(FabricBlockSettings.create().hardness(9.0f).luminance(11).mapColor(net.minecraft.block.MapColor.LIME));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new NanoPurifierBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<NanoPurifierBlockEntity> getBlockEntityType() {
            return Nano1BlockEntities.NANO_PURIFIER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<NanoPurifierBlockEntity> getServerTicker() {
            return NanoPurifierBlockEntity::tick;
        }
    }


    public static final class NanoStorageBlock
    extends MachineBlock<NanoStorageBlockEntity> {
        public NanoStorageBlock() {
            super(FabricBlockSettings.create().hardness(12.0f).luminance(9).mapColor(net.minecraft.block.MapColor.GRAY));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new NanoStorageBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<NanoStorageBlockEntity> getBlockEntityType() {
            return Nano1BlockEntities.NANO_STORAGE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<NanoStorageBlockEntity> getServerTicker() {
            return NanoStorageBlockEntity::tick;
        }
    }

    public static final class NanoControllerBlock
    extends MachineBlock<NanoControllerBlockEntity> {
        public NanoControllerBlock() {
            super(FabricBlockSettings.create().hardness(12.0f).luminance(14).mapColor(net.minecraft.block.MapColor.GOLD));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new NanoControllerBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<NanoControllerBlockEntity> getBlockEntityType() {
            return Nano1BlockEntities.NANO_CONTROLLER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<NanoControllerBlockEntity> getServerTicker() {
            return NanoControllerBlockEntity::tick;
        }
    }
}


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
package com.owner.techdemo.greenstone;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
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

public final class GreenstoneBlocks {
    public static final net.minecraft.block.Block GREENSTONE_TORCH = new GreenstoneTorchBlock();
    public static final net.minecraft.block.Block GREENSTONE_WIRE = new GreenstoneWireBlock();
    public static final net.minecraft.block.Block GREENSTONE_REPEATER = new GreenstoneRepeaterBlock();
    public static final net.minecraft.block.Block GREENSTONE_COMPARATOR = new GreenstoneComparatorBlock();
    public static final net.minecraft.block.Block GREENSTONE_PISTON = new GreenstonePistonBlock();
    public static final net.minecraft.block.Block GREENSTONE_LAMP = new GreenstoneLampBlock();
    public static final net.minecraft.block.Block GREENSTONE_PLATE = new GreenstonePlateBlock();
    public static final net.minecraft.block.Block GREENSTONE_DUST = GreenstoneBlocks.simple(6.0f, net.minecraft.block.MapColor.LIME);
    public static final net.minecraft.block.Block GREENSTONE_INGOT = GreenstoneBlocks.simple(7.0f, net.minecraft.block.MapColor.GREEN);
    public static final net.minecraft.block.Block GREENSTONE_BLOCK = GreenstoneBlocks.simple(8.0f, net.minecraft.block.MapColor.GREEN);
    public static final net.minecraft.block.Block GREENSTONE_DIODE = new GreenstoneDiodeBlock();
    public static final net.minecraft.block.Block GREENSTONE_LATCH = new GreenstoneLatchBlock();
    public static final net.minecraft.block.Block GREENSTONE_SPLITTER = new GreenstoneSplitterBlock();
    public static final net.minecraft.block.Block GREENSTONE_RELAY_ARRAY = new GreenstoneRelayArrayBlock();
    public static final net.minecraft.block.Block GREENSTONE_AND_GATE = new GreenstoneAndGateBlock();
    public static final net.minecraft.block.Block GREENSTONE_OR_GATE = new GreenstoneOrGateBlock();

    private static net.minecraft.block.Block simple(float h, net.minecraft.block.MapColor c) {
        return new net.minecraft.block.Block((net.minecraft.block.AbstractBlock.Settings)FabricBlockSettings.create().hardness(h).resistance(h * 2.0f).mapColor(c));
    }

    public static void register() {
        GreenstoneBlocks.reg("greenstone_torch", GREENSTONE_TORCH);
        GreenstoneBlocks.reg("greenstone_wire", GREENSTONE_WIRE);
        GreenstoneBlocks.reg("greenstone_repeater", GREENSTONE_REPEATER);
        GreenstoneBlocks.reg("greenstone_comparator", GREENSTONE_COMPARATOR);
        GreenstoneBlocks.reg("greenstone_piston", GREENSTONE_PISTON);
        GreenstoneBlocks.reg("greenstone_lamp", GREENSTONE_LAMP);
        GreenstoneBlocks.reg("greenstone_plate", GREENSTONE_PLATE);
        GreenstoneBlocks.reg("greenstone_dust", GREENSTONE_DUST);
        GreenstoneBlocks.reg("greenstone_ingot", GREENSTONE_INGOT);
        GreenstoneBlocks.reg("greenstone_block", GREENSTONE_BLOCK);
        GreenstoneBlocks.reg("greenstone_diode", GREENSTONE_DIODE);
        GreenstoneBlocks.reg("greenstone_latch", GREENSTONE_LATCH);
        GreenstoneBlocks.reg("greenstone_splitter", GREENSTONE_SPLITTER);
        GreenstoneBlocks.reg("greenstone_relay_array", GREENSTONE_RELAY_ARRAY);
        GreenstoneBlocks.reg("greenstone_and_gate", GREENSTONE_AND_GATE);
        GreenstoneBlocks.reg("greenstone_or_gate", GREENSTONE_OR_GATE);
    }

    private static void reg(String id, net.minecraft.block.Block block) {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.BLOCK, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)block);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id(id), (Object)new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private GreenstoneBlocks() {
    }

    public static final class GreenstoneTorchBlock
    extends MachineBlock<GreenstoneTorchBlockEntity> {
        public GreenstoneTorchBlock() {
            super(FabricBlockSettings.create().hardness(2.0f).luminance(15).mapColor(net.minecraft.block.MapColor.LIME));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new GreenstoneTorchBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GreenstoneTorchBlockEntity> getBlockEntityType() {
            return GreenstoneBlockEntities.GREENSTONE_TORCH;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GreenstoneTorchBlockEntity> getServerTicker() {
            return GreenstoneTorchBlockEntity::tick;
        }
    }

    public static final class GreenstoneWireBlock
    extends MachineBlock<GreenstoneWireBlockEntity> {
        public GreenstoneWireBlock() {
            super(FabricBlockSettings.create().hardness(1.0f).luminance(2).mapColor(net.minecraft.block.MapColor.GREEN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new GreenstoneWireBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GreenstoneWireBlockEntity> getBlockEntityType() {
            return GreenstoneBlockEntities.GREENSTONE_WIRE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GreenstoneWireBlockEntity> getServerTicker() {
            return GreenstoneWireBlockEntity::tick;
        }
    }

    public static final class GreenstoneRepeaterBlock
    extends MachineBlock<GreenstoneRepeaterBlockEntity> {
        public GreenstoneRepeaterBlock() {
            super(FabricBlockSettings.create().hardness(3.0f).luminance(7).mapColor(net.minecraft.block.MapColor.DARK_GREEN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new GreenstoneRepeaterBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GreenstoneRepeaterBlockEntity> getBlockEntityType() {
            return GreenstoneBlockEntities.GREENSTONE_REPEATER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GreenstoneRepeaterBlockEntity> getServerTicker() {
            return GreenstoneRepeaterBlockEntity::tick;
        }
    }

    public static final class GreenstoneComparatorBlock
    extends MachineBlock<GreenstoneComparatorBlockEntity> {
        public GreenstoneComparatorBlock() {
            super(FabricBlockSettings.create().hardness(3.0f).luminance(7).mapColor(net.minecraft.block.MapColor.GREEN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new GreenstoneComparatorBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GreenstoneComparatorBlockEntity> getBlockEntityType() {
            return GreenstoneBlockEntities.GREENSTONE_COMPARATOR;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GreenstoneComparatorBlockEntity> getServerTicker() {
            return GreenstoneComparatorBlockEntity::tick;
        }
    }

    public static final class GreenstonePistonBlock
    extends MachineBlock<GreenstonePistonBlockEntity> {
        public GreenstonePistonBlock() {
            super(FabricBlockSettings.create().hardness(4.0f).luminance(4).mapColor(net.minecraft.block.MapColor.GREEN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new GreenstonePistonBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GreenstonePistonBlockEntity> getBlockEntityType() {
            return GreenstoneBlockEntities.GREENSTONE_PISTON;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GreenstonePistonBlockEntity> getServerTicker() {
            return GreenstonePistonBlockEntity::tick;
        }
    }

    public static final class GreenstoneLampBlock
    extends MachineBlock<GreenstoneLampBlockEntity> {
        public GreenstoneLampBlock() {
            super(FabricBlockSettings.create().hardness(2.0f).luminance(0).mapColor(net.minecraft.block.MapColor.LIME));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new GreenstoneLampBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GreenstoneLampBlockEntity> getBlockEntityType() {
            return GreenstoneBlockEntities.GREENSTONE_LAMP;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GreenstoneLampBlockEntity> getServerTicker() {
            return GreenstoneLampBlockEntity::tick;
        }
    }

    public static final class GreenstonePlateBlock
    extends MachineBlock<GreenstonePlateBlockEntity> {
        public GreenstonePlateBlock() {
            super(FabricBlockSettings.create().hardness(2.0f).luminance(3).mapColor(net.minecraft.block.MapColor.GREEN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState s) {
            return new GreenstonePlateBlockEntity(p, s);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GreenstonePlateBlockEntity> getBlockEntityType() {
            return GreenstoneBlockEntities.GREENSTONE_PLATE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GreenstonePlateBlockEntity> getServerTicker() {
            return GreenstonePlateBlockEntity::tick;
        }
    }

    public static final class GreenstoneDiodeBlock
    extends MachineBlock<GreenstoneDiodeBlockEntity> {
        public GreenstoneDiodeBlock() {
            super(FabricBlockSettings.create().hardness(3.0f).luminance(7).mapColor(net.minecraft.block.MapColor.GREEN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState st) {
            return new GreenstoneDiodeBlockEntity(p, st);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GreenstoneDiodeBlockEntity> getBlockEntityType() {
            return GreenstoneBlockEntities.GREENSTONE_DIODE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GreenstoneDiodeBlockEntity> getServerTicker() {
            return GreenstoneDiodeBlockEntity::tick;
        }
    }

    public static final class GreenstoneLatchBlock
    extends MachineBlock<GreenstoneLatchBlockEntity> {
        public GreenstoneLatchBlock() {
            super(FabricBlockSettings.create().hardness(3.0f).luminance(7).mapColor(net.minecraft.block.MapColor.DARK_GREEN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState st) {
            return new GreenstoneLatchBlockEntity(p, st);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GreenstoneLatchBlockEntity> getBlockEntityType() {
            return GreenstoneBlockEntities.GREENSTONE_LATCH;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GreenstoneLatchBlockEntity> getServerTicker() {
            return GreenstoneLatchBlockEntity::tick;
        }
    }

    public static final class GreenstoneSplitterBlock
    extends MachineBlock<GreenstoneSplitterBlockEntity> {
        public GreenstoneSplitterBlock() {
            super(FabricBlockSettings.create().hardness(3.0f).luminance(7).mapColor(net.minecraft.block.MapColor.LIME));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState st) {
            return new GreenstoneSplitterBlockEntity(p, st);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GreenstoneSplitterBlockEntity> getBlockEntityType() {
            return GreenstoneBlockEntities.GREENSTONE_SPLITTER;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GreenstoneSplitterBlockEntity> getServerTicker() {
            return GreenstoneSplitterBlockEntity::tick;
        }
    }

    public static final class GreenstoneRelayArrayBlock
    extends MachineBlock<GreenstoneRelayArrayBlockEntity> {
        public GreenstoneRelayArrayBlock() {
            super(FabricBlockSettings.create().hardness(4.0f).luminance(8).mapColor(net.minecraft.block.MapColor.GREEN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState st) {
            return new GreenstoneRelayArrayBlockEntity(p, st);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GreenstoneRelayArrayBlockEntity> getBlockEntityType() {
            return GreenstoneBlockEntities.GREENSTONE_RELAY_ARRAY;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GreenstoneRelayArrayBlockEntity> getServerTicker() {
            return GreenstoneRelayArrayBlockEntity::tick;
        }
    }

    public static final class GreenstoneAndGateBlock
    extends MachineBlock<GreenstoneAndGateBlockEntity> {
        public GreenstoneAndGateBlock() {
            super(FabricBlockSettings.create().hardness(3.0f).luminance(7).mapColor(net.minecraft.block.MapColor.GREEN));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState st) {
            return new GreenstoneAndGateBlockEntity(p, st);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GreenstoneAndGateBlockEntity> getBlockEntityType() {
            return GreenstoneBlockEntities.GREENSTONE_AND_GATE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GreenstoneAndGateBlockEntity> getServerTicker() {
            return GreenstoneAndGateBlockEntity::tick;
        }
    }

    public static final class GreenstoneOrGateBlock
    extends MachineBlock<GreenstoneOrGateBlockEntity> {
        public GreenstoneOrGateBlock() {
            super(FabricBlockSettings.create().hardness(3.0f).luminance(7).mapColor(net.minecraft.block.MapColor.LIME));
        }

        @Nullable
        public net.minecraft.block.entity.BlockEntity createBlockEntity(net.minecraft.util.math.BlockPos p, net.minecraft.block.BlockState st) {
            return new GreenstoneOrGateBlockEntity(p, st);
        }

        @Override
        protected net.minecraft.block.entity.BlockEntityType<GreenstoneOrGateBlockEntity> getBlockEntityType() {
            return GreenstoneBlockEntities.GREENSTONE_OR_GATE;
        }

        @Override
        @Nullable
        protected net.minecraft.block.entity.BlockEntityTicker<GreenstoneOrGateBlockEntity> getServerTicker() {
            return GreenstoneOrGateBlockEntity::tick;
        }
    }
}


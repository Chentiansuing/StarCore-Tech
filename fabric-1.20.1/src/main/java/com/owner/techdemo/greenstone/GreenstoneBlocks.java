package com.owner.techdemo.greenstone;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.greenstone.entity.*;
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

/** 绿石系统 · 红石的速度/稳定性升级 */
public final class GreenstoneBlocks {
    public static final Block GREENSTONE_TORCH = new GreenstoneTorchBlock();
    public static final Block GREENSTONE_WIRE = new GreenstoneWireBlock();
    public static final Block GREENSTONE_REPEATER = new GreenstoneRepeaterBlock();
    public static final Block GREENSTONE_COMPARATOR = new GreenstoneComparatorBlock();
    public static final Block GREENSTONE_PISTON = new GreenstonePistonBlock();
    public static final Block GREENSTONE_LAMP = new GreenstoneLampBlock();
    public static final Block GREENSTONE_PLATE = new GreenstonePlateBlock();
    public static final Block GREENSTONE_DUST = simple(6.0F, MapColor.LIME);
    public static final Block GREENSTONE_INGOT = simple(7.0F, MapColor.GREEN);
    public static final Block GREENSTONE_BLOCK = simple(8.0F, MapColor.GREEN);
    public static final Block GREENSTONE_DIODE = new GreenstoneDiodeBlock();
    public static final Block GREENSTONE_LATCH = new GreenstoneLatchBlock();
    public static final Block GREENSTONE_SPLITTER = new GreenstoneSplitterBlock();
    public static final Block GREENSTONE_RELAY_ARRAY = new GreenstoneRelayArrayBlock();
    public static final Block GREENSTONE_AND_GATE = new GreenstoneAndGateBlock();
    public static final Block GREENSTONE_OR_GATE = new GreenstoneOrGateBlock();

    private static Block simple(float h, MapColor c) { return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c)); }
    public static void register() {
        reg("greenstone_torch", GREENSTONE_TORCH);
        reg("greenstone_wire", GREENSTONE_WIRE);
        reg("greenstone_repeater", GREENSTONE_REPEATER);
        reg("greenstone_comparator", GREENSTONE_COMPARATOR);
        reg("greenstone_piston", GREENSTONE_PISTON);
        reg("greenstone_lamp", GREENSTONE_LAMP);
        reg("greenstone_plate", GREENSTONE_PLATE);
        reg("greenstone_dust", GREENSTONE_DUST);
        reg("greenstone_ingot", GREENSTONE_INGOT);
        reg("greenstone_block", GREENSTONE_BLOCK);
        reg("greenstone_diode", GREENSTONE_DIODE);
        reg("greenstone_latch", GREENSTONE_LATCH);
        reg("greenstone_splitter", GREENSTONE_SPLITTER);
        reg("greenstone_relay_array", GREENSTONE_RELAY_ARRAY);
        reg("greenstone_and_gate", GREENSTONE_AND_GATE);
        reg("greenstone_or_gate", GREENSTONE_OR_GATE);
    }
    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    public static final class GreenstoneTorchBlock extends MachineBlock<GreenstoneTorchBlockEntity> {
        public GreenstoneTorchBlock() { super(FabricBlockSettings.create().hardness(2.0F).luminance(15).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GreenstoneTorchBlockEntity(p,s); }
        @Override protected BlockEntityType<GreenstoneTorchBlockEntity> getBlockEntityType() { return GreenstoneBlockEntities.GREENSTONE_TORCH; }
        @Nullable @Override protected BlockEntityTicker<GreenstoneTorchBlockEntity> getServerTicker() { return GreenstoneTorchBlockEntity::tick; }
    }

    public static final class GreenstoneWireBlock extends MachineBlock<GreenstoneWireBlockEntity> {
        public GreenstoneWireBlock() { super(FabricBlockSettings.create().hardness(1.0F).luminance(2).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GreenstoneWireBlockEntity(p,s); }
        @Override protected BlockEntityType<GreenstoneWireBlockEntity> getBlockEntityType() { return GreenstoneBlockEntities.GREENSTONE_WIRE; }
        @Nullable @Override protected BlockEntityTicker<GreenstoneWireBlockEntity> getServerTicker() { return GreenstoneWireBlockEntity::tick; }
    }

    public static final class GreenstoneRepeaterBlock extends MachineBlock<GreenstoneRepeaterBlockEntity> {
        public GreenstoneRepeaterBlock() { super(FabricBlockSettings.create().hardness(3.0F).luminance(7).mapColor(MapColor.DARK_GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GreenstoneRepeaterBlockEntity(p,s); }
        @Override protected BlockEntityType<GreenstoneRepeaterBlockEntity> getBlockEntityType() { return GreenstoneBlockEntities.GREENSTONE_REPEATER; }
        @Nullable @Override protected BlockEntityTicker<GreenstoneRepeaterBlockEntity> getServerTicker() { return GreenstoneRepeaterBlockEntity::tick; }
    }

    public static final class GreenstoneComparatorBlock extends MachineBlock<GreenstoneComparatorBlockEntity> {
        public GreenstoneComparatorBlock() { super(FabricBlockSettings.create().hardness(3.0F).luminance(7).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GreenstoneComparatorBlockEntity(p,s); }
        @Override protected BlockEntityType<GreenstoneComparatorBlockEntity> getBlockEntityType() { return GreenstoneBlockEntities.GREENSTONE_COMPARATOR; }
        @Nullable @Override protected BlockEntityTicker<GreenstoneComparatorBlockEntity> getServerTicker() { return GreenstoneComparatorBlockEntity::tick; }
    }

    public static final class GreenstonePistonBlock extends MachineBlock<GreenstonePistonBlockEntity> {
        public GreenstonePistonBlock() { super(FabricBlockSettings.create().hardness(4.0F).luminance(4).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GreenstonePistonBlockEntity(p,s); }
        @Override protected BlockEntityType<GreenstonePistonBlockEntity> getBlockEntityType() { return GreenstoneBlockEntities.GREENSTONE_PISTON; }
        @Nullable @Override protected BlockEntityTicker<GreenstonePistonBlockEntity> getServerTicker() { return GreenstonePistonBlockEntity::tick; }
    }

    public static final class GreenstoneLampBlock extends MachineBlock<GreenstoneLampBlockEntity> {
        public GreenstoneLampBlock() { super(FabricBlockSettings.create().hardness(2.0F).luminance(0).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GreenstoneLampBlockEntity(p,s); }
        @Override protected BlockEntityType<GreenstoneLampBlockEntity> getBlockEntityType() { return GreenstoneBlockEntities.GREENSTONE_LAMP; }
        @Nullable @Override protected BlockEntityTicker<GreenstoneLampBlockEntity> getServerTicker() { return GreenstoneLampBlockEntity::tick; }
    }

    public static final class GreenstonePlateBlock extends MachineBlock<GreenstonePlateBlockEntity> {
        public GreenstonePlateBlock() { super(FabricBlockSettings.create().hardness(2.0F).luminance(3).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GreenstonePlateBlockEntity(p,s); }
        @Override protected BlockEntityType<GreenstonePlateBlockEntity> getBlockEntityType() { return GreenstoneBlockEntities.GREENSTONE_PLATE; }
        @Nullable @Override protected BlockEntityTicker<GreenstonePlateBlockEntity> getServerTicker() { return GreenstonePlateBlockEntity::tick; }
    }

    public static final class GreenstoneDiodeBlock extends MachineBlock<GreenstoneDiodeBlockEntity> {
        public GreenstoneDiodeBlock() { super(FabricBlockSettings.create().hardness(3.0F).luminance(7).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new GreenstoneDiodeBlockEntity(p,st); }
        @Override protected BlockEntityType<GreenstoneDiodeBlockEntity> getBlockEntityType() { return GreenstoneBlockEntities.GREENSTONE_DIODE; }
        @Nullable @Override protected BlockEntityTicker<GreenstoneDiodeBlockEntity> getServerTicker() { return GreenstoneDiodeBlockEntity::tick; }
    }

    public static final class GreenstoneLatchBlock extends MachineBlock<GreenstoneLatchBlockEntity> {
        public GreenstoneLatchBlock() { super(FabricBlockSettings.create().hardness(3.0F).luminance(7).mapColor(MapColor.DARK_GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new GreenstoneLatchBlockEntity(p,st); }
        @Override protected BlockEntityType<GreenstoneLatchBlockEntity> getBlockEntityType() { return GreenstoneBlockEntities.GREENSTONE_LATCH; }
        @Nullable @Override protected BlockEntityTicker<GreenstoneLatchBlockEntity> getServerTicker() { return GreenstoneLatchBlockEntity::tick; }
    }

    public static final class GreenstoneSplitterBlock extends MachineBlock<GreenstoneSplitterBlockEntity> {
        public GreenstoneSplitterBlock() { super(FabricBlockSettings.create().hardness(3.0F).luminance(7).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new GreenstoneSplitterBlockEntity(p,st); }
        @Override protected BlockEntityType<GreenstoneSplitterBlockEntity> getBlockEntityType() { return GreenstoneBlockEntities.GREENSTONE_SPLITTER; }
        @Nullable @Override protected BlockEntityTicker<GreenstoneSplitterBlockEntity> getServerTicker() { return GreenstoneSplitterBlockEntity::tick; }
    }

    public static final class GreenstoneRelayArrayBlock extends MachineBlock<GreenstoneRelayArrayBlockEntity> {
        public GreenstoneRelayArrayBlock() { super(FabricBlockSettings.create().hardness(4.0F).luminance(8).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new GreenstoneRelayArrayBlockEntity(p,st); }
        @Override protected BlockEntityType<GreenstoneRelayArrayBlockEntity> getBlockEntityType() { return GreenstoneBlockEntities.GREENSTONE_RELAY_ARRAY; }
        @Nullable @Override protected BlockEntityTicker<GreenstoneRelayArrayBlockEntity> getServerTicker() { return GreenstoneRelayArrayBlockEntity::tick; }
    }

    public static final class GreenstoneAndGateBlock extends MachineBlock<GreenstoneAndGateBlockEntity> {
        public GreenstoneAndGateBlock() { super(FabricBlockSettings.create().hardness(3.0F).luminance(7).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new GreenstoneAndGateBlockEntity(p,st); }
        @Override protected BlockEntityType<GreenstoneAndGateBlockEntity> getBlockEntityType() { return GreenstoneBlockEntities.GREENSTONE_AND_GATE; }
        @Nullable @Override protected BlockEntityTicker<GreenstoneAndGateBlockEntity> getServerTicker() { return GreenstoneAndGateBlockEntity::tick; }
    }

    public static final class GreenstoneOrGateBlock extends MachineBlock<GreenstoneOrGateBlockEntity> {
        public GreenstoneOrGateBlock() { super(FabricBlockSettings.create().hardness(3.0F).luminance(7).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new GreenstoneOrGateBlockEntity(p,st); }
        @Override protected BlockEntityType<GreenstoneOrGateBlockEntity> getBlockEntityType() { return GreenstoneBlockEntities.GREENSTONE_OR_GATE; }
        @Nullable @Override protected BlockEntityTicker<GreenstoneOrGateBlockEntity> getServerTicker() { return GreenstoneOrGateBlockEntity::tick; }
    }
    private GreenstoneBlocks() {}
}

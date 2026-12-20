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
    private GreenstoneBlocks() {}
}

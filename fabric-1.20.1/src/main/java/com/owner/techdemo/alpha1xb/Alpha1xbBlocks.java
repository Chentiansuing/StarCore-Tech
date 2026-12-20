package com.owner.techdemo.alpha1xb;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha1xb.entity.*;
import com.owner.techdemo.block.MachineBlock;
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
 * build110a 方块 - 量大管饱 2.0：核电/传动/摇杆/红石/滑轮/铁箱/铝/打印机/路牌/核弹/生态肥料/快风扇。
 * 功能方块的 BE 引用只在方法内（运行时），构造器不读 BE 静态字段（三次崩溃教训）。
 */
public final class Alpha1xbBlocks {

    // 功能方块
    public static final Block REDSTONE_RANDOMIZER = new RedstoneRandomizer();
    public static final Block REDSTONE_REPEATER = new RedstoneRepeater();
    public static final Block IRON_CHEST = new IronChest();
    public static final Block NUKE_FACTORY = new NukeFactory();
    public static final Block FAST_FAN = new FastFan();
    public static final Block PRINTER = new Printer();

    // 核电站系列
    public static final Block NUCLEAR_REACTOR_MK2 = simple(9F, MapColor.GREEN);
    public static final Block NUCLEAR_COOLING_PUMP = simple(7F, MapColor.LIGHT_BLUE);
    public static final Block NUCLEAR_FUEL_REFINERY = simple(8F, MapColor.LIME);
    public static final Block NUCLEAR_WASTE_BARREL = simple(6F, MapColor.YELLOW);
    public static final Block NUCLEAR_CONTROL_PANEL = simple(5F, MapColor.CYAN);
    public static final Block NUCLEAR_TURBINE_HOUSING = simple(8F, MapColor.WHITE);

    // 传动系列
    public static final Block TRANSMISSION_SHAFT = simple(4F, MapColor.IRON_GRAY);
    public static final Block TRANSMISSION_GEAR = simple(4F, MapColor.GRAY);
    public static final Block TRANSMISSION_CLUTCH = simple(5F, MapColor.GOLD);
    public static final Block TRANSMISSION_BEARING = simple(4F, MapColor.STONE_GRAY);
    public static final Block TRANSMISSION_JOINT = simple(4F, MapColor.IRON_GRAY);

    // 摇杆 + 滑轮系列
    public static final Block JOYSTICK = simple(3F, MapColor.RED);
    public static final Block PULLEY_BLOCK = simple(5F, MapColor.BROWN);
    public static final Block PULLEY_ROPE = simple(2F, MapColor.YELLOW);
    public static final Block PULLEY_WINCH = simple(6F, MapColor.IRON_GRAY);
    public static final Block PULLEY_ANCHOR = simple(5F, MapColor.STONE_GRAY);

    // 铝系列
    public static final Block ALUMINUM_ORE = simple(4F, MapColor.LIGHT_GRAY);
    public static final Block ALUMINUM_BLOCK = simple(5F, MapColor.WHITE);
    public static final Block ALUMINUM_INGOT_BLOCK = simple(5F, MapColor.IRON_GRAY);
    public static final Block ALUMINUM_PLATE = simple(4F, MapColor.LIGHT_BLUE);
    public static final Block ALUMINUM_FOIL = simple(1F, MapColor.WHITE);

    // 其他
    public static final Block ROADSIGN = simple(2F, MapColor.BLUE);
    public static final Block ECO_FERTILIZER = simple(2F, MapColor.GREEN);
    public static final Block GITHUB_PORTAL = new Block(FabricBlockSettings.create().hardness(6F).luminance(12).mapColor(MapColor.BLACK));
    public static final Block TOY_NUKE_DISPLAY = simple(4F, MapColor.RED);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("redstone_randomizer", REDSTONE_RANDOMIZER); reg("redstone_repeater", REDSTONE_REPEATER);
        reg("iron_chest", IRON_CHEST); reg("nuke_factory", NUKE_FACTORY);
        reg("fast_fan", FAST_FAN); reg("printer", PRINTER);
        reg("nuclear_reactor_mk2", NUCLEAR_REACTOR_MK2); reg("nuclear_cooling_pump", NUCLEAR_COOLING_PUMP);
        reg("nuclear_fuel_refinery", NUCLEAR_FUEL_REFINERY); reg("nuclear_waste_barrel", NUCLEAR_WASTE_BARREL);
        reg("nuclear_control_panel", NUCLEAR_CONTROL_PANEL); reg("nuclear_turbine_housing", NUCLEAR_TURBINE_HOUSING);
        reg("transmission_shaft", TRANSMISSION_SHAFT); reg("transmission_gear", TRANSMISSION_GEAR);
        reg("transmission_clutch", TRANSMISSION_CLUTCH); reg("transmission_bearing", TRANSMISSION_BEARING);
        reg("transmission_joint", TRANSMISSION_JOINT);
        reg("joystick", JOYSTICK); reg("pulley_block", PULLEY_BLOCK); reg("pulley_rope", PULLEY_ROPE);
        reg("pulley_winch", PULLEY_WINCH); reg("pulley_anchor", PULLEY_ANCHOR);
        reg("aluminum_ore", ALUMINUM_ORE); reg("aluminum_block", ALUMINUM_BLOCK);
        reg("aluminum_ingot_block", ALUMINUM_INGOT_BLOCK); reg("aluminum_plate", ALUMINUM_PLATE);
        reg("aluminum_foil", ALUMINUM_FOIL);
        reg("roadsign", ROADSIGN); reg("eco_fertilizer", ECO_FERTILIZER);
        reg("github_portal", GITHUB_PORTAL); reg("toy_nuke_display", TOY_NUKE_DISPLAY);
    }

    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    // 功能方块：BE 引用只在方法内
    public static final class RedstoneRandomizer extends MachineBlock<RedstoneRandomizerBlockEntity> {
        public RedstoneRandomizer() { super(FabricBlockSettings.create().hardness(3F).luminance(4).mapColor(MapColor.RED)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RedstoneRandomizerBlockEntity(p,s); }
        @Override protected BlockEntityType<RedstoneRandomizerBlockEntity> getBlockEntityType() { return Alpha1xbBlockEntities.REDSTONE_RANDOMIZER; }
        @Nullable @Override protected BlockEntityTicker<RedstoneRandomizerBlockEntity> getServerTicker() { return RedstoneRandomizerBlockEntity::tick; }
    }
    public static final class RedstoneRepeater extends MachineBlock<RedstoneRepeaterBlockEntity> {
        public RedstoneRepeater() { super(FabricBlockSettings.create().hardness(3F).luminance(4).mapColor(MapColor.RED)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RedstoneRepeaterBlockEntity(p,s); }
        @Override protected BlockEntityType<RedstoneRepeaterBlockEntity> getBlockEntityType() { return Alpha1xbBlockEntities.REDSTONE_REPEATER; }
        @Nullable @Override protected BlockEntityTicker<RedstoneRepeaterBlockEntity> getServerTicker() { return RedstoneRepeaterBlockEntity::tick; }
    }
    public static final class IronChest extends MachineBlock<IronChestBlockEntity> {
        public IronChest() { super(FabricBlockSettings.create().hardness(6F).mapColor(MapColor.IRON_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new IronChestBlockEntity(p,s); }
        @Override protected BlockEntityType<IronChestBlockEntity> getBlockEntityType() { return Alpha1xbBlockEntities.IRON_CHEST; }
        @Nullable @Override protected BlockEntityTicker<IronChestBlockEntity> getServerTicker() { return null; }
    }
    public static final class NukeFactory extends MachineBlock<NukeFactoryBlockEntity> {
        public NukeFactory() { super(FabricBlockSettings.create().hardness(9F).luminance(8).mapColor(MapColor.RED)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NukeFactoryBlockEntity(p,s); }
        @Override protected BlockEntityType<NukeFactoryBlockEntity> getBlockEntityType() { return Alpha1xbBlockEntities.NUKE_FACTORY; }
        @Nullable @Override protected BlockEntityTicker<NukeFactoryBlockEntity> getServerTicker() { return NukeFactoryBlockEntity::tick; }
    }
    public static final class FastFan extends MachineBlock<FastFanBlockEntity> {
        public FastFan() { super(FabricBlockSettings.create().hardness(3F).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new FastFanBlockEntity(p,s); }
        @Override protected BlockEntityType<FastFanBlockEntity> getBlockEntityType() { return Alpha1xbBlockEntities.FAST_FAN; }
        @Nullable @Override protected BlockEntityTicker<FastFanBlockEntity> getServerTicker() { return FastFanBlockEntity::tick; }
    }
    public static final class Printer extends MachineBlock<PrinterBlockEntity> {
        public Printer() { super(FabricBlockSettings.create().hardness(3F).luminance(4).mapColor(MapColor.WHITE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PrinterBlockEntity(p,s); }
        @Override protected BlockEntityType<PrinterBlockEntity> getBlockEntityType() { return Alpha1xbBlockEntities.PRINTER; }
        @Nullable @Override protected BlockEntityTicker<PrinterBlockEntity> getServerTicker() { return PrinterBlockEntity::tick; }
    }
}

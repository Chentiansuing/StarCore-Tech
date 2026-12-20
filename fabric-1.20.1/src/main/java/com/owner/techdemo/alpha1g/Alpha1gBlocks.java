package com.owner.techdemo.alpha1g;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha1g.entity.*;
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

/** build379a 智能存储网络 - 10 功能块 + 22 网络部件。AE2 风格，纯科技。 */
public final class Alpha1gBlocks {
    // 10 功能块
    public static final Block NET_STORAGE_CORE = new NetStorageCore();
    public static final Block STORAGE_DRIVE = new StorageDrive();
    public static final Block NET_CONTROLLER = new NetController();
    public static final Block NET_CRAFT_CORE = new NetCraftCore();
    public static final Block CRAFTING_PROCESSOR = new CraftingProcessor();
    public static final Block NET_ITEM_INTERFACE = new NetItemInterface();
    public static final Block NET_PATTERN_ENCODER = new NetPatternEncoder();
    public static final Block NET_CHANNEL_ROUTER = new NetChannelRouter();
    public static final Block NET_TERMINAL = new NetTerminal();
    public static final Block NET_ENERGY_CELL = new NetEnergyCell();

    // 总线/线缆/终端
    public static final Block ITEM_STORAGE_BUS = simple(4F, MapColor.CYAN);
    public static final Block FLUID_STORAGE_BUS = simple(4F, MapColor.BLUE);
    public static final Block NET_CABLE_ADV = simple(2F, MapColor.PURPLE);
    public static final Block NET_WIRELESS_ACCESS = new Block(FabricBlockSettings.create().hardness(4F).luminance(8).mapColor(MapColor.CYAN));
    public static final Block NET_RELAY = simple(3F, MapColor.LIGHT_GRAY);
    public static final Block NET_FLUID_INTERFACE = simple(4F, MapColor.BLUE);
    public static final Block NET_ITEM_EXPORT = simple(4F, MapColor.ORANGE);
    public static final Block NET_ITEM_IMPORT = simple(4F, MapColor.LIME);
    public static final Block NET_LEVEL_EMITTER = simple(3F, MapColor.YELLOW);
    public static final Block NET_SECURITY_TERMINAL = simple(5F, MapColor.RED);
    public static final Block NET_CRAFTING_TERMINAL = simple(5F, MapColor.MAGENTA);
    public static final Block NET_DRIVE_BAY = simple(6F, MapColor.GRAY);
    public static final Block NET_PATTERN_ACCESS = simple(4F, MapColor.PURPLE);

    // 合成/存储部件
    public static final Block CRAFTING_UNIT = simple(5F, MapColor.LIGHT_BLUE);
    public static final Block PATTERN_PROVIDER = simple(5F, MapColor.PURPLE);
    public static final Block CRAFTING_MONITOR = new Block(FabricBlockSettings.create().hardness(3F).luminance(10).mapColor(MapColor.CYAN));
    public static final Block CRAFTING_ACCELERATOR = simple(6F, MapColor.GOLD);
    public static final Block STORAGE_MONITOR = new Block(FabricBlockSettings.create().hardness(3F).luminance(9).mapColor(MapColor.LIME));
    public static final Block NET_WIRELESS_BRIDGE = simple(4F, MapColor.CYAN);
    public static final Block NETWORK_NODE = simple(3F, MapColor.STONE_GRAY);
    public static final Block NET_PATTERN_STORAGE = simple(4F, MapColor.PURPLE);
    public static final Block NET_CABLE_JUNCTION = simple(2F, MapColor.PURPLE);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("net_storage_core", NET_STORAGE_CORE); reg("storage_drive", STORAGE_DRIVE);
        reg("net_controller", NET_CONTROLLER); reg("net_craft_core", NET_CRAFT_CORE);
        reg("crafting_processor", CRAFTING_PROCESSOR); reg("net_item_interface", NET_ITEM_INTERFACE);
        reg("net_pattern_encoder", NET_PATTERN_ENCODER); reg("net_channel_router", NET_CHANNEL_ROUTER);
        reg("net_terminal", NET_TERMINAL); reg("net_energy_cell", NET_ENERGY_CELL);
        reg("item_storage_bus", ITEM_STORAGE_BUS); reg("fluid_storage_bus", FLUID_STORAGE_BUS);
        reg("net_cable_adv", NET_CABLE_ADV); reg("net_wireless_access", NET_WIRELESS_ACCESS);
        reg("net_relay", NET_RELAY); reg("net_fluid_interface", NET_FLUID_INTERFACE);
        reg("net_item_export", NET_ITEM_EXPORT); reg("net_item_import", NET_ITEM_IMPORT);
        reg("net_level_emitter", NET_LEVEL_EMITTER); reg("net_security_terminal", NET_SECURITY_TERMINAL);
        reg("net_crafting_terminal", NET_CRAFTING_TERMINAL); reg("net_drive_bay", NET_DRIVE_BAY);
        reg("net_pattern_access", NET_PATTERN_ACCESS);
        reg("crafting_unit", CRAFTING_UNIT); reg("pattern_provider", PATTERN_PROVIDER);
        reg("crafting_monitor", CRAFTING_MONITOR); reg("crafting_accelerator", CRAFTING_ACCELERATOR);
        reg("storage_monitor", STORAGE_MONITOR); reg("net_wireless_bridge", NET_WIRELESS_BRIDGE);
        reg("network_node", NETWORK_NODE); reg("net_pattern_storage", NET_PATTERN_STORAGE);
        reg("net_cable_junction", NET_CABLE_JUNCTION);
    }
    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    public static final class NetStorageCore extends MachineBlock<NetStorageCoreBlockEntity> {
        public NetStorageCore() { super(FabricBlockSettings.create().hardness(8F).luminance(10).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NetStorageCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<NetStorageCoreBlockEntity> getBlockEntityType() { return Alpha1gBlockEntities.NET_STORAGE_CORE; }
        @Nullable @Override protected BlockEntityTicker<NetStorageCoreBlockEntity> getServerTicker() { return NetStorageCoreBlockEntity::tick; }
    }
    public static final class StorageDrive extends MachineBlock<StorageDriveBlockEntity> {
        public StorageDrive() { super(FabricBlockSettings.create().hardness(6F).luminance(4).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new StorageDriveBlockEntity(p,s); }
        @Override protected BlockEntityType<StorageDriveBlockEntity> getBlockEntityType() { return Alpha1gBlockEntities.STORAGE_DRIVE; }
        @Nullable @Override protected BlockEntityTicker<StorageDriveBlockEntity> getServerTicker() { return StorageDriveBlockEntity::tick; }
    }
    public static final class NetController extends MachineBlock<NetControllerBlockEntity> {
        public NetController() { super(FabricBlockSettings.create().hardness(9F).luminance(14).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NetControllerBlockEntity(p,s); }
        @Override protected BlockEntityType<NetControllerBlockEntity> getBlockEntityType() { return Alpha1gBlockEntities.NET_CONTROLLER; }
        @Nullable @Override protected BlockEntityTicker<NetControllerBlockEntity> getServerTicker() { return NetControllerBlockEntity::tick; }
    }
    public static final class NetCraftCore extends MachineBlock<NetCraftCoreBlockEntity> {
        public NetCraftCore() { super(FabricBlockSettings.create().hardness(8F).luminance(10).mapColor(MapColor.MAGENTA)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NetCraftCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<NetCraftCoreBlockEntity> getBlockEntityType() { return Alpha1gBlockEntities.NET_CRAFT_CORE; }
        @Nullable @Override protected BlockEntityTicker<NetCraftCoreBlockEntity> getServerTicker() { return NetCraftCoreBlockEntity::tick; }
    }
    public static final class CraftingProcessor extends MachineBlock<CraftingProcessorBlockEntity> {
        public CraftingProcessor() { super(FabricBlockSettings.create().hardness(6F).luminance(6).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new CraftingProcessorBlockEntity(p,s); }
        @Override protected BlockEntityType<CraftingProcessorBlockEntity> getBlockEntityType() { return Alpha1gBlockEntities.CRAFTING_PROCESSOR; }
        @Nullable @Override protected BlockEntityTicker<CraftingProcessorBlockEntity> getServerTicker() { return CraftingProcessorBlockEntity::tick; }
    }
    public static final class NetItemInterface extends MachineBlock<NetItemInterfaceBlockEntity> {
        public NetItemInterface() { super(FabricBlockSettings.create().hardness(5F).luminance(6).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NetItemInterfaceBlockEntity(p,s); }
        @Override protected BlockEntityType<NetItemInterfaceBlockEntity> getBlockEntityType() { return Alpha1gBlockEntities.NET_ITEM_INTERFACE; }
        @Nullable @Override protected BlockEntityTicker<NetItemInterfaceBlockEntity> getServerTicker() { return NetItemInterfaceBlockEntity::tick; }
    }
    public static final class NetPatternEncoder extends MachineBlock<NetPatternEncoderBlockEntity> {
        public NetPatternEncoder() { super(FabricBlockSettings.create().hardness(5F).luminance(6).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NetPatternEncoderBlockEntity(p,s); }
        @Override protected BlockEntityType<NetPatternEncoderBlockEntity> getBlockEntityType() { return Alpha1gBlockEntities.NET_PATTERN_ENCODER; }
        @Nullable @Override protected BlockEntityTicker<NetPatternEncoderBlockEntity> getServerTicker() { return NetPatternEncoderBlockEntity::tick; }
    }
    public static final class NetChannelRouter extends MachineBlock<NetChannelRouterBlockEntity> {
        public NetChannelRouter() { super(FabricBlockSettings.create().hardness(5F).luminance(5).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NetChannelRouterBlockEntity(p,s); }
        @Override protected BlockEntityType<NetChannelRouterBlockEntity> getBlockEntityType() { return Alpha1gBlockEntities.NET_CHANNEL_ROUTER; }
        @Nullable @Override protected BlockEntityTicker<NetChannelRouterBlockEntity> getServerTicker() { return NetChannelRouterBlockEntity::tick; }
    }
    public static final class NetTerminal extends MachineBlock<NetTerminalBlockEntity> {
        public NetTerminal() { super(FabricBlockSettings.create().hardness(4F).luminance(12).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NetTerminalBlockEntity(p,s); }
        @Override protected BlockEntityType<NetTerminalBlockEntity> getBlockEntityType() { return Alpha1gBlockEntities.NET_TERMINAL; }
        @Nullable @Override protected BlockEntityTicker<NetTerminalBlockEntity> getServerTicker() { return NetTerminalBlockEntity::tick; }
    }
    public static final class NetEnergyCell extends MachineBlock<NetEnergyCellBlockEntity> {
        public NetEnergyCell() { super(FabricBlockSettings.create().hardness(6F).luminance(8).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NetEnergyCellBlockEntity(p,s); }
        @Override protected BlockEntityType<NetEnergyCellBlockEntity> getBlockEntityType() { return Alpha1gBlockEntities.NET_ENERGY_CELL; }
        @Nullable @Override protected BlockEntityTicker<NetEnergyCellBlockEntity> getServerTicker() { return NetEnergyCellBlockEntity::tick; }
    }
}

package com.owner.techdemo.alpha1h;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha1h.entity.*;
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

/** build473b 自动物流与铁路 - 10 功能块 + 22 物流部件。纯科技。 */
public final class Alpha1hBlocks {
    // 10 功能块
    public static final Block CARGO_STATION = new CargoStation();
    public static final Block CARGO_DISPATCHER = new CargoDispatcher();
    public static final Block LOGISTICS_SORTER = new LogisticsSorter();
    public static final Block RAIL_BOOSTER_ADV = new RailBoosterAdv();
    public static final Block RAIL_LOADER = new RailLoader();
    public static final Block RAIL_UNLOADER = new RailUnloader();
    public static final Block LOGISTICS_HUB = new LogisticsHub();
    public static final Block FREIGHT_CONTROLLER = new FreightController();
    public static final Block RAIL_SCALE = new RailScale();
    public static final Block LOGISTICS_MONITOR = new LogisticsMonitor();

    // 轨道系列
    public static final Block RAIL_JUNCTION = simple(5F, MapColor.IRON_GRAY);
    public static final Block RAIL_BRAKE = simple(4F, MapColor.RED);
    public static final Block RAIL_SIGNAL = new Block(FabricBlockSettings.create().hardness(3F).luminance(12).mapColor(MapColor.LIME));
    public static final Block RAIL_SWITCH = simple(5F, MapColor.ORANGE);
    public static final Block RAIL_BUFFER = simple(4F, MapColor.STONE_GRAY);
    public static final Block RAIL_POWERED = simple(5F, MapColor.GOLD);
    public static final Block RAIL_DETECTOR = simple(4F, MapColor.CYAN);
    public static final Block RAIL_SCALE_PART = simple(4F, MapColor.LIGHT_GRAY);

    // 货运/物流部件
    public static final Block CARGO_TERMINAL = simple(6F, MapColor.BLUE);
    public static final Block CARGO_LOADER = simple(5F, MapColor.ORANGE);
    public static final Block CARGO_UNLOADER = simple(5F, MapColor.LIME);
    public static final Block CARGO_ROUTER = simple(5F, MapColor.PURPLE);
    public static final Block LOGISTICS_CONVEYOR_ADV = simple(3F, MapColor.GRAY);
    public static final Block LOGISTICS_MERGER = simple(4F, MapColor.RED);
    public static final Block LOGISTICS_ELEVATOR = simple(6F, MapColor.LIGHT_BLUE);
    public static final Block LOGISTICS_BRIDGE = simple(6F, MapColor.STONE_GRAY);
    public static final Block DISPATCH_TERMINAL = new Block(FabricBlockSettings.create().hardness(4F).luminance(10).mapColor(MapColor.CYAN));
    public static final Block ROUTE_SIGN = simple(2F, MapColor.YELLOW);
    public static final Block LOADING_DOCK = simple(5F, MapColor.GOLD);
    public static final Block UNLOADING_DOCK = simple(5F, MapColor.LIME);

    // 矿车物品
    public static final Block MINECART_CHEST_ADV = simple(4F, MapColor.BROWN);
    public static final Block MINECART_TANK = simple(4F, MapColor.BLUE);
    public static final Block MINECART_HOPPER = simple(4F, MapColor.GRAY);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("cargo_station", CARGO_STATION); reg("cargo_dispatcher", CARGO_DISPATCHER);
        reg("logistics_sorter", LOGISTICS_SORTER); reg("rail_booster_adv", RAIL_BOOSTER_ADV);
        reg("rail_loader", RAIL_LOADER); reg("rail_unloader", RAIL_UNLOADER);
        reg("logistics_hub", LOGISTICS_HUB); reg("freight_controller", FREIGHT_CONTROLLER);
        reg("rail_scale", RAIL_SCALE); reg("logistics_monitor", LOGISTICS_MONITOR);
        reg("rail_junction", RAIL_JUNCTION); reg("rail_brake", RAIL_BRAKE);
        reg("rail_signal", RAIL_SIGNAL); reg("rail_switch", RAIL_SWITCH);
        reg("rail_buffer", RAIL_BUFFER); reg("rail_powered", RAIL_POWERED);
        reg("rail_detector", RAIL_DETECTOR); reg("rail_scale_part", RAIL_SCALE_PART);
        reg("cargo_terminal", CARGO_TERMINAL); reg("cargo_loader", CARGO_LOADER);
        reg("cargo_unloader", CARGO_UNLOADER); reg("cargo_router", CARGO_ROUTER);
        reg("logistics_conveyor_adv", LOGISTICS_CONVEYOR_ADV); reg("logistics_merger", LOGISTICS_MERGER);
        reg("logistics_elevator", LOGISTICS_ELEVATOR); reg("logistics_bridge", LOGISTICS_BRIDGE);
        reg("dispatch_terminal", DISPATCH_TERMINAL); reg("route_sign", ROUTE_SIGN);
        reg("loading_dock", LOADING_DOCK); reg("unloading_dock", UNLOADING_DOCK);
        reg("minecart_chest_adv", MINECART_CHEST_ADV); reg("minecart_tank", MINECART_TANK);
        reg("minecart_hopper", MINECART_HOPPER);
    }
    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    public static final class CargoStation extends MachineBlock<CargoStationBlockEntity> {
        public CargoStation() { super(FabricBlockSettings.create().hardness(6F).luminance(6).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new CargoStationBlockEntity(p,s); }
        @Override protected BlockEntityType<CargoStationBlockEntity> getBlockEntityType() { return Alpha1hBlockEntities.CARGO_STATION; }
        @Nullable @Override protected BlockEntityTicker<CargoStationBlockEntity> getServerTicker() { return CargoStationBlockEntity::tick; }
    }
    public static final class CargoDispatcher extends MachineBlock<CargoDispatcherBlockEntity> {
        public CargoDispatcher() { super(FabricBlockSettings.create().hardness(7F).luminance(8).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new CargoDispatcherBlockEntity(p,s); }
        @Override protected BlockEntityType<CargoDispatcherBlockEntity> getBlockEntityType() { return Alpha1hBlockEntities.CARGO_DISPATCHER; }
        @Nullable @Override protected BlockEntityTicker<CargoDispatcherBlockEntity> getServerTicker() { return CargoDispatcherBlockEntity::tick; }
    }
    public static final class LogisticsSorter extends MachineBlock<LogisticsSorterBlockEntity> {
        public LogisticsSorter() { super(FabricBlockSettings.create().hardness(5F).luminance(5).mapColor(MapColor.MAGENTA)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new LogisticsSorterBlockEntity(p,s); }
        @Override protected BlockEntityType<LogisticsSorterBlockEntity> getBlockEntityType() { return Alpha1hBlockEntities.LOGISTICS_SORTER; }
        @Nullable @Override protected BlockEntityTicker<LogisticsSorterBlockEntity> getServerTicker() { return LogisticsSorterBlockEntity::tick; }
    }
    public static final class RailBoosterAdv extends MachineBlock<RailBoosterAdvBlockEntity> {
        public RailBoosterAdv() { super(FabricBlockSettings.create().hardness(5F).luminance(7).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RailBoosterAdvBlockEntity(p,s); }
        @Override protected BlockEntityType<RailBoosterAdvBlockEntity> getBlockEntityType() { return Alpha1hBlockEntities.RAIL_BOOSTER_ADV; }
        @Nullable @Override protected BlockEntityTicker<RailBoosterAdvBlockEntity> getServerTicker() { return RailBoosterAdvBlockEntity::tick; }
    }
    public static final class RailLoader extends MachineBlock<RailLoaderBlockEntity> {
        public RailLoader() { super(FabricBlockSettings.create().hardness(5F).luminance(5).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RailLoaderBlockEntity(p,s); }
        @Override protected BlockEntityType<RailLoaderBlockEntity> getBlockEntityType() { return Alpha1hBlockEntities.RAIL_LOADER; }
        @Nullable @Override protected BlockEntityTicker<RailLoaderBlockEntity> getServerTicker() { return RailLoaderBlockEntity::tick; }
    }
    public static final class RailUnloader extends MachineBlock<RailUnloaderBlockEntity> {
        public RailUnloader() { super(FabricBlockSettings.create().hardness(5F).luminance(5).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RailUnloaderBlockEntity(p,s); }
        @Override protected BlockEntityType<RailUnloaderBlockEntity> getBlockEntityType() { return Alpha1hBlockEntities.RAIL_UNLOADER; }
        @Nullable @Override protected BlockEntityTicker<RailUnloaderBlockEntity> getServerTicker() { return RailUnloaderBlockEntity::tick; }
    }
    public static final class LogisticsHub extends MachineBlock<LogisticsHubBlockEntity> {
        public LogisticsHub() { super(FabricBlockSettings.create().hardness(8F).luminance(10).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new LogisticsHubBlockEntity(p,s); }
        @Override protected BlockEntityType<LogisticsHubBlockEntity> getBlockEntityType() { return Alpha1hBlockEntities.LOGISTICS_HUB; }
        @Nullable @Override protected BlockEntityTicker<LogisticsHubBlockEntity> getServerTicker() { return LogisticsHubBlockEntity::tick; }
    }
    public static final class FreightController extends MachineBlock<FreightControllerBlockEntity> {
        public FreightController() { super(FabricBlockSettings.create().hardness(6F).luminance(8).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new FreightControllerBlockEntity(p,s); }
        @Override protected BlockEntityType<FreightControllerBlockEntity> getBlockEntityType() { return Alpha1hBlockEntities.FREIGHT_CONTROLLER; }
        @Nullable @Override protected BlockEntityTicker<FreightControllerBlockEntity> getServerTicker() { return FreightControllerBlockEntity::tick; }
    }
    public static final class RailScale extends MachineBlock<RailScaleBlockEntity> {
        public RailScale() { super(FabricBlockSettings.create().hardness(5F).luminance(4).mapColor(MapColor.LIGHT_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RailScaleBlockEntity(p,s); }
        @Override protected BlockEntityType<RailScaleBlockEntity> getBlockEntityType() { return Alpha1hBlockEntities.RAIL_SCALE; }
        @Nullable @Override protected BlockEntityTicker<RailScaleBlockEntity> getServerTicker() { return RailScaleBlockEntity::tick; }
    }
    public static final class LogisticsMonitor extends MachineBlock<LogisticsMonitorBlockEntity> {
        public LogisticsMonitor() { super(FabricBlockSettings.create().hardness(4F).luminance(11).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new LogisticsMonitorBlockEntity(p,s); }
        @Override protected BlockEntityType<LogisticsMonitorBlockEntity> getBlockEntityType() { return Alpha1hBlockEntities.LOGISTICS_MONITOR; }
        @Nullable @Override protected BlockEntityTicker<LogisticsMonitorBlockEntity> getServerTicker() { return LogisticsMonitorBlockEntity::tick; }
    }
}

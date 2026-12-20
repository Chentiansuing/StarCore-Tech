package com.owner.techdemo.alpha2a;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha2a.entity.*;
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

/** Alpha2 build15a 先进发电与智能电网 - 10 功能块 + 23 电网部件。纯科技。 */
public final class Alpha2aBlocks {
    // 10 功能块
    public static final Block GAS_TURBINE_GEN2 = new GasTurbineGen2();
    public static final Block SOLAR_ARRAY_GEN2 = new SolarArrayGen2();
    public static final Block GRID_TRANSFORMER = new GridTransformer();
    public static final Block GRID_DISTRIBUTOR = new GridDistributor();
    public static final Block GRID_METER = new GridMeter();
    public static final Block GRID_BREAKER = new GridBreaker();
    public static final Block GRID_BATTERY_BANK = new GridBatteryBank();
    public static final Block GRID_CONTROLLER = new GridController();
    public static final Block ENERGY_STORAGE_CORE = new EnergyStorageCore();
    public static final Block GRID_MONITOR = new GridMonitor();

    // 发电系列
    public static final Block WIND_TURBINE_GEN2 = simple(7F, MapColor.WHITE);
    public static final Block HYDRO_TURBINE_GEN2 = simple(7F, MapColor.BLUE);
    public static final Block GEOTHERMAL_GENERATOR = simple(9F, MapColor.ORANGE);
    public static final Block FUSION_GENERATOR_MK4 = new Block(FabricBlockSettings.create().hardness(12F).luminance(15).mapColor(MapColor.CYAN));
    public static final Block TURBINE_HOUSING_GEN2 = simple(6F, MapColor.LIGHT_GRAY);
    public static final Block GENERATOR_FRAME = simple(8F, MapColor.GRAY);
    public static final Block COOLANT_LOOP = simple(5F, MapColor.CYAN);
    public static final Block FUEL_INJECTOR = simple(6F, MapColor.ORANGE);
    public static final Block EXHAUST_STACK = simple(5F, MapColor.STONE_GRAY);
    public static final Block EFFICIENCY_MODULE = simple(6F, MapColor.GOLD);

    // 电网部件
    public static final Block GRID_PYLON = simple(8F, MapColor.LIGHT_GRAY);
    public static final Block GRID_SUBSTATION = simple(9F, MapColor.STONE_GRAY);
    public static final Block GRID_CAPACITOR_BANK = simple(6F, MapColor.PURPLE);
    public static final Block GRID_INVERTER = simple(6F, MapColor.BLUE);
    public static final Block GRID_RECTIFIER = simple(6F, MapColor.RED);
    public static final Block GRID_CONVERTER = simple(7F, MapColor.MAGENTA);
    public static final Block GRID_STABILIZER = simple(7F, MapColor.CYAN);
    public static final Block GRID_RELAY_STATION = simple(7F, MapColor.LIME);
    public static final Block POWER_LINE_ADV = simple(3F, MapColor.GOLD);
    public static final Block POWER_JUNCTION_ADV = simple(4F, MapColor.ORANGE);
    public static final Block POWER_SENSOR = simple(4F, MapColor.LIGHT_BLUE);
    public static final Block ENERGY_AMPLIFIER = simple(8F, MapColor.MAGENTA);
    public static final Block ENERGY_ROUTER = simple(8F, MapColor.PURPLE);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("gas_turbine_gen2", GAS_TURBINE_GEN2); reg("solar_array_gen2", SOLAR_ARRAY_GEN2);
        reg("grid_transformer", GRID_TRANSFORMER); reg("grid_distributor", GRID_DISTRIBUTOR);
        reg("grid_meter", GRID_METER); reg("grid_breaker", GRID_BREAKER);
        reg("grid_battery_bank", GRID_BATTERY_BANK); reg("grid_controller", GRID_CONTROLLER);
        reg("energy_storage_core", ENERGY_STORAGE_CORE); reg("grid_monitor", GRID_MONITOR);
        reg("wind_turbine_gen2", WIND_TURBINE_GEN2); reg("hydro_turbine_gen2", HYDRO_TURBINE_GEN2);
        reg("geothermal_generator", GEOTHERMAL_GENERATOR); reg("fusion_generator_mk4", FUSION_GENERATOR_MK4);
        reg("turbine_housing_gen2", TURBINE_HOUSING_GEN2); reg("generator_frame", GENERATOR_FRAME);
        reg("coolant_loop", COOLANT_LOOP); reg("fuel_injector", FUEL_INJECTOR);
        reg("exhaust_stack", EXHAUST_STACK); reg("efficiency_module", EFFICIENCY_MODULE);
        reg("grid_pylon", GRID_PYLON); reg("grid_substation", GRID_SUBSTATION);
        reg("grid_capacitor_bank", GRID_CAPACITOR_BANK); reg("grid_inverter", GRID_INVERTER);
        reg("grid_rectifier", GRID_RECTIFIER); reg("grid_converter", GRID_CONVERTER);
        reg("grid_stabilizer", GRID_STABILIZER); reg("grid_relay_station", GRID_RELAY_STATION);
        reg("power_line_adv", POWER_LINE_ADV); reg("power_junction_adv", POWER_JUNCTION_ADV);
        reg("power_sensor", POWER_SENSOR); reg("energy_amplifier", ENERGY_AMPLIFIER);
        reg("energy_router", ENERGY_ROUTER);
    }
    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    public static final class GasTurbineGen2 extends MachineBlock<GasTurbineGen2BlockEntity> {
        public GasTurbineGen2() { super(FabricBlockSettings.create().hardness(8F).luminance(10).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GasTurbineGen2BlockEntity(p,s); }
        @Override protected BlockEntityType<GasTurbineGen2BlockEntity> getBlockEntityType() { return Alpha2aBlockEntities.GAS_TURBINE_GEN2; }
        @Nullable @Override protected BlockEntityTicker<GasTurbineGen2BlockEntity> getServerTicker() { return GasTurbineGen2BlockEntity::tick; }
    }
    public static final class SolarArrayGen2 extends MachineBlock<SolarArrayGen2BlockEntity> {
        public SolarArrayGen2() { super(FabricBlockSettings.create().hardness(5F).luminance(12).mapColor(MapColor.YELLOW)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SolarArrayGen2BlockEntity(p,s); }
        @Override protected BlockEntityType<SolarArrayGen2BlockEntity> getBlockEntityType() { return Alpha2aBlockEntities.SOLAR_ARRAY_GEN2; }
        @Nullable @Override protected BlockEntityTicker<SolarArrayGen2BlockEntity> getServerTicker() { return SolarArrayGen2BlockEntity::tick; }
    }
    public static final class GridTransformer extends MachineBlock<GridTransformerBlockEntity> {
        public GridTransformer() { super(FabricBlockSettings.create().hardness(7F).luminance(6).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GridTransformerBlockEntity(p,s); }
        @Override protected BlockEntityType<GridTransformerBlockEntity> getBlockEntityType() { return Alpha2aBlockEntities.GRID_TRANSFORMER; }
        @Nullable @Override protected BlockEntityTicker<GridTransformerBlockEntity> getServerTicker() { return GridTransformerBlockEntity::tick; }
    }
    public static final class GridDistributor extends MachineBlock<GridDistributorBlockEntity> {
        public GridDistributor() { super(FabricBlockSettings.create().hardness(7F).luminance(8).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GridDistributorBlockEntity(p,s); }
        @Override protected BlockEntityType<GridDistributorBlockEntity> getBlockEntityType() { return Alpha2aBlockEntities.GRID_DISTRIBUTOR; }
        @Nullable @Override protected BlockEntityTicker<GridDistributorBlockEntity> getServerTicker() { return GridDistributorBlockEntity::tick; }
    }
    public static final class GridMeter extends MachineBlock<GridMeterBlockEntity> {
        public GridMeter() { super(FabricBlockSettings.create().hardness(4F).luminance(9).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GridMeterBlockEntity(p,s); }
        @Override protected BlockEntityType<GridMeterBlockEntity> getBlockEntityType() { return Alpha2aBlockEntities.GRID_METER; }
        @Nullable @Override protected BlockEntityTicker<GridMeterBlockEntity> getServerTicker() { return GridMeterBlockEntity::tick; }
    }
    public static final class GridBreaker extends MachineBlock<GridBreakerBlockEntity> {
        public GridBreaker() { super(FabricBlockSettings.create().hardness(6F).luminance(7).mapColor(MapColor.RED)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GridBreakerBlockEntity(p,s); }
        @Override protected BlockEntityType<GridBreakerBlockEntity> getBlockEntityType() { return Alpha2aBlockEntities.GRID_BREAKER; }
        @Nullable @Override protected BlockEntityTicker<GridBreakerBlockEntity> getServerTicker() { return GridBreakerBlockEntity::tick; }
    }
    public static final class GridBatteryBank extends MachineBlock<GridBatteryBankBlockEntity> {
        public GridBatteryBank() { super(FabricBlockSettings.create().hardness(9F).luminance(6).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GridBatteryBankBlockEntity(p,s); }
        @Override protected BlockEntityType<GridBatteryBankBlockEntity> getBlockEntityType() { return Alpha2aBlockEntities.GRID_BATTERY_BANK; }
        @Nullable @Override protected BlockEntityTicker<GridBatteryBankBlockEntity> getServerTicker() { return GridBatteryBankBlockEntity::tick; }
    }
    public static final class GridController extends MachineBlock<GridControllerBlockEntity> {
        public GridController() { super(FabricBlockSettings.create().hardness(10F).luminance(14).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GridControllerBlockEntity(p,s); }
        @Override protected BlockEntityType<GridControllerBlockEntity> getBlockEntityType() { return Alpha2aBlockEntities.GRID_CONTROLLER; }
        @Nullable @Override protected BlockEntityTicker<GridControllerBlockEntity> getServerTicker() { return GridControllerBlockEntity::tick; }
    }
    public static final class EnergyStorageCore extends MachineBlock<EnergyStorageCoreBlockEntity> {
        public EnergyStorageCore() { super(FabricBlockSettings.create().hardness(12F).luminance(15).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new EnergyStorageCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<EnergyStorageCoreBlockEntity> getBlockEntityType() { return Alpha2aBlockEntities.ENERGY_STORAGE_CORE; }
        @Nullable @Override protected BlockEntityTicker<EnergyStorageCoreBlockEntity> getServerTicker() { return EnergyStorageCoreBlockEntity::tick; }
    }
    public static final class GridMonitor extends MachineBlock<GridMonitorBlockEntity> {
        public GridMonitor() { super(FabricBlockSettings.create().hardness(4F).luminance(11).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GridMonitorBlockEntity(p,s); }
        @Override protected BlockEntityType<GridMonitorBlockEntity> getBlockEntityType() { return Alpha2aBlockEntities.GRID_MONITOR; }
        @Nullable @Override protected BlockEntityTicker<GridMonitorBlockEntity> getServerTicker() { return GridMonitorBlockEntity::tick; }
    }
}

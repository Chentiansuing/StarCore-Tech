package com.owner.techdemo.alpha2a;

import com.owner.techdemo.alpha2a.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Alpha2 build15a 智能电网方块实体注册 */
public final class Alpha2aBlockEntities {
    public static final BlockEntityType<GasTurbineGen2BlockEntity> GAS_TURBINE_GEN2 =
            BlockEntityType.Builder.create(GasTurbineGen2BlockEntity::new, Alpha2aBlocks.GAS_TURBINE_GEN2).build(null);
    public static final BlockEntityType<SolarArrayGen2BlockEntity> SOLAR_ARRAY_GEN2 =
            BlockEntityType.Builder.create(SolarArrayGen2BlockEntity::new, Alpha2aBlocks.SOLAR_ARRAY_GEN2).build(null);
    public static final BlockEntityType<GridTransformerBlockEntity> GRID_TRANSFORMER =
            BlockEntityType.Builder.create(GridTransformerBlockEntity::new, Alpha2aBlocks.GRID_TRANSFORMER).build(null);
    public static final BlockEntityType<GridDistributorBlockEntity> GRID_DISTRIBUTOR =
            BlockEntityType.Builder.create(GridDistributorBlockEntity::new, Alpha2aBlocks.GRID_DISTRIBUTOR).build(null);
    public static final BlockEntityType<GridMeterBlockEntity> GRID_METER =
            BlockEntityType.Builder.create(GridMeterBlockEntity::new, Alpha2aBlocks.GRID_METER).build(null);
    public static final BlockEntityType<GridBreakerBlockEntity> GRID_BREAKER =
            BlockEntityType.Builder.create(GridBreakerBlockEntity::new, Alpha2aBlocks.GRID_BREAKER).build(null);
    public static final BlockEntityType<GridBatteryBankBlockEntity> GRID_BATTERY_BANK =
            BlockEntityType.Builder.create(GridBatteryBankBlockEntity::new, Alpha2aBlocks.GRID_BATTERY_BANK).build(null);
    public static final BlockEntityType<GridControllerBlockEntity> GRID_CONTROLLER =
            BlockEntityType.Builder.create(GridControllerBlockEntity::new, Alpha2aBlocks.GRID_CONTROLLER).build(null);
    public static final BlockEntityType<EnergyStorageCoreBlockEntity> ENERGY_STORAGE_CORE =
            BlockEntityType.Builder.create(EnergyStorageCoreBlockEntity::new, Alpha2aBlocks.ENERGY_STORAGE_CORE).build(null);
    public static final BlockEntityType<GridMonitorBlockEntity> GRID_MONITOR =
            BlockEntityType.Builder.create(GridMonitorBlockEntity::new, Alpha2aBlocks.GRID_MONITOR).build(null);

    public static void register() {
        reg("gas_turbine_gen2", GAS_TURBINE_GEN2); reg("solar_array_gen2", SOLAR_ARRAY_GEN2);
        reg("grid_transformer", GRID_TRANSFORMER); reg("grid_distributor", GRID_DISTRIBUTOR);
        reg("grid_meter", GRID_METER); reg("grid_breaker", GRID_BREAKER);
        reg("grid_battery_bank", GRID_BATTERY_BANK); reg("grid_controller", GRID_CONTROLLER);
        reg("energy_storage_core", ENERGY_STORAGE_CORE); reg("grid_monitor", GRID_MONITOR);
    }
    private static void reg(String id, BlockEntityType<?> t) { Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t); }
    private Alpha2aBlockEntities() {}
}

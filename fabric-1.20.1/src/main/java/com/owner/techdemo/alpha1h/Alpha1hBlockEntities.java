package com.owner.techdemo.alpha1h;

import com.owner.techdemo.alpha1h.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** build473b 自动物流方块实体注册 */
public final class Alpha1hBlockEntities {
    public static final BlockEntityType<CargoStationBlockEntity> CARGO_STATION =
            BlockEntityType.Builder.create(CargoStationBlockEntity::new, Alpha1hBlocks.CARGO_STATION).build(null);
    public static final BlockEntityType<CargoDispatcherBlockEntity> CARGO_DISPATCHER =
            BlockEntityType.Builder.create(CargoDispatcherBlockEntity::new, Alpha1hBlocks.CARGO_DISPATCHER).build(null);
    public static final BlockEntityType<LogisticsSorterBlockEntity> LOGISTICS_SORTER =
            BlockEntityType.Builder.create(LogisticsSorterBlockEntity::new, Alpha1hBlocks.LOGISTICS_SORTER).build(null);
    public static final BlockEntityType<RailBoosterAdvBlockEntity> RAIL_BOOSTER_ADV =
            BlockEntityType.Builder.create(RailBoosterAdvBlockEntity::new, Alpha1hBlocks.RAIL_BOOSTER_ADV).build(null);
    public static final BlockEntityType<RailLoaderBlockEntity> RAIL_LOADER =
            BlockEntityType.Builder.create(RailLoaderBlockEntity::new, Alpha1hBlocks.RAIL_LOADER).build(null);
    public static final BlockEntityType<RailUnloaderBlockEntity> RAIL_UNLOADER =
            BlockEntityType.Builder.create(RailUnloaderBlockEntity::new, Alpha1hBlocks.RAIL_UNLOADER).build(null);
    public static final BlockEntityType<LogisticsHubBlockEntity> LOGISTICS_HUB =
            BlockEntityType.Builder.create(LogisticsHubBlockEntity::new, Alpha1hBlocks.LOGISTICS_HUB).build(null);
    public static final BlockEntityType<FreightControllerBlockEntity> FREIGHT_CONTROLLER =
            BlockEntityType.Builder.create(FreightControllerBlockEntity::new, Alpha1hBlocks.FREIGHT_CONTROLLER).build(null);
    public static final BlockEntityType<RailScaleBlockEntity> RAIL_SCALE =
            BlockEntityType.Builder.create(RailScaleBlockEntity::new, Alpha1hBlocks.RAIL_SCALE).build(null);
    public static final BlockEntityType<LogisticsMonitorBlockEntity> LOGISTICS_MONITOR =
            BlockEntityType.Builder.create(LogisticsMonitorBlockEntity::new, Alpha1hBlocks.LOGISTICS_MONITOR).build(null);

    public static void register() {
        reg("cargo_station", CARGO_STATION); reg("cargo_dispatcher", CARGO_DISPATCHER);
        reg("logistics_sorter", LOGISTICS_SORTER); reg("rail_booster_adv", RAIL_BOOSTER_ADV);
        reg("rail_loader", RAIL_LOADER); reg("rail_unloader", RAIL_UNLOADER);
        reg("logistics_hub", LOGISTICS_HUB); reg("freight_controller", FREIGHT_CONTROLLER);
        reg("rail_scale", RAIL_SCALE); reg("logistics_monitor", LOGISTICS_MONITOR);
    }
    private static void reg(String id, BlockEntityType<?> t) { Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t); }
    private Alpha1hBlockEntities() {}
}

package com.owner.techdemo.alpha1;

import com.owner.techdemo.alpha1.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import java.util.HashMap;
import java.util.Map;

/** Alpha 1 方块实体注册 */
public final class Alpha1BlockEntities {

    // 延迟查表：解决静态初始化自引用（factory 在方块实体真正创建时才调用）
    private static final Map<String, BlockEntityType<MachineBlockEntity>> MACHINE_TYPES = new HashMap<>();
    private static BlockEntityType<MachineBlockEntity> machineType(String kind) {
        return MACHINE_TYPES.get(kind);
    }
    private static final Map<Integer, BlockEntityType<TieredBatteryBlockEntity>> BATTERY_TYPES = new HashMap<>();
    private static BlockEntityType<TieredBatteryBlockEntity> batteryType(int tier) {
        return BATTERY_TYPES.get(tier);
    }

    public static final BlockEntityType<TieredBatteryBlockEntity> BATTERY_T1 =
            BlockEntityType.Builder.create((p,s) -> new TieredBatteryBlockEntity(p,s,1,batteryType(1)), Alpha1Blocks.BATTERY_TIER1).build(null);
    public static final BlockEntityType<TieredBatteryBlockEntity> BATTERY_T2 =
            BlockEntityType.Builder.create((p,s) -> new TieredBatteryBlockEntity(p,s,2,batteryType(2)), Alpha1Blocks.BATTERY_TIER2).build(null);
    public static final BlockEntityType<ChargerBlockEntity> CHARGER =
            BlockEntityType.Builder.create(ChargerBlockEntity::new, Alpha1Blocks.CHARGER).build(null);
    public static final BlockEntityType<NpcWorkerBlockEntity> NPC_WORKER =
            BlockEntityType.Builder.create(NpcWorkerBlockEntity::new, Alpha1Blocks.NPC_WORKER).build(null);
    public static final BlockEntityType<Alpha1Blocks.SimpleBE> SNOWPLOW =
            BlockEntityType.Builder.create(Alpha1Blocks.SimpleBE::new, Alpha1Blocks.SNOWPLOW).build(null);
    public static final BlockEntityType<Alpha1Blocks.VacuumBE> VACUUM =
            BlockEntityType.Builder.create(Alpha1Blocks.VacuumBE::new, Alpha1Blocks.VACUUM_HOPPER).build(null);

    public static final BlockEntityType<MachineBlockEntity> FACTORY_POWER = mk("factory_power", Alpha1Blocks.FACTORY_POWER);
    public static final BlockEntityType<MachineBlockEntity> STEAM_ENGINE = mk("steam_engine", Alpha1Blocks.STEAM_ENGINE);
    public static final BlockEntityType<MachineBlockEntity> WATER_WHEEL = mk("water_wheel", Alpha1Blocks.WATER_WHEEL);
    public static final BlockEntityType<MachineBlockEntity> WINDMILL = mk("windmill_fan", Alpha1Blocks.WINDMILL_FAN);
    public static final BlockEntityType<MachineBlockEntity> EXCAVATOR = mk("excavator", Alpha1Blocks.EXCAVATOR);
    public static final BlockEntityType<MachineBlockEntity> OIL_DRUM = mk("oil_drum", Alpha1Blocks.OIL_DRUM);
    public static final BlockEntityType<MachineBlockEntity> CART = mk("cart", Alpha1Blocks.CART);

    private static BlockEntityType<MachineBlockEntity> mk(String kind, net.minecraft.block.Block block) {
        return BlockEntityType.Builder.create((p,s) -> new MachineBlockEntity(p, s, kind, machineType(kind)), block).build(null);
    }

    public static void register() {
        BATTERY_TYPES.put(1, BATTERY_T1);
        BATTERY_TYPES.put(2, BATTERY_T2);
        reg("battery_tier1", BATTERY_T1);
        reg("battery_tier2", BATTERY_T2);
        reg("charger", CHARGER);
        reg("npc_worker", NPC_WORKER);
        reg("snowplow", SNOWPLOW);
        reg("vacuum_hopper", VACUUM);
        // 先填充查表，再注册（factory 调用发生在方块实体创建时，晚于 register）
        MACHINE_TYPES.put("factory_power", FACTORY_POWER);
        MACHINE_TYPES.put("steam_engine", STEAM_ENGINE);
        MACHINE_TYPES.put("water_wheel", WATER_WHEEL);
        MACHINE_TYPES.put("windmill_fan", WINDMILL);
        MACHINE_TYPES.put("excavator", EXCAVATOR);
        MACHINE_TYPES.put("oil_drum", OIL_DRUM);
        MACHINE_TYPES.put("cart", CART);
        reg("factory_power", FACTORY_POWER);
        reg("steam_engine", STEAM_ENGINE);
        reg("water_wheel", WATER_WHEEL);
        reg("windmill_fan", WINDMILL);
        reg("excavator", EXCAVATOR);
        reg("oil_drum", OIL_DRUM);
        reg("cart", CART);
    }

    private static void reg(String id, BlockEntityType<?> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private Alpha1BlockEntities() {}
}

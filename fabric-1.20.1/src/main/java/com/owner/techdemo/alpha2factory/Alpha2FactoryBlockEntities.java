package com.owner.techdemo.alpha2factory;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha2factory.entity.DispatcherBlockEntity;
import com.owner.techdemo.alpha2factory.entity.OrderBlockEntity;
import com.owner.techdemo.alpha2factory.entity.PayrollBlockEntity;
import com.owner.techdemo.alpha2factory.entity.RelayBlockEntity;
import com.owner.techdemo.alpha2factory.entity.SafetyBlockEntity;
import com.owner.techdemo.alpha2factory.entity.StockBlockEntity;
import com.owner.techdemo.alpha2factory.entity.TelemetryBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Alpha 2 — 工厂总控方块实体类型。 */
public final class Alpha2FactoryBlockEntities {

    public static final BlockEntityType<DispatcherBlockEntity> DISPATCHER =
            BlockEntityType.Builder.create(DispatcherBlockEntity::new, Alpha2FactoryBlocks.DISPATCHER).build(null);
    public static final BlockEntityType<TelemetryBlockEntity> TELEMETRY =
            BlockEntityType.Builder.create(TelemetryBlockEntity::new, Alpha2FactoryBlocks.TELEMETRY).build(null);
    public static final BlockEntityType<RelayBlockEntity> RELAY =
            BlockEntityType.Builder.create(RelayBlockEntity::new, Alpha2FactoryBlocks.RELAY).build(null);
    public static final BlockEntityType<StockBlockEntity> STOCK =
            BlockEntityType.Builder.create(StockBlockEntity::new, Alpha2FactoryBlocks.STOCK).build(null);
    public static final BlockEntityType<OrderBlockEntity> ORDER =
            BlockEntityType.Builder.create(OrderBlockEntity::new, Alpha2FactoryBlocks.ORDER).build(null);
    public static final BlockEntityType<PayrollBlockEntity> PAYROLL =
            BlockEntityType.Builder.create(PayrollBlockEntity::new, Alpha2FactoryBlocks.PAYROLL).build(null);
    public static final BlockEntityType<SafetyBlockEntity> SAFETY =
            BlockEntityType.Builder.create(SafetyBlockEntity::new, Alpha2FactoryBlocks.SAFETY).build(null);

    public static void register() {
        reg("a2f_dispatcher", DISPATCHER);
        reg("a2f_telemetry", TELEMETRY);
        reg("a2f_relay", RELAY);
        reg("a2f_stock", STOCK);
        reg("a2f_order", ORDER);
        reg("a2f_payroll", PAYROLL);
        reg("a2f_safety", SAFETY);
    }

    private static void reg(String id, BlockEntityType<?> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private Alpha2FactoryBlockEntities() {}
}

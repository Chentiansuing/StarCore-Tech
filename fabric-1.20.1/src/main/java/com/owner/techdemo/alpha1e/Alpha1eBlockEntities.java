package com.owner.techdemo.alpha1e;

import com.owner.techdemo.alpha1e.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** build203a 精密控制方块实体注册 */
public final class Alpha1eBlockEntities {

    public static final BlockEntityType<ItemThresholdSwitchBlockEntity> ITEM_THRESHOLD_SWITCH =
            BlockEntityType.Builder.create(ItemThresholdSwitchBlockEntity::new, Alpha1eBlocks.ITEM_THRESHOLD_SWITCH).build(null);
    public static final BlockEntityType<SequencerBlockEntity> SEQUENCER =
            BlockEntityType.Builder.create(SequencerBlockEntity::new, Alpha1eBlocks.SEQUENCER).build(null);
    public static final BlockEntityType<ItemCounterBlockEntity> ITEM_COUNTER =
            BlockEntityType.Builder.create(ItemCounterBlockEntity::new, Alpha1eBlocks.ITEM_COUNTER).build(null);
    public static final BlockEntityType<FlowValveBlockEntity> FLOW_VALVE =
            BlockEntityType.Builder.create(FlowValveBlockEntity::new, Alpha1eBlocks.FLOW_VALVE).build(null);
    public static final BlockEntityType<PulseEncoderBlockEntity> PULSE_ENCODER =
            BlockEntityType.Builder.create(PulseEncoderBlockEntity::new, Alpha1eBlocks.PULSE_ENCODER).build(null);
    public static final BlockEntityType<CycleTimerBlockEntity> CYCLE_TIMER =
            BlockEntityType.Builder.create(CycleTimerBlockEntity::new, Alpha1eBlocks.CYCLE_TIMER).build(null);
    public static final BlockEntityType<StockMonitorBlockEntity> STOCK_MONITOR =
            BlockEntityType.Builder.create(StockMonitorBlockEntity::new, Alpha1eBlocks.STOCK_MONITOR).build(null);
    public static final BlockEntityType<ItemRequestTerminalBlockEntity> ITEM_REQUEST_TERMINAL =
            BlockEntityType.Builder.create(ItemRequestTerminalBlockEntity::new, Alpha1eBlocks.ITEM_REQUEST_TERMINAL).build(null);
    public static final BlockEntityType<StressGaugeBlockEntity> STRESS_GAUGE =
            BlockEntityType.Builder.create(StressGaugeBlockEntity::new, Alpha1eBlocks.STRESS_GAUGE).build(null);

    public static void register() {
        reg("item_threshold_switch", ITEM_THRESHOLD_SWITCH);
        reg("sequencer", SEQUENCER);
        reg("item_counter", ITEM_COUNTER);
        reg("flow_valve", FLOW_VALVE);
        reg("pulse_encoder", PULSE_ENCODER);
        reg("cycle_timer", CYCLE_TIMER);
        reg("stock_monitor", STOCK_MONITOR);
        reg("item_request_terminal", ITEM_REQUEST_TERMINAL);
        reg("stress_gauge", STRESS_GAUGE);
    }

    private static void reg(String id, BlockEntityType<?> t) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t);
    }
    private Alpha1eBlockEntities() {}
}

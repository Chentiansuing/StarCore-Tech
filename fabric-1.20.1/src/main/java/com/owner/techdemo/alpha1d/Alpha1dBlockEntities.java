package com.owner.techdemo.alpha1d;

import com.owner.techdemo.alpha1d.entity.*;
import com.owner.techdemo.TechDemo;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** build193a 红石方块实体注册 */
public final class Alpha1dBlockEntities {

    public static final BlockEntityType<PulseGeneratorBlockEntity> PULSE_GENERATOR =
            BlockEntityType.Builder.create(PulseGeneratorBlockEntity::new, Alpha1dBlocks.PULSE_GENERATOR).build(null);
    public static final BlockEntityType<FrequencyDividerBlockEntity> FREQUENCY_DIVIDER =
            BlockEntityType.Builder.create(FrequencyDividerBlockEntity::new, Alpha1dBlocks.FREQUENCY_DIVIDER).build(null);
    public static final BlockEntityType<RedstoneCounterBlockEntity> REDSTONE_COUNTER =
            BlockEntityType.Builder.create(RedstoneCounterBlockEntity::new, Alpha1dBlocks.REDSTONE_COUNTER).build(null);
    public static final BlockEntityType<RedstoneTimerBlockEntity> REDSTONE_TIMER =
            BlockEntityType.Builder.create(RedstoneTimerBlockEntity::new, Alpha1dBlocks.REDSTONE_TIMER).build(null);
    public static final BlockEntityType<SignalAmplifierBlockEntity> SIGNAL_AMPLIFIER =
            BlockEntityType.Builder.create(SignalAmplifierBlockEntity::new, Alpha1dBlocks.SIGNAL_AMPLIFIER).build(null);
    public static final BlockEntityType<LogicProcessorBlockEntity> LOGIC_PROCESSOR =
            BlockEntityType.Builder.create(LogicProcessorBlockEntity::new, Alpha1dBlocks.LOGIC_PROCESSOR).build(null);
    public static final BlockEntityType<WirelessTransmitterBlockEntity> WIRELESS_TRANSMITTER =
            BlockEntityType.Builder.create(WirelessTransmitterBlockEntity::new, Alpha1dBlocks.WIRELESS_TRANSMITTER).build(null);
    public static final BlockEntityType<WirelessReceiverBlockEntity> WIRELESS_RECEIVER =
            BlockEntityType.Builder.create(WirelessReceiverBlockEntity::new, Alpha1dBlocks.WIRELESS_RECEIVER).build(null);

    public static void register() {
        reg("pulse_generator", PULSE_GENERATOR);
        reg("frequency_divider", FREQUENCY_DIVIDER);
        reg("redstone_counter", REDSTONE_COUNTER);
        reg("redstone_timer", REDSTONE_TIMER);
        reg("signal_amplifier", SIGNAL_AMPLIFIER);
        reg("logic_processor", LOGIC_PROCESSOR);
        reg("wireless_transmitter", WIRELESS_TRANSMITTER);
        reg("wireless_receiver", WIRELESS_RECEIVER);
    }

    private static void reg(String id, BlockEntityType<?> t) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t);
    }

    private Alpha1dBlockEntities() {}
}

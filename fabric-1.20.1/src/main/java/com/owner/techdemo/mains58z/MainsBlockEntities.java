package com.owner.techdemo.mains58z;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.mains58z.entity.BatteryBlockEntity;
import com.owner.techdemo.mains58z.entity.BreakerBlockEntity;
import com.owner.techdemo.mains58z.entity.DistBoxBlockEntity;
import com.owner.techdemo.mains58z.entity.GeneratorBlockEntity;
import com.owner.techdemo.mains58z.entity.HeaterBlockEntity;
import com.owner.techdemo.mains58z.entity.InverterBlockEntity;
import com.owner.techdemo.mains58z.entity.LampBlockEntity;
import com.owner.techdemo.mains58z.entity.MeterBlockEntity;
import com.owner.techdemo.mains58z.entity.PlugBlockEntity;
import com.owner.techdemo.mains58z.entity.SocketBlockEntity;
import com.owner.techdemo.mains58z.entity.StabilizerBlockEntity;
import com.owner.techdemo.mains58z.entity.TransformerBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 build58z — 市电系统方块实体类型（12 台带实体设备，电线为无实体导体） */
public final class MainsBlockEntities {
    public static final BlockEntityType<GeneratorBlockEntity> GENERATOR = BlockEntityType.Builder
            .create(GeneratorBlockEntity::new, MainsBlocks.GENERATOR).build(null);
    public static final BlockEntityType<SocketBlockEntity> SOCKET = BlockEntityType.Builder
            .create(SocketBlockEntity::new, MainsBlocks.SOCKET).build(null);
    public static final BlockEntityType<PlugBlockEntity> PLUG = BlockEntityType.Builder
            .create(PlugBlockEntity::new, MainsBlocks.PLUG).build(null);
    public static final BlockEntityType<MeterBlockEntity> METER = BlockEntityType.Builder
            .create(MeterBlockEntity::new, MainsBlocks.METER).build(null);
    public static final BlockEntityType<BreakerBlockEntity> BREAKER = BlockEntityType.Builder
            .create(BreakerBlockEntity::new, MainsBlocks.BREAKER).build(null);
    public static final BlockEntityType<DistBoxBlockEntity> DISTBOX = BlockEntityType.Builder
            .create(DistBoxBlockEntity::new, MainsBlocks.DISTBOX).build(null);
    public static final BlockEntityType<TransformerBlockEntity> TRANSFORMER = BlockEntityType.Builder
            .create(TransformerBlockEntity::new, MainsBlocks.TRANSFORMER).build(null);
    public static final BlockEntityType<StabilizerBlockEntity> STABILIZER = BlockEntityType.Builder
            .create(StabilizerBlockEntity::new, MainsBlocks.STABILIZER).build(null);
    public static final BlockEntityType<InverterBlockEntity> INVERTER = BlockEntityType.Builder
            .create(InverterBlockEntity::new, MainsBlocks.INVERTER).build(null);
    public static final BlockEntityType<BatteryBlockEntity> BATTERY = BlockEntityType.Builder
            .create(BatteryBlockEntity::new, MainsBlocks.BATTERY).build(null);
    public static final BlockEntityType<LampBlockEntity> LAMP = BlockEntityType.Builder
            .create(LampBlockEntity::new, MainsBlocks.LAMP).build(null);
    public static final BlockEntityType<HeaterBlockEntity> HEATER = BlockEntityType.Builder
            .create(HeaterBlockEntity::new, MainsBlocks.HEATER).build(null);

    public static void register() {
        reg("p58z_generator", GENERATOR);
        reg("p58z_socket", SOCKET);
        reg("p58z_plug", PLUG);
        reg("p58z_meter", METER);
        reg("p58z_breaker", BREAKER);
        reg("p58z_distbox", DISTBOX);
        reg("p58z_transformer", TRANSFORMER);
        reg("p58z_stabilizer", STABILIZER);
        reg("p58z_inverter", INVERTER);
        reg("p58z_battery", BATTERY);
        reg("p58z_lamp", LAMP);
        reg("p58z_heater", HEATER);
    }

    private static void reg(String id, BlockEntityType<?> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private MainsBlockEntities() {}
}

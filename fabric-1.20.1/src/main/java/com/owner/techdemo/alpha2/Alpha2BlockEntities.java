package com.owner.techdemo.alpha2;

import com.owner.techdemo.alpha2.entity.*;
import com.owner.techdemo.TechDemo;
import com.owner.techdemo.network.NetworkType;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import java.util.HashMap;
import java.util.Map;

/** Alpha 2 方块实体注册 */
public final class Alpha2BlockEntities {

    private static final Map<String, BlockEntityType<NetworkNodeBlockEntity>> NODE_TYPES = new HashMap<>();
    private static BlockEntityType<NetworkNodeBlockEntity> nodeType(String key) { return NODE_TYPES.get(key); }

    public static final BlockEntityType<ComputerBlockEntity> COMPUTER =
            BlockEntityType.Builder.create(ComputerBlockEntity::new, Alpha2Blocks.COMPUTER).build(null);
    public static final BlockEntityType<MachineFrameBlockEntity> MACHINE_FRAME =
            BlockEntityType.Builder.create(MachineFrameBlockEntity::new, Alpha2Blocks.MACHINE_FRAME).build(null);
    public static final BlockEntityType<ConveyorV2BlockEntity> CONVEYOR_V2 =
            BlockEntityType.Builder.create(ConveyorV2BlockEntity::new, Alpha2Blocks.CONVEYOR_V2).build(null);
    public static final BlockEntityType<Alpha2Blocks.SensorBE> SENSOR =
            BlockEntityType.Builder.create(Alpha2Blocks.SensorBE::new, Alpha2Blocks.SENSOR).build(null);

    // 网络节点（导线/管道/核心/分配器等）
    public static final BlockEntityType<NetworkNodeBlockEntity> NETWORK_CORE = node("network_core", NetworkType.DATA, true, Alpha2Blocks.NETWORK_CORE);
    public static final BlockEntityType<NetworkNodeBlockEntity> NETWORK_CABLE = node("network_cable", NetworkType.DATA, false, Alpha2Blocks.NETWORK_CABLE);
    public static final BlockEntityType<NetworkNodeBlockEntity> NETWORK_TERMINAL = node("network_terminal", NetworkType.DATA, false, Alpha2Blocks.NETWORK_TERMINAL);
    public static final BlockEntityType<NetworkNodeBlockEntity> ENERGY_WIRE = node("energy_wire", NetworkType.ENERGY, false, Alpha2Blocks.ENERGY_WIRE);
    public static final BlockEntityType<NetworkNodeBlockEntity> ENERGY_DISTRIBUTOR = node("energy_distributor", NetworkType.ENERGY, true, Alpha2Blocks.ENERGY_DISTRIBUTOR);
    public static final BlockEntityType<NetworkNodeBlockEntity> CHARGER_STATION = node("charger_station", NetworkType.ENERGY, false, Alpha2Blocks.CHARGER_STATION);
    public static final BlockEntityType<NetworkNodeBlockEntity> FLUID_PIPE = node("fluid_pipe", NetworkType.FLUID, false, Alpha2Blocks.FLUID_PIPE);
    public static final BlockEntityType<NetworkNodeBlockEntity> FLUID_PUMP = node("fluid_pump", NetworkType.FLUID, true, Alpha2Blocks.FLUID_PUMP);
    public static final BlockEntityType<NetworkNodeBlockEntity> FLUID_VALVE = node("fluid_valve", NetworkType.FLUID, false, Alpha2Blocks.FLUID_VALVE);
    public static final BlockEntityType<NetworkNodeBlockEntity> MACHINE_CORE = node("machine_core", NetworkType.MECHANICAL, true, Alpha2Blocks.MACHINE_CORE);

    private static BlockEntityType<NetworkNodeBlockEntity> node(String key, NetworkType type, boolean source, net.minecraft.block.Block block) {
        return BlockEntityType.Builder.create(
                (p,s) -> new NetworkNodeBlockEntity(p, s, type, source, nodeType(key)), block).build(null);
    }

    public static void register() {
        reg("computer", COMPUTER);
        reg("machine_frame", MACHINE_FRAME);
        reg("conveyor_v2", CONVEYOR_V2);
        reg("sensor", SENSOR);
        NODE_TYPES.put("network_core", NETWORK_CORE);
        NODE_TYPES.put("network_cable", NETWORK_CABLE);
        NODE_TYPES.put("network_terminal", NETWORK_TERMINAL);
        NODE_TYPES.put("energy_wire", ENERGY_WIRE);
        NODE_TYPES.put("energy_distributor", ENERGY_DISTRIBUTOR);
        NODE_TYPES.put("charger_station", CHARGER_STATION);
        NODE_TYPES.put("fluid_pipe", FLUID_PIPE);
        NODE_TYPES.put("fluid_pump", FLUID_PUMP);
        NODE_TYPES.put("fluid_valve", FLUID_VALVE);
        NODE_TYPES.put("machine_core", MACHINE_CORE);
        reg("network_core", NETWORK_CORE);
        reg("network_cable", NETWORK_CABLE);
        reg("network_terminal", NETWORK_TERMINAL);
        reg("energy_wire", ENERGY_WIRE);
        reg("energy_distributor", ENERGY_DISTRIBUTOR);
        reg("charger_station", CHARGER_STATION);
        reg("fluid_pipe", FLUID_PIPE);
        reg("fluid_pump", FLUID_PUMP);
        reg("fluid_valve", FLUID_VALVE);
        reg("machine_core", MACHINE_CORE);
    }

    private static void reg(String id, BlockEntityType<?> t) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), t);
    }

    private Alpha2BlockEntities() {}
}

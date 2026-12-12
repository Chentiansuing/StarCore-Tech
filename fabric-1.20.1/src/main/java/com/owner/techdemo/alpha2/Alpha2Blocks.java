package com.owner.techdemo.alpha2;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha2.entity.*;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.network.NetworkType;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** Alpha 2 全部方块 — 网络系统 / 可用电脑 / 可建造机械 / 传送带 */
public final class Alpha2Blocks {

    // 网络与电脑
    public static final Block COMPUTER = new Computer();
    public static final Block NETWORK_CORE = new NodeBlock("network_core", Alpha2BlockEntities.NETWORK_CORE, NetworkType.DATA, true);
    public static final Block NETWORK_CABLE = new NodeBlock("network_cable", Alpha2BlockEntities.NETWORK_CABLE, NetworkType.DATA, false);
    public static final Block NETWORK_TERMINAL = new NodeBlock("network_terminal", Alpha2BlockEntities.NETWORK_TERMINAL, NetworkType.DATA, false);

    // 能量网络
    public static final Block ENERGY_WIRE = new NodeBlock("energy_wire", Alpha2BlockEntities.ENERGY_WIRE, NetworkType.ENERGY, false);
    public static final Block ENERGY_DISTRIBUTOR = new NodeBlock("energy_distributor", Alpha2BlockEntities.ENERGY_DISTRIBUTOR, NetworkType.ENERGY, true);
    public static final Block CHARGER_STATION = new NodeBlock("charger_station", Alpha2BlockEntities.CHARGER_STATION, NetworkType.ENERGY, false);

    // 流体网络
    public static final Block FLUID_PIPE = new NodeBlock("fluid_pipe", Alpha2BlockEntities.FLUID_PIPE, NetworkType.FLUID, false);
    public static final Block FLUID_PUMP = new NodeBlock("fluid_pump", Alpha2BlockEntities.FLUID_PUMP, NetworkType.FLUID, true);
    public static final Block FLUID_VALVE = new NodeBlock("fluid_valve", Alpha2BlockEntities.FLUID_VALVE, NetworkType.FLUID, false);

    // 可建造机械
    public static final Block MACHINE_FRAME = new MachineFrame();
    public static final Block MACHINE_CORE = new NodeBlock("machine_core", Alpha2BlockEntities.MACHINE_CORE, NetworkType.MECHANICAL, true);

    // 物流
    public static final Block CONVEYOR_V2 = new ConveyorV2();
    public static final Block ITEM_SPLITTER = simple(2.0F, MapColor.GOLD);
    public static final Block ITEM_MERGER = simple(2.0F, MapColor.GREEN);

    // 逻辑
    public static final Block LOGIC_GATE = simple(1.0F, MapColor.RED);
    public static final Block SENSOR = new SensorBlock();

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("computer", COMPUTER);
        reg("network_core", NETWORK_CORE); reg("network_cable", NETWORK_CABLE); reg("network_terminal", NETWORK_TERMINAL);
        reg("energy_wire", ENERGY_WIRE); reg("energy_distributor", ENERGY_DISTRIBUTOR); reg("charger_station", CHARGER_STATION);
        reg("fluid_pipe", FLUID_PIPE); reg("fluid_pump", FLUID_PUMP); reg("fluid_valve", FLUID_VALVE);
        reg("machine_frame", MACHINE_FRAME); reg("machine_core", MACHINE_CORE);
        reg("conveyor_v2", CONVEYOR_V2); reg("item_splitter", ITEM_SPLITTER); reg("item_merger", ITEM_MERGER);
        reg("logic_gate", LOGIC_GATE); reg("sensor", SENSOR);
    }

    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    /** 电脑方块 - 数据网络服务器，右击开 GUI */
    public static final class Computer extends MachineBlock<ComputerBlockEntity> {
        public Computer() { super(FabricBlockSettings.create().hardness(3F).luminance(8).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ComputerBlockEntity(p,s); }
        @Override protected BlockEntityType<ComputerBlockEntity> getBlockEntityType() { return Alpha2BlockEntities.COMPUTER; }
        @Nullable @Override protected BlockEntityTicker<ComputerBlockEntity> getServerTicker() { return ComputerBlockEntity::tick; }
    }

    /** 通用网络节点方块 - 用 type/source 参数化 */
    public static final class NodeBlock extends MachineBlock<NetworkNodeBlockEntity> {
        private final BlockEntityType<NetworkNodeBlockEntity> type;
        public NodeBlock(String key, BlockEntityType<NetworkNodeBlockEntity> type, NetworkType netType, boolean source) {
            super(FabricBlockSettings.create().hardness(netType == NetworkType.ENERGY ? 1.5F : 2.0F)
                    .luminance(source ? 6 : 0)
                    .mapColor(netType == NetworkType.ENERGY ? MapColor.GOLD
                            : netType == NetworkType.FLUID ? MapColor.BLUE
                            : netType == NetworkType.MECHANICAL ? MapColor.IRON_GRAY : MapColor.CYAN));
            this.type = type;
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new NetworkNodeBlockEntity(p,s,
                type == Alpha2BlockEntities.ENERGY_WIRE || type == Alpha2BlockEntities.ENERGY_DISTRIBUTOR || type == Alpha2BlockEntities.CHARGER_STATION ? NetworkType.ENERGY
                : type == Alpha2BlockEntities.FLUID_PIPE || type == Alpha2BlockEntities.FLUID_PUMP || type == Alpha2BlockEntities.FLUID_VALVE ? NetworkType.FLUID
                : type == Alpha2BlockEntities.MACHINE_CORE ? NetworkType.MECHANICAL : NetworkType.DATA,
                type == Alpha2BlockEntities.NETWORK_CORE || type == Alpha2BlockEntities.ENERGY_DISTRIBUTOR || type == Alpha2BlockEntities.FLUID_PUMP || type == Alpha2BlockEntities.MACHINE_CORE,
                type); }
        @Override protected BlockEntityType<NetworkNodeBlockEntity> getBlockEntityType() { return type; }
        @Nullable @Override protected BlockEntityTicker<NetworkNodeBlockEntity> getServerTicker() { return NetworkNodeBlockEntity::tick; }
    }

    /** 机械框架 - 可建造机械基本单元 */
    public static final class MachineFrame extends MachineBlock<MachineFrameBlockEntity> {
        public MachineFrame() { super(FabricBlockSettings.create().hardness(4F).mapColor(MapColor.IRON_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new MachineFrameBlockEntity(p,s); }
        @Override protected BlockEntityType<MachineFrameBlockEntity> getBlockEntityType() { return Alpha2BlockEntities.MACHINE_FRAME; }
        @Nullable @Override protected BlockEntityTicker<MachineFrameBlockEntity> getServerTicker() { return MachineFrameBlockEntity::tick; }
    }

    /** 高速传送带 - 可配置速度 */
    public static final class ConveyorV2 extends MachineBlock<ConveyorV2BlockEntity> {
        public ConveyorV2() { super(FabricBlockSettings.create().hardness(2F).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ConveyorV2BlockEntity(p,s); }
        @Override protected BlockEntityType<ConveyorV2BlockEntity> getBlockEntityType() { return Alpha2BlockEntities.CONVEYOR_V2; }
        @Nullable @Override protected BlockEntityTicker<ConveyorV2BlockEntity> getServerTicker() { return ConveyorV2BlockEntity::tick; }
    }

    /** 传感器 - 发出红石信号（网络节点数>0 时） */
    public static final class SensorBlock extends Block implements BlockEntityProvider {
        public SensorBlock() { super(FabricBlockSettings.create().hardness(1.5F).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SensorBE(p,s); }
        @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World w, BlockState s, BlockEntityType<T> t) {
            if (w.isClient || t != Alpha2BlockEntities.SENSOR) return null;
            return (w1,p,s1,be) -> SensorBE.tick(w1,p,s1,(SensorBE)be);
        }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getStrongRedstonePower(BlockState s, net.minecraft.world.BlockView w, BlockPos p, net.minecraft.util.math.Direction d) {
            BlockEntity be = w.getBlockEntity(p);
            return be instanceof SensorBE sensor ? sensor.power : 0;
        }
        @Override public int getWeakRedstonePower(BlockState s, net.minecraft.world.BlockView w, BlockPos p, net.minecraft.util.math.Direction d) {
            return getStrongRedstonePower(s,w,p,d);
        }
    }

    public static final class SensorBE extends BlockEntity {
        int power = 0;
        public SensorBE(BlockPos p, BlockState s) { super(Alpha2BlockEntities.SENSOR, p, s); }
        public static void tick(World w, BlockPos p, BlockState s, SensorBE be) {
            if (w.isClient || w.getTime()%20!=0) return;
            com.owner.techdemo.network.NetworkSnapshot snap =
                com.owner.techdemo.network.NetworkManager.snapshot(w, p, NetworkType.DATA);
            be.power = Math.min(15, snap.size());
            be.markDirty();
        }
        @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt); nbt.putInt("Power",power); }
    }
}

package com.owner.techdemo.mains58z;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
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
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.jetbrains.annotations.Nullable;

/**
 * 1.3 Alpha Milestone 1 (Interim Alpha 2) build 58z — 市电系统方块（13 种）：
 * 交流发电机 / 插座 / 插头 / 电线 / 电表 / 断路器 / 配电箱 / 变压器 / 稳压器 / 逆变器 / 蓄电池 / 电灯 / 电暖器。
 */
public final class MainsBlocks {
    public static final Block GENERATOR = new GeneratorBlock();
    public static final Block SOCKET = new SocketBlock();
    public static final Block PLUG = new PlugBlock();
    public static final Block CABLE = new Block(FabricBlockSettings.create().hardness(1.0F).resistance(2.0F).mapColor(MapColor.GRAY));
    public static final Block METER = new MeterBlock();
    public static final Block BREAKER = new BreakerBlock();
    public static final Block DISTBOX = new DistBoxBlock();
    public static final Block TRANSFORMER = new TransformerBlock();
    public static final Block STABILIZER = new StabilizerBlock();
    public static final Block INVERTER = new InverterBlock();
    public static final Block BATTERY = new BatteryBlock();
    public static final Block LAMP = new LampBlock();
    public static final Block HEATER = new HeaterBlock();

    public static void register() {
        reg("p58z_generator", GENERATOR);
        reg("p58z_socket", SOCKET);
        reg("p58z_plug", PLUG);
        reg("p58z_cable", CABLE);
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

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(block, new Item.Settings()));
    }

    /** 是否属于市电导体（求解器 BFS 只沿这些方块扩散；113a 起含市电二期设备） */
    public static boolean isMains(Block b) {
        return b == GENERATOR || b == SOCKET || b == PLUG || b == CABLE || b == METER || b == BREAKER
                || b == DISTBOX || b == TRANSFORMER || b == STABILIZER || b == INVERTER
                || b == BATTERY || b == LAMP || b == HEATER
                || com.owner.techdemo.mains113a.Mains113aBlocks.isMains(b)
                || com.owner.techdemo.a4space.A4Blocks.isA4(b) // 1.3 Alpha 4 航天设备接入市电求解器
                || com.owner.techdemo.a5deepspace.A5Blocks.isA5(b) // 1.3 Alpha 5 深空/聚变设备接入市电求解器
                || com.owner.techdemo.a6semiconductor.A6Blocks.isA6(b) // 1.3 Alpha 6 半导体/超算设备接入市电求解器
                || com.owner.techdemo.b1integration.B1Blocks.isB1(b) // 1.3 Beta 1 工业闭环设备接入市电求解器
                || com.owner.techdemo.b2twin.B2Blocks.isB2(b) // 1.3 Beta 2 数字孪生设备接入市电求解器
                || com.owner.techdemo.b4transmission.B4Blocks.isB4(b) // 1.3 Beta 4 机械传动设备接入市电求解器
                || com.owner.techdemo.pr2industry.Pr2Blocks.isPr2(b) // 1.3 Prerelease 2 重工业设备接入市电
                || com.owner.techdemo.pr3kinetics.Pr3Blocks.isPr3(b)
                || com.owner.techdemo.pr4media.Pr4Blocks.isPr4Mains(b)
                || com.owner.techdemo.pr5utility.Pr5Blocks.isPr5Mains(b)
                || com.owner.techdemo.pr6chem.Pr6Blocks.isPr6Mains(b)
                || com.owner.techdemo.relswitch.RelBlocks.isRelMains(b)
                || com.owner.techdemo.p20proto.P20Blocks.isP20Mains(b)
                || com.owner.techdemo.p20b.P20bBlocks.isP20bMains(b)
                || com.owner.techdemo.p30struct.P30Blocks.isP30Mains(b)
                || com.owner.techdemo.tf4field.Tf4Blocks.isTf4Mains(b); // 2.0 原型 4 插口/线缆/场设备
    }

    /** 交流发电机 */
    public static final class GeneratorBlock extends MachineBlock<GeneratorBlockEntity> {
        public GeneratorBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(12.0F).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GeneratorBlockEntity(p, s); }
        @Override protected BlockEntityType<GeneratorBlockEntity> getBlockEntityType() { return MainsBlockEntities.GENERATOR; }
        @Nullable @Override protected BlockEntityTicker<GeneratorBlockEntity> getServerTicker() { return GeneratorBlockEntity::tick; }
    }

    /** 插座（开关插座，通电时输出红石信号） */
    public static final class SocketBlock extends MachineBlock<SocketBlockEntity> {
        public static final BooleanProperty ON = BooleanProperty.of("on");
        public static final BooleanProperty POWERED = BooleanProperty.of("powered");

        public SocketBlock() { super(FabricBlockSettings.create().hardness(2.0F).resistance(4.0F).mapColor(MapColor.WHITE)); }

        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(ON, POWERED);
        }

        @Nullable @Override public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(ON, true).with(POWERED, false);
        }

        @Override public boolean emitsRedstonePower(BlockState state) { return true; }

        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return signal(world, pos);
        }

        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return signal(world, pos);
        }

        private static int signal(BlockView world, BlockPos pos) {
            return world.getBlockEntity(pos) instanceof SocketBlockEntity s ? s.getSignal() : 0;
        }

        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SocketBlockEntity(p, s); }
        @Override protected BlockEntityType<SocketBlockEntity> getBlockEntityType() { return MainsBlockEntities.SOCKET; }
        @Nullable @Override protected BlockEntityTicker<SocketBlockEntity> getServerTicker() { return SocketBlockEntity::tick; }
    }

    /** 插头（插上后输出 15 强度红石） */
    public static final class PlugBlock extends MachineBlock<PlugBlockEntity> {
        public static final BooleanProperty PLUGGED = BooleanProperty.of("plugged");

        public PlugBlock() { super(FabricBlockSettings.create().hardness(2.0F).resistance(4.0F).mapColor(MapColor.GRAY)); }

        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(PLUGGED);
        }

        @Override public boolean emitsRedstonePower(BlockState state) { return true; }

        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return plugged(world, pos);
        }

        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return plugged(world, pos);
        }

        private static int plugged(BlockView world, BlockPos pos) {
            return world.getBlockEntity(pos) instanceof PlugBlockEntity p && p.isPlugged() ? 15 : 0;
        }

        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PlugBlockEntity(p, s); }
        @Override protected BlockEntityType<PlugBlockEntity> getBlockEntityType() { return MainsBlockEntities.PLUG; }
        @Nullable @Override protected BlockEntityTicker<PlugBlockEntity> getServerTicker() { return PlugBlockEntity::tick; }
    }

    /** 电表 */
    public static final class MeterBlock extends MachineBlock<MeterBlockEntity> {
        public MeterBlock() { super(FabricBlockSettings.create().hardness(3.0F).resistance(6.0F).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new MeterBlockEntity(p, s); }
        @Override protected BlockEntityType<MeterBlockEntity> getBlockEntityType() { return MainsBlockEntities.METER; }
        @Nullable @Override protected BlockEntityTicker<MeterBlockEntity> getServerTicker() { return MeterBlockEntity::tick; }
    }

    /** 断路器（16A 过流跳闸） */
    public static final class BreakerBlock extends MachineBlock<BreakerBlockEntity> {
        public static final BooleanProperty CLOSED = BooleanProperty.of("closed");
        public static final BooleanProperty TRIPPED = BooleanProperty.of("tripped");

        public BreakerBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.GRAY)); }

        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(CLOSED, TRIPPED);
        }

        @Nullable @Override public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(CLOSED, true).with(TRIPPED, false);
        }

        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new BreakerBlockEntity(p, s); }
        @Override protected BlockEntityType<BreakerBlockEntity> getBlockEntityType() { return MainsBlockEntities.BREAKER; }
        @Nullable @Override protected BlockEntityTicker<BreakerBlockEntity> getServerTicker() { return BreakerBlockEntity::tick; }
    }

    /** 配电箱 */
    public static final class DistBoxBlock extends MachineBlock<DistBoxBlockEntity> {
        public DistBoxBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.LIGHT_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DistBoxBlockEntity(p, s); }
        @Override protected BlockEntityType<DistBoxBlockEntity> getBlockEntityType() { return MainsBlockEntities.DISTBOX; }
        @Nullable @Override protected BlockEntityTicker<DistBoxBlockEntity> getServerTicker() { return DistBoxBlockEntity::tick; }
    }

    /** 变压器（降压 ×0.5） */
    public static final class TransformerBlock extends MachineBlock<TransformerBlockEntity> {
        public TransformerBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new TransformerBlockEntity(p, s); }
        @Override protected BlockEntityType<TransformerBlockEntity> getBlockEntityType() { return MainsBlockEntities.TRANSFORMER; }
        @Nullable @Override protected BlockEntityTicker<TransformerBlockEntity> getServerTicker() { return TransformerBlockEntity::tick; }
    }

    /** 稳压器（≥180V 拉回 220V） */
    public static final class StabilizerBlock extends MachineBlock<StabilizerBlockEntity> {
        public StabilizerBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new StabilizerBlockEntity(p, s); }
        @Override protected BlockEntityType<StabilizerBlockEntity> getBlockEntityType() { return MainsBlockEntities.STABILIZER; }
        @Nullable @Override protected BlockEntityTicker<StabilizerBlockEntity> getServerTicker() { return StabilizerBlockEntity::tick; }
    }

    /** 逆变器（红石信号 → 交流） */
    public static final class InverterBlock extends MachineBlock<InverterBlockEntity> {
        public InverterBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new InverterBlockEntity(p, s); }
        @Override protected BlockEntityType<InverterBlockEntity> getBlockEntityType() { return MainsBlockEntities.INVERTER; }
        @Nullable @Override protected BlockEntityTicker<InverterBlockEntity> getServerTicker() { return InverterBlockEntity::tick; }
    }

    /** 蓄电池（1 kWh） */
    public static final class BatteryBlock extends MachineBlock<BatteryBlockEntity> {
        public BatteryBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.RED)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new BatteryBlockEntity(p, s); }
        @Override protected BlockEntityType<BatteryBlockEntity> getBlockEntityType() { return MainsBlockEntities.BATTERY; }
        @Nullable @Override protected BlockEntityTicker<BatteryBlockEntity> getServerTicker() { return BatteryBlockEntity::tick; }
    }

    /** 电灯（LIT 状态控制光照等级 15） */
    public static final class LampBlock extends MachineBlock<LampBlockEntity> {
        public static final BooleanProperty LIT = BooleanProperty.of("lit");

        public LampBlock() {
            super(FabricBlockSettings.create().hardness(2.0F).resistance(3.0F).mapColor(MapColor.YELLOW)
                    .luminance(state -> state.get(LIT) ? 15 : 0));
        }

        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(LIT);
        }

        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new LampBlockEntity(p, s); }
        @Override protected BlockEntityType<LampBlockEntity> getBlockEntityType() { return MainsBlockEntities.LAMP; }
        @Nullable @Override protected BlockEntityTicker<LampBlockEntity> getServerTicker() { return LampBlockEntity::tick; }
    }

    /** 电暖器（8A 负载，发热融冰化雪） */
    public static final class HeaterBlock extends MachineBlock<HeaterBlockEntity> {
        public HeaterBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new HeaterBlockEntity(p, s); }
        @Override protected BlockEntityType<HeaterBlockEntity> getBlockEntityType() { return MainsBlockEntities.HEATER; }
        @Nullable @Override protected BlockEntityTicker<HeaterBlockEntity> getServerTicker() { return HeaterBlockEntity::tick; }
    }

    private MainsBlocks() {}
}

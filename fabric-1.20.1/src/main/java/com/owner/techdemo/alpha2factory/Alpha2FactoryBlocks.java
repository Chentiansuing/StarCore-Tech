package com.owner.techdemo.alpha2factory;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha2factory.entity.DispatcherBlockEntity;
import com.owner.techdemo.alpha2factory.entity.OrderBlockEntity;
import com.owner.techdemo.alpha2factory.entity.PayrollBlockEntity;
import com.owner.techdemo.alpha2factory.entity.RelayBlockEntity;
import com.owner.techdemo.alpha2factory.entity.SafetyBlockEntity;
import com.owner.techdemo.alpha2factory.entity.StockBlockEntity;
import com.owner.techdemo.alpha2factory.entity.TelemetryBlockEntity;
import com.owner.techdemo.block.MachineBlock;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.math.Direction;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** 1.3 Alpha 2 — 四网联调与工厂总控方块（8 种）。 */
public final class Alpha2FactoryBlocks {

    public static final Block BUS = new Block(FabricBlockSettings.create().hardness(2.0F).resistance(4.0F).mapColor(MapColor.LIGHT_BLUE));
    public static final Block DISPATCHER = new DispatcherBlock();
    public static final Block TELEMETRY = new TelemetryBlock();
    public static final Block RELAY = new RelayBlock();
    public static final Block STOCK = new StockBlock();
    public static final Block ORDER = new OrderBlock();
    public static final Block PAYROLL = new PayrollBlock();
    public static final Block SAFETY = new SafetyBlock();

    public static void register() {
        reg("a2f_bus", BUS);
        reg("a2f_dispatcher", DISPATCHER);
        reg("a2f_telemetry", TELEMETRY);
        reg("a2f_relay", RELAY);
        reg("a2f_stock", STOCK);
        reg("a2f_order", ORDER);
        reg("a2f_payroll", PAYROLL);
        reg("a2f_safety", SAFETY);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(block, new Item.Settings()));
    }

    public static boolean isFactory(Block b) {
        return b == BUS || b == DISPATCHER || b == TELEMETRY || b == RELAY
                || b == STOCK || b == ORDER || b == PAYROLL || b == SAFETY;
    }

    public static final class DispatcherBlock extends MachineBlock<DispatcherBlockEntity> {
        public DispatcherBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.CYAN)); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return world.getBlockEntity(pos) instanceof DispatcherBlockEntity be ? be.factorySignal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return getWeakRedstonePower(state, world, pos, direction);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DispatcherBlockEntity(p, s); }
        @Override protected BlockEntityType<DispatcherBlockEntity> getBlockEntityType() { return Alpha2FactoryBlockEntities.DISPATCHER; }
        @Nullable @Override protected BlockEntityTicker<DispatcherBlockEntity> getServerTicker() { return DispatcherBlockEntity::tick; }
    }

    public static final class TelemetryBlock extends MachineBlock<TelemetryBlockEntity> {
        public TelemetryBlock() { super(FabricBlockSettings.create().hardness(3.0F).resistance(6.0F).mapColor(MapColor.BLUE)); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return world.getBlockEntity(pos) instanceof TelemetryBlockEntity be ? be.factorySignal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return getWeakRedstonePower(state, world, pos, direction);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new TelemetryBlockEntity(p, s); }
        @Override protected BlockEntityType<TelemetryBlockEntity> getBlockEntityType() { return Alpha2FactoryBlockEntities.TELEMETRY; }
        @Nullable @Override protected BlockEntityTicker<TelemetryBlockEntity> getServerTicker() { return TelemetryBlockEntity::tick; }
    }

    public static final class RelayBlock extends MachineBlock<RelayBlockEntity> {
        public RelayBlock() { super(FabricBlockSettings.create().hardness(3.0F).resistance(6.0F).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RelayBlockEntity(p, s); }
        @Override protected BlockEntityType<RelayBlockEntity> getBlockEntityType() { return Alpha2FactoryBlockEntities.RELAY; }
        @Nullable @Override protected BlockEntityTicker<RelayBlockEntity> getServerTicker() { return RelayBlockEntity::tick; }
    }

    public static final class StockBlock extends MachineBlock<StockBlockEntity> {
        public StockBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new StockBlockEntity(p, s); }
        @Override protected BlockEntityType<StockBlockEntity> getBlockEntityType() { return Alpha2FactoryBlockEntities.STOCK; }
        @Nullable @Override protected BlockEntityTicker<StockBlockEntity> getServerTicker() { return StockBlockEntity::tick; }
    }

    public static final class OrderBlock extends MachineBlock<OrderBlockEntity> {
        public OrderBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new OrderBlockEntity(p, s); }
        @Override protected BlockEntityType<OrderBlockEntity> getBlockEntityType() { return Alpha2FactoryBlockEntities.ORDER; }
        @Nullable @Override protected BlockEntityTicker<OrderBlockEntity> getServerTicker() { return OrderBlockEntity::tick; }
    }

    public static final class PayrollBlock extends MachineBlock<PayrollBlockEntity> {
        public PayrollBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PayrollBlockEntity(p, s); }
        @Override protected BlockEntityType<PayrollBlockEntity> getBlockEntityType() { return Alpha2FactoryBlockEntities.PAYROLL; }
        @Nullable @Override protected BlockEntityTicker<PayrollBlockEntity> getServerTicker() { return PayrollBlockEntity::tick; }
    }

    public static final class SafetyBlock extends MachineBlock<SafetyBlockEntity> {
        public SafetyBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.RED)); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return world.getBlockEntity(pos) instanceof SafetyBlockEntity be ? be.factorySignal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return getWeakRedstonePower(state, world, pos, direction);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SafetyBlockEntity(p, s); }
        @Override protected BlockEntityType<SafetyBlockEntity> getBlockEntityType() { return Alpha2FactoryBlockEntities.SAFETY; }
        @Nullable @Override protected BlockEntityTicker<SafetyBlockEntity> getServerTicker() { return SafetyBlockEntity::tick; }
    }

    private Alpha2FactoryBlocks() {}
}

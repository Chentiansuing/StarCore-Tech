package com.owner.techdemo.fluid220b;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.fluid220b.entity.BoilerBlockEntity;
import com.owner.techdemo.fluid220b.entity.CondenserBlockEntity;
import com.owner.techdemo.fluid220b.entity.CoolerBlockEntity;
import com.owner.techdemo.fluid220b.entity.DispenserBlockEntity;
import com.owner.techdemo.fluid220b.entity.FilterBlockEntity;
import com.owner.techdemo.fluid220b.entity.GaugeBlockEntity;
import com.owner.techdemo.fluid220b.entity.MixerBlockEntity;
import com.owner.techdemo.fluid220b.entity.PumpBlockEntity;
import com.owner.techdemo.fluid220b.entity.TankBlockEntity;
import com.owner.techdemo.fluid220b.entity.TurbineBlockEntity;
import com.owner.techdemo.fluid220b.entity.ValveBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.jetbrains.annotations.Nullable;

/** 1.3 Alpha Milestone 2 build 220b — 流体与蒸汽系统方块（12 种）。 */
public final class Fluid220bBlocks {
    public static final Block PIPE = new Block(FabricBlockSettings.create().hardness(1.5F).resistance(3.0F).mapColor(MapColor.GRAY));
    public static final Block TANK = new TankBlock();
    public static final Block VALVE = new ValveBlock();
    public static final Block PUMP = new PumpBlock();
    public static final Block GAUGE = new GaugeBlock();
    public static final Block FILTER = new FilterBlock();
    public static final Block BOILER = new BoilerBlock();
    public static final Block TURBINE = new TurbineBlock();
    public static final Block CONDENSER = new CondenserBlock();
    public static final Block MIXER = new MixerBlock();
    public static final Block COOLER = new CoolerBlock();
    public static final Block DISPENSER = new DispenserBlock();

    public static void register() {
        reg("f220b_pipe", PIPE);
        reg("f220b_tank", TANK);
        reg("f220b_valve", VALVE);
        reg("f220b_pump", PUMP);
        reg("f220b_gauge", GAUGE);
        reg("f220b_filter", FILTER);
        reg("f220b_boiler", BOILER);
        reg("f220b_turbine", TURBINE);
        reg("f220b_condenser", CONDENSER);
        reg("f220b_mixer", MIXER);
        reg("f220b_cooler", COOLER);
        reg("f220b_dispenser", DISPENSER);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(block, new Item.Settings()));
    }

    public static boolean isFluid(Block b) {
        return b == PIPE || b == TANK || b == VALVE || b == PUMP || b == GAUGE || b == FILTER
                || b == BOILER || b == TURBINE || b == CONDENSER || b == MIXER || b == COOLER
                || b == DISPENSER
                || b == com.owner.techdemo.a4space.A4Blocks.PROPELLANT_TANK // 1.3 Alpha 4 推进剂储罐
                || b == com.owner.techdemo.a5deepspace.A5Blocks.ISOTOPE_SEPARATOR // 1.3 Alpha 5 同位素分离塔
                || b == com.owner.techdemo.a5deepspace.A5Blocks.LIFE_SUPPORT // 1.3 Alpha 5 闭环生命维持
                || b == com.owner.techdemo.a6semiconductor.A6Blocks.LITHOGRAPHY // 1.3 Alpha 6 超纯水
                || b == com.owner.techdemo.a6semiconductor.A6Blocks.ETCHER // 工艺气体
                || b == com.owner.techdemo.a6semiconductor.A6Blocks.DEPOSITION // 工艺气体
                || b == com.owner.techdemo.a6semiconductor.A6Blocks.CMP // 超纯水
                || b == com.owner.techdemo.a6semiconductor.A6Blocks.COOLING_MANIFOLD // 液冷工质
                || b == com.owner.techdemo.b1integration.B1Blocks.CNC_MACHINE // Beta 1 CNC 冷却液
                || b == com.owner.techdemo.b1integration.B1Blocks.CDU_UNIT // Beta 1 CDU 冷却液
                || b == com.owner.techdemo.b2twin.B2Blocks.OIL_ANALYZER // Beta 2 油液铁谱采样
                || com.owner.techdemo.b4transmission.B4Blocks.isB4Fluid(b) // Beta 4 蒸汽轮机/轴承冷却液
                || com.owner.techdemo.pr2industry.Pr2Blocks.isPr2Fluid(b) // Prerelease 2 洗选/淬火/冷却水
                || com.owner.techdemo.pr3kinetics.Pr3Blocks.isPr3Fluid(b)
                || com.owner.techdemo.pr4media.Pr4Blocks.isPr4Fluid(b)
                || com.owner.techdemo.pr5utility.Pr5Blocks.isPr5Fluid(b)
                || com.owner.techdemo.pr6chem.Pr6Blocks.isPr6Fluid(b)
                || com.owner.techdemo.relswitch.RelBlocks.isRelFluid(b)
                || com.owner.techdemo.p20proto.P20Blocks.isP20Fluid(b)
                || com.owner.techdemo.p20b.P20bBlocks.isP20bFluid(b)
                || com.owner.techdemo.p30struct.P30Blocks.isP30Fluid(b)
                || com.owner.techdemo.tf4field.Tf4Blocks.isTf4Fluid(b); // 2.0 原型 4 隔震/超导冷却
    }

    public static final class TankBlock extends MachineBlock<TankBlockEntity> {
        public TankBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.LIGHT_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new TankBlockEntity(p, s); }
        @Override protected BlockEntityType<TankBlockEntity> getBlockEntityType() { return Fluid220bBlockEntities.TANK; }
        @Nullable @Override protected BlockEntityTicker<TankBlockEntity> getServerTicker() { return null; }
    }

    public static final class ValveBlock extends MachineBlock<ValveBlockEntity> {
        public static final BooleanProperty OPEN = BooleanProperty.of("open");
        public ValveBlock() { super(FabricBlockSettings.create().hardness(3.0F).resistance(6.0F).mapColor(MapColor.RED)); }
        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(OPEN); }
        @Nullable @Override public BlockState getPlacementState(ItemPlacementContext ctx) { return this.getDefaultState().with(OPEN, true); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ValveBlockEntity(p, s); }
        @Override protected BlockEntityType<ValveBlockEntity> getBlockEntityType() { return Fluid220bBlockEntities.VALVE; }
        @Nullable @Override protected BlockEntityTicker<ValveBlockEntity> getServerTicker() { return null; }
    }

    public static final class PumpBlock extends MachineBlock<PumpBlockEntity> {
        public PumpBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PumpBlockEntity(p, s); }
        @Override protected BlockEntityType<PumpBlockEntity> getBlockEntityType() { return Fluid220bBlockEntities.PUMP; }
        @Nullable @Override protected BlockEntityTicker<PumpBlockEntity> getServerTicker() { return PumpBlockEntity::tick; }
    }

    public static final class GaugeBlock extends MachineBlock<GaugeBlockEntity> {
        public GaugeBlock() { super(FabricBlockSettings.create().hardness(2.0F).resistance(4.0F).mapColor(MapColor.LIME)); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) { return signal(world, pos); }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) { return signal(world, pos); }
        private static int signal(BlockView world, BlockPos pos) {
            return world.getBlockEntity(pos) instanceof GaugeBlockEntity g ? g.getSignal() : 0;
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new GaugeBlockEntity(p, s); }
        @Override protected BlockEntityType<GaugeBlockEntity> getBlockEntityType() { return Fluid220bBlockEntities.GAUGE; }
        @Nullable @Override protected BlockEntityTicker<GaugeBlockEntity> getServerTicker() { return GaugeBlockEntity::tick; }
    }

    public static final class FilterBlock extends MachineBlock<FilterBlockEntity> {
        public FilterBlock() { super(FabricBlockSettings.create().hardness(3.0F).resistance(6.0F).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new FilterBlockEntity(p, s); }
        @Override protected BlockEntityType<FilterBlockEntity> getBlockEntityType() { return Fluid220bBlockEntities.FILTER; }
        @Nullable @Override protected BlockEntityTicker<FilterBlockEntity> getServerTicker() { return null; }
    }

    public static final class DispenserBlock extends MachineBlock<DispenserBlockEntity> {
        public DispenserBlock() { super(FabricBlockSettings.create().hardness(3.0F).resistance(6.0F).mapColor(MapColor.WHITE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DispenserBlockEntity(p, s); }
        @Override protected BlockEntityType<DispenserBlockEntity> getBlockEntityType() { return Fluid220bBlockEntities.DISPENSER; }
        @Nullable @Override protected BlockEntityTicker<DispenserBlockEntity> getServerTicker() { return DispenserBlockEntity::tick; }
    }

    /** 转换器基类：背面进料，正面出料 */
    public abstract static class ConverterBlock<E extends BlockEntity> extends MachineBlock<E> {
        public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
        protected ConverterBlock(FabricBlockSettings settings) { super(settings); }
        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(FACING); }
        @Nullable @Override public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
        }
    }

    public static final class BoilerBlock extends ConverterBlock<BoilerBlockEntity> {
        public BoilerBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new BoilerBlockEntity(p, s); }
        @Override protected BlockEntityType<BoilerBlockEntity> getBlockEntityType() { return Fluid220bBlockEntities.BOILER; }
        @Nullable @Override protected BlockEntityTicker<BoilerBlockEntity> getServerTicker() { return BoilerBlockEntity::tick; }
    }

    public static final class CondenserBlock extends ConverterBlock<CondenserBlockEntity> {
        public CondenserBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new CondenserBlockEntity(p, s); }
        @Override protected BlockEntityType<CondenserBlockEntity> getBlockEntityType() { return Fluid220bBlockEntities.CONDENSER; }
        @Nullable @Override protected BlockEntityTicker<CondenserBlockEntity> getServerTicker() { return CondenserBlockEntity::tick; }
    }

    public static final class MixerBlock extends ConverterBlock<MixerBlockEntity> {
        public MixerBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.YELLOW)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new MixerBlockEntity(p, s); }
        @Override protected BlockEntityType<MixerBlockEntity> getBlockEntityType() { return Fluid220bBlockEntities.MIXER; }
        @Nullable @Override protected BlockEntityTicker<MixerBlockEntity> getServerTicker() { return MixerBlockEntity::tick; }
    }

    public static final class CoolerBlock extends ConverterBlock<CoolerBlockEntity> {
        public CoolerBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new CoolerBlockEntity(p, s); }
        @Override protected BlockEntityType<CoolerBlockEntity> getBlockEntityType() { return Fluid220bBlockEntities.COOLER; }
        @Nullable @Override protected BlockEntityTicker<CoolerBlockEntity> getServerTicker() { return CoolerBlockEntity::tick; }
    }

    public static final class TurbineBlock extends ConverterBlock<TurbineBlockEntity> {
        public TurbineBlock() { super(FabricBlockSettings.create().hardness(6.0F).resistance(12.0F).mapColor(MapColor.RED)); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) { return signal(world, pos); }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) { return signal(world, pos); }
        private static int signal(BlockView world, BlockPos pos) {
            return world.getBlockEntity(pos) instanceof TurbineBlockEntity t && t.isActive() ? 15 : 0;
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new TurbineBlockEntity(p, s); }
        @Override protected BlockEntityType<TurbineBlockEntity> getBlockEntityType() { return Fluid220bBlockEntities.TURBINE; }
        @Nullable @Override protected BlockEntityTicker<TurbineBlockEntity> getServerTicker() { return TurbineBlockEntity::tick; }
    }

    private Fluid220bBlocks() {}
}

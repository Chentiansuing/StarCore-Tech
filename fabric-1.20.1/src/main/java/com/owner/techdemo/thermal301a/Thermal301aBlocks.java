package com.owner.techdemo.thermal301a;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.thermal301a.entity.ArcFurnaceBlockEntity;
import com.owner.techdemo.thermal301a.entity.ChemicalReactorBlockEntity;
import com.owner.techdemo.thermal301a.entity.DistillationTowerBlockEntity;
import com.owner.techdemo.thermal301a.entity.HeatExchangerBlockEntity;
import com.owner.techdemo.thermal301a.entity.HeatReservoirBlockEntity;
import com.owner.techdemo.thermal301a.entity.HeatValveBlockEntity;
import com.owner.techdemo.thermal301a.entity.InductionFurnaceBlockEntity;
import com.owner.techdemo.thermal301a.entity.PyrometerBlockEntity;
import com.owner.techdemo.thermal301a.entity.QuenchFurnaceBlockEntity;
import com.owner.techdemo.thermal301a.entity.RefineryBlockEntity;
import com.owner.techdemo.thermal301a.entity.ThermoelectricBlockEntity;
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

/** 1.3 Alpha Milestone 2 build 301a — 热工冶金与化工精炼方块（12 种）。 */
public final class Thermal301aBlocks {

    public static final Block HEAT_PIPE = new Block(FabricBlockSettings.create().hardness(2.0F).resistance(4.0F).mapColor(MapColor.ORANGE));
    public static final Block HEAT_VALVE = new HeatValveBlock();
    public static final Block HEAT_RESERVOIR = new HeatReservoirBlock();
    public static final Block PYROMETER = new PyrometerBlock();
    public static final Block ARC_FURNACE = new ArcFurnaceBlock();
    public static final Block INDUCTION_FURNACE = new InductionFurnaceBlock();
    public static final Block HEAT_EXCHANGER = new HeatExchangerBlock();
    public static final Block THERMOELECTRIC = new ThermoelectricBlock();
    public static final Block QUENCH_FURNACE = new QuenchFurnaceBlock();
    public static final Block REFINERY = new RefineryBlock();
    public static final Block CHEMICAL_REACTOR = new ChemicalReactorBlock();
    public static final Block DISTILLATION_TOWER = new DistillationTowerBlock();

    public static void register() {
        reg("t301a_heat_pipe", HEAT_PIPE);
        reg("t301a_heat_valve", HEAT_VALVE);
        reg("t301a_heat_reservoir", HEAT_RESERVOIR);
        reg("t301a_pyrometer", PYROMETER);
        reg("t301a_arc_furnace", ARC_FURNACE);
        reg("t301a_induction_furnace", INDUCTION_FURNACE);
        reg("t301a_heat_exchanger", HEAT_EXCHANGER);
        reg("t301a_thermoelectric", THERMOELECTRIC);
        reg("t301a_quench_furnace", QUENCH_FURNACE);
        reg("t301a_refinery", REFINERY);
        reg("t301a_chemical_reactor", CHEMICAL_REACTOR);
        reg("t301a_distillation_tower", DISTILLATION_TOWER);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(block, new Item.Settings()));
    }

    public static boolean isThermal(Block b) {
        return b == HEAT_PIPE || b == HEAT_VALVE || b == HEAT_RESERVOIR || b == PYROMETER
                || b == ARC_FURNACE || b == INDUCTION_FURNACE || b == HEAT_EXCHANGER
                || b == THERMOELECTRIC || b == QUENCH_FURNACE || b == REFINERY
                || b == CHEMICAL_REACTOR || b == DISTILLATION_TOWER
                || b == com.owner.techdemo.a4space.A4Blocks.CRYO_COOLER // 1.3 Alpha 4 低温制冷机
                || b == com.owner.techdemo.a5deepspace.A5Blocks.FUSION_REACTOR // 1.3 Alpha 5 聚变托卡马克
                || b == com.owner.techdemo.a6semiconductor.A6Blocks.WAFER_FURNACE // 1.3 Alpha 6 晶圆热处理
                || b == com.owner.techdemo.a6semiconductor.A6Blocks.CHIP_PACKAGER // 封装排热
                || b == com.owner.techdemo.a6semiconductor.A6Blocks.HPC_RACK // 超算排热
                || b == com.owner.techdemo.a6semiconductor.A6Blocks.COOLING_MANIFOLD // 液冷抽热
                || b == com.owner.techdemo.b1integration.B1Blocks.CNC_MACHINE // Beta 1 CNC 排热
                || b == com.owner.techdemo.b1integration.B1Blocks.CDU_UNIT // Beta 1 CDU 抽热
                || b == com.owner.techdemo.b1integration.B1Blocks.HEAT_RECOVERY // Beta 1 余热回收
                || b == com.owner.techdemo.b2twin.B2Blocks.THERMAL_CAMERA // Beta 2 红外热像辐射换热
                || b == com.owner.techdemo.b2twin.B2Blocks.PID_CONTROLLER // Beta 2 PID 闭环温控
                || com.owner.techdemo.b4transmission.B4Blocks.isB4Thermal(b) // Beta 4 蒸汽轮机/传动排热
                || com.owner.techdemo.pr2industry.Pr2Blocks.isPr2Thermal(b) // Prerelease 2 炉窑/轧机排热
                || com.owner.techdemo.pr3kinetics.Pr3Blocks.isPr3Thermal(b)
                || com.owner.techdemo.pr4media.Pr4Blocks.isPr4Thermal(b)
                || com.owner.techdemo.pr5utility.Pr5Blocks.isPr5Thermal(b)
                || com.owner.techdemo.pr6chem.Pr6Blocks.isPr6Thermal(b)
                || com.owner.techdemo.relswitch.RelBlocks.isRelThermal(b)
                || com.owner.techdemo.p20proto.P20Blocks.isP20Thermal(b)
                || com.owner.techdemo.p20b.P20bBlocks.isP20bThermal(b)
                || com.owner.techdemo.p30struct.P30Blocks.isP30Thermal(b)
                || com.owner.techdemo.tf4field.Tf4Blocks.isTf4Thermal(b); // 2.0 原型 4 电磁/线圈排热
    }

    public static final class HeatValveBlock extends MachineBlock<HeatValveBlockEntity> {
        public static final BooleanProperty OPEN = BooleanProperty.of("open");
        public HeatValveBlock() { super(FabricBlockSettings.create().hardness(3.0F).resistance(6.0F).mapColor(MapColor.RED)); }
        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(OPEN); }
        @Nullable @Override public BlockState getPlacementState(ItemPlacementContext ctx) { return getDefaultState().with(OPEN, true); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new HeatValveBlockEntity(p, s); }
        @Override protected BlockEntityType<HeatValveBlockEntity> getBlockEntityType() { return Thermal301aBlockEntities.HEAT_VALVE; }
        @Nullable @Override protected BlockEntityTicker<HeatValveBlockEntity> getServerTicker() { return null; }
    }

    public static final class HeatReservoirBlock extends MachineBlock<HeatReservoirBlockEntity> {
        public HeatReservoirBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new HeatReservoirBlockEntity(p, s); }
        @Override protected BlockEntityType<HeatReservoirBlockEntity> getBlockEntityType() { return Thermal301aBlockEntities.HEAT_RESERVOIR; }
        @Nullable @Override protected BlockEntityTicker<HeatReservoirBlockEntity> getServerTicker() { return HeatReservoirBlockEntity::tick; }
    }

    public static final class PyrometerBlock extends MachineBlock<PyrometerBlockEntity> {
        public PyrometerBlock() { super(FabricBlockSettings.create().hardness(2.0F).resistance(4.0F).mapColor(MapColor.LIME)); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) { return signal(world, pos); }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) { return signal(world, pos); }
        private static int signal(BlockView world, BlockPos pos) {
            return world.getBlockEntity(pos) instanceof PyrometerBlockEntity p ? p.getSignal() : 0;
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PyrometerBlockEntity(p, s); }
        @Override protected BlockEntityType<PyrometerBlockEntity> getBlockEntityType() { return Thermal301aBlockEntities.PYROMETER; }
        @Nullable @Override protected BlockEntityTicker<PyrometerBlockEntity> getServerTicker() { return PyrometerBlockEntity::tick; }
    }

    /** 转换器基类：背面进料，正面出料或朝向正面工作。 */
    public abstract static class FacingMachineBlock<E extends BlockEntity> extends MachineBlock<E> {
        public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
        protected FacingMachineBlock(FabricBlockSettings settings) { super(settings); }
        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(FACING); }
        @Nullable @Override public BlockState getPlacementState(ItemPlacementContext ctx) {
            return getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
        }
    }

    public static final class ArcFurnaceBlock extends FacingMachineBlock<ArcFurnaceBlockEntity> {
        public ArcFurnaceBlock() { super(FabricBlockSettings.create().hardness(6.0F).resistance(12.0F).mapColor(MapColor.ORANGE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ArcFurnaceBlockEntity(p, s); }
        @Override protected BlockEntityType<ArcFurnaceBlockEntity> getBlockEntityType() { return Thermal301aBlockEntities.ARC_FURNACE; }
        @Nullable @Override protected BlockEntityTicker<ArcFurnaceBlockEntity> getServerTicker() { return ArcFurnaceBlockEntity::tick; }
    }

    public static final class InductionFurnaceBlock extends FacingMachineBlock<InductionFurnaceBlockEntity> {
        public InductionFurnaceBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.GOLD)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new InductionFurnaceBlockEntity(p, s); }
        @Override protected BlockEntityType<InductionFurnaceBlockEntity> getBlockEntityType() { return Thermal301aBlockEntities.INDUCTION_FURNACE; }
        @Nullable @Override protected BlockEntityTicker<InductionFurnaceBlockEntity> getServerTicker() { return InductionFurnaceBlockEntity::tick; }
    }

    public static final class HeatExchangerBlock extends FacingMachineBlock<HeatExchangerBlockEntity> {
        public HeatExchangerBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new HeatExchangerBlockEntity(p, s); }
        @Override protected BlockEntityType<HeatExchangerBlockEntity> getBlockEntityType() { return Thermal301aBlockEntities.HEAT_EXCHANGER; }
        @Nullable @Override protected BlockEntityTicker<HeatExchangerBlockEntity> getServerTicker() { return HeatExchangerBlockEntity::tick; }
    }

    public static final class ThermoelectricBlock extends MachineBlock<ThermoelectricBlockEntity> {
        public ThermoelectricBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.PURPLE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ThermoelectricBlockEntity(p, s); }
        @Override protected BlockEntityType<ThermoelectricBlockEntity> getBlockEntityType() { return Thermal301aBlockEntities.THERMOELECTRIC; }
        @Nullable @Override protected BlockEntityTicker<ThermoelectricBlockEntity> getServerTicker() { return ThermoelectricBlockEntity::tick; }
    }

    public static final class QuenchFurnaceBlock extends FacingMachineBlock<QuenchFurnaceBlockEntity> {
        public QuenchFurnaceBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new QuenchFurnaceBlockEntity(p, s); }
        @Override protected BlockEntityType<QuenchFurnaceBlockEntity> getBlockEntityType() { return Thermal301aBlockEntities.QUENCH_FURNACE; }
        @Nullable @Override protected BlockEntityTicker<QuenchFurnaceBlockEntity> getServerTicker() { return QuenchFurnaceBlockEntity::tick; }
    }

    public static final class RefineryBlock extends FacingMachineBlock<RefineryBlockEntity> {
        public RefineryBlock() { super(FabricBlockSettings.create().hardness(6.0F).resistance(12.0F).mapColor(MapColor.RED)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RefineryBlockEntity(p, s); }
        @Override protected BlockEntityType<RefineryBlockEntity> getBlockEntityType() { return Thermal301aBlockEntities.REFINERY; }
        @Nullable @Override protected BlockEntityTicker<RefineryBlockEntity> getServerTicker() { return RefineryBlockEntity::tick; }
    }

    public static final class ChemicalReactorBlock extends FacingMachineBlock<ChemicalReactorBlockEntity> {
        public ChemicalReactorBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.LIME)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ChemicalReactorBlockEntity(p, s); }
        @Override protected BlockEntityType<ChemicalReactorBlockEntity> getBlockEntityType() { return Thermal301aBlockEntities.CHEMICAL_REACTOR; }
        @Nullable @Override protected BlockEntityTicker<ChemicalReactorBlockEntity> getServerTicker() { return ChemicalReactorBlockEntity::tick; }
    }

    public static final class DistillationTowerBlock extends FacingMachineBlock<DistillationTowerBlockEntity> {
        public DistillationTowerBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).mapColor(MapColor.WHITE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DistillationTowerBlockEntity(p, s); }
        @Override protected BlockEntityType<DistillationTowerBlockEntity> getBlockEntityType() { return Thermal301aBlockEntities.DISTILLATION_TOWER; }
        @Nullable @Override protected BlockEntityTicker<DistillationTowerBlockEntity> getServerTicker() { return DistillationTowerBlockEntity::tick; }
    }

    private Thermal301aBlocks() {}
}

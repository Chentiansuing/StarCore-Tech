package com.owner.techdemo.b1integration;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.b1integration.entity.B1MachineBlockEntity;
import com.owner.techdemo.b1integration.entity.B1WorkBlockEntity;
import com.owner.techdemo.b1integration.entity.ClusterSchedulerBlockEntity;
import com.owner.techdemo.b1integration.entity.MesConsoleBlockEntity;
import com.owner.techdemo.b1integration.entity.ThermalLoopBlockEntity;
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
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import org.jetbrains.annotations.Nullable;

/** 1.3 Beta 1 — 全域工业闭环（12 功能方块，全部接入四网与 /starcoremain）。 */
public final class B1Blocks {

    public static final Block MES_CONSOLE = new MesBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.TEAL));
    public static final Block OHT_HOIST = new WorkBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.YELLOW));
    public static final Block AGV_DOCK = new WorkBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.ORANGE));
    public static final Block ROBOTIC_ARM = new WorkBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.GOLD));
    public static final Block CNC_MACHINE = new WorkBlock(
            FabricBlockSettings.create().hardness(7F).resistance(14F).mapColor(MapColor.LIGHT_BLUE));
    public static final Block VISION_QC = new WorkBlock(
            FabricBlockSettings.create().hardness(4F).resistance(8F).mapColor(MapColor.GREEN));
    public static final Block ASRS_RACK = new WorkBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.BLUE));
    public static final Block CLUSTER_SCHEDULER = new SchedBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.PURPLE));
    public static final Block CDU_UNIT = new LoopBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.CYAN));
    public static final Block HEAT_RECOVERY = new LoopBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.RED));
    public static final Block ENERGY_ROUTER = new WorkBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.LIGHT_GRAY));
    public static final Block INDUSTRIAL_GATEWAY = new WorkBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.DARK_GREEN));

    public static void register() {
        reg("b1i_mes_console", MES_CONSOLE);
        reg("b1i_oht_hoist", OHT_HOIST);
        reg("b1i_agv_dock", AGV_DOCK);
        reg("b1i_robotic_arm", ROBOTIC_ARM);
        reg("b1i_cnc_machine", CNC_MACHINE);
        reg("b1i_vision_qc", VISION_QC);
        reg("b1i_asrs_rack", ASRS_RACK);
        reg("b1i_cluster_scheduler", CLUSTER_SCHEDULER);
        reg("b1i_cdu_unit", CDU_UNIT);
        reg("b1i_heat_recovery", HEAT_RECOVERY);
        reg("b1i_energy_router", ENERGY_ROUTER);
        reg("b1i_industrial_gateway", INDUSTRIAL_GATEWAY);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(block, new Item.Settings()));
    }

    /** 全部 Beta 1 功能方块接入市电求解器。 */
    public static boolean isB1(Block b) {
        return b == MES_CONSOLE || b == OHT_HOIST || b == AGV_DOCK || b == ROBOTIC_ARM
                || b == CNC_MACHINE || b == VISION_QC || b == ASRS_RACK || b == CLUSTER_SCHEDULER
                || b == CDU_UNIT || b == HEAT_RECOVERY || b == ENERGY_ROUTER || b == INDUSTRIAL_GATEWAY;
    }

    public static int workKind(Block b) {
        if (b == OHT_HOIST) return B1Integration.OHT;
        if (b == AGV_DOCK) return B1Integration.AGV;
        if (b == ROBOTIC_ARM) return B1Integration.ARM;
        if (b == CNC_MACHINE) return B1Integration.CNC;
        if (b == VISION_QC) return B1Integration.QC;
        if (b == ASRS_RACK) return B1Integration.ASRS;
        if (b == ENERGY_ROUTER) return B1Integration.ROUTER;
        return B1Integration.GATEWAY;
    }

    public static int loopKind(Block b) {
        return b == HEAT_RECOVERY ? B1Integration.HEAT_RECOVERY : B1Integration.CDU;
    }

    private abstract static class SignalBlock<T extends B1MachineBlockEntity> extends MachineBlock<T> {
        SignalBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return world.getBlockEntity(pos) instanceof B1MachineBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return getWeakRedstonePower(state, world, pos, d);
        }
    }

    public static final class WorkBlock extends SignalBlock<B1WorkBlockEntity> {
        public WorkBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) {
            return new B1WorkBlockEntity(p, st, workKind(st.getBlock()));
        }
        @Override protected BlockEntityType<B1WorkBlockEntity> getBlockEntityType() { return B1BlockEntities.WORK; }
        @Nullable @Override protected BlockEntityTicker<B1WorkBlockEntity> getServerTicker() { return B1WorkBlockEntity::tick; }
    }

    public static final class MesBlock extends SignalBlock<MesConsoleBlockEntity> {
        public MesBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new MesConsoleBlockEntity(p, st); }
        @Override protected BlockEntityType<MesConsoleBlockEntity> getBlockEntityType() { return B1BlockEntities.MES; }
        @Nullable @Override protected BlockEntityTicker<MesConsoleBlockEntity> getServerTicker() { return MesConsoleBlockEntity::tick; }
    }

    public static final class SchedBlock extends SignalBlock<ClusterSchedulerBlockEntity> {
        public SchedBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new ClusterSchedulerBlockEntity(p, st); }
        @Override protected BlockEntityType<ClusterSchedulerBlockEntity> getBlockEntityType() { return B1BlockEntities.SCHED; }
        @Nullable @Override protected BlockEntityTicker<ClusterSchedulerBlockEntity> getServerTicker() { return ClusterSchedulerBlockEntity::tick; }
    }

    public static final class LoopBlock extends SignalBlock<ThermalLoopBlockEntity> {
        public LoopBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) {
            return new ThermalLoopBlockEntity(p, st, loopKind(st.getBlock()));
        }
        @Override protected BlockEntityType<ThermalLoopBlockEntity> getBlockEntityType() { return B1BlockEntities.LOOP; }
        @Nullable @Override protected BlockEntityTicker<ThermalLoopBlockEntity> getServerTicker() { return ThermalLoopBlockEntity::tick; }
    }

    private B1Blocks() {}
}

package com.owner.techdemo.b2twin;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.b2twin.entity.B2MachineBlockEntity;
import com.owner.techdemo.b2twin.entity.B2TwinBlockEntity;
import com.owner.techdemo.b2twin.entity.B2WorkBlockEntity;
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
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.jetbrains.annotations.Nullable;

/** 1.3 Beta 2 — 预测性维护与数字孪生（12 功能方块，全部接入四网与 /starcoremain）。 */
public final class B2Blocks {

    public static final Block TWIN_SERVER = new TwinBlock(
            FabricBlockSettings.create().hardness(7F).resistance(14F).mapColor(MapColor.CYAN));
    public static final Block VIBRATION_SENSOR = new WorkBlock(
            FabricBlockSettings.create().hardness(4F).resistance(8F).mapColor(MapColor.ORANGE));
    public static final Block THERMAL_CAMERA = new WorkBlock(
            FabricBlockSettings.create().hardness(4F).resistance(8F).mapColor(MapColor.RED));
    public static final Block FFT_ANALYZER = new WorkBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.PURPLE));
    public static final Block ULTRASONIC_PROBE = new WorkBlock(
            FabricBlockSettings.create().hardness(4F).resistance(8F).mapColor(MapColor.LIGHT_BLUE));
    public static final Block OIL_ANALYZER = new WorkBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.BROWN));
    public static final Block PID_CONTROLLER = new WorkBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.GOLD));
    public static final Block PREDICTIVE_SCHEDULER = new TwinBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.GREEN));
    public static final Block SPARES_CRANE = new WorkBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.BLUE));
    public static final Block BATCH_TRACER = new WorkBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.LIGHT_GRAY));
    public static final Block SPC_STATION = new WorkBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.LIME));
    public static final Block OPCUA_GATEWAY = new WorkBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.DARK_AQUA));

    public static void register() {
        reg("b2t_twin_server", TWIN_SERVER);
        reg("b2t_vibration_sensor", VIBRATION_SENSOR);
        reg("b2t_thermal_camera", THERMAL_CAMERA);
        reg("b2t_fft_analyzer", FFT_ANALYZER);
        reg("b2t_ultrasonic_probe", ULTRASONIC_PROBE);
        reg("b2t_oil_analyzer", OIL_ANALYZER);
        reg("b2t_pid_controller", PID_CONTROLLER);
        reg("b2t_predictive_scheduler", PREDICTIVE_SCHEDULER);
        reg("b2t_spares_crane", SPARES_CRANE);
        reg("b2t_batch_tracer", BATCH_TRACER);
        reg("b2t_spc_station", SPC_STATION);
        reg("b2t_opcua_gateway", OPCUA_GATEWAY);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(block, new Item.Settings()));
    }

    /** 全部 Beta 2 功能方块接入市电求解器。 */
    public static boolean isB2(Block b) {
        return b == TWIN_SERVER || b == VIBRATION_SENSOR || b == THERMAL_CAMERA || b == FFT_ANALYZER
                || b == ULTRASONIC_PROBE || b == OIL_ANALYZER || b == PID_CONTROLLER
                || b == PREDICTIVE_SCHEDULER || b == SPARES_CRANE || b == BATCH_TRACER
                || b == SPC_STATION || b == OPCUA_GATEWAY;
    }

    public static int workKind(Block b) {
        if (b == VIBRATION_SENSOR) return B2Twin.VIB_SENSOR;
        if (b == THERMAL_CAMERA) return B2Twin.IR_CAMERA;
        if (b == FFT_ANALYZER) return B2Twin.FFT_ANALYZER;
        if (b == ULTRASONIC_PROBE) return B2Twin.ULTRASONIC;
        if (b == OIL_ANALYZER) return B2Twin.OIL_ANALYZER;
        if (b == PID_CONTROLLER) return B2Twin.PID_CONTROLLER;
        if (b == SPARES_CRANE) return B2Twin.SPARES_CRANE;
        if (b == BATCH_TRACER) return B2Twin.BATCH_TRACER;
        if (b == SPC_STATION) return B2Twin.SPC_STATION;
        return B2Twin.OPCUA_GATEWAY;
    }

    public static int twinKind(Block b) {
        return b == PREDICTIVE_SCHEDULER ? B2Twin.PRED_SCHEDULER : B2Twin.TWIN_SERVER;
    }

    private abstract static class SignalBlock<T extends B2MachineBlockEntity> extends MachineBlock<T> {
        SignalBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction d) {
            return world.getBlockEntity(pos) instanceof B2MachineBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction d) {
            return getWeakRedstonePower(state, world, pos, d);
        }
    }

    public static final class WorkBlock extends SignalBlock<B2WorkBlockEntity> {
        public WorkBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) {
            return new B2WorkBlockEntity(p, st, workKind(st.getBlock()));
        }
        @Override protected BlockEntityType<B2WorkBlockEntity> getBlockEntityType() { return B2BlockEntities.WORK; }
        @Nullable @Override protected BlockEntityTicker<B2WorkBlockEntity> getServerTicker() { return B2WorkBlockEntity::tick; }
    }

    public static final class TwinBlock extends SignalBlock<B2TwinBlockEntity> {
        public TwinBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) {
            return new B2TwinBlockEntity(p, st, twinKind(st.getBlock()));
        }
        @Override protected BlockEntityType<B2TwinBlockEntity> getBlockEntityType() { return B2BlockEntities.TWIN; }
        @Nullable @Override protected BlockEntityTicker<B2TwinBlockEntity> getServerTicker() { return B2TwinBlockEntity::tick; }
    }

    private B2Blocks() {}
}

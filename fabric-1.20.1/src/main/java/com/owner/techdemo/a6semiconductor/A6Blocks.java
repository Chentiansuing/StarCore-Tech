package com.owner.techdemo.a6semiconductor;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.a6semiconductor.entity.A6MachineBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.A6WorkBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.CoolingManifoldBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.DieTesterBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.FabProcessBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.HpcRackBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.LithographyBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.PackagerBlockEntity;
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

/** 1.3 Alpha 6 — 晶圆厂与液冷超算工业（12 功能方块）。 */
public final class A6Blocks {

    public static final Block LITHOGRAPHY = new LithographyBlock(
            FabricBlockSettings.create().hardness(8F).resistance(16F).mapColor(MapColor.PURPLE));
    public static final Block CLEANROOM = new WorkBlock(
            FabricBlockSettings.create().hardness(4F).resistance(8F).mapColor(MapColor.WHITE));
    public static final Block WAFER_FURNACE = new ProcessBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.ORANGE));
    public static final Block ETCHER = new ProcessBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.LIGHT_BLUE));
    public static final Block DEPOSITION = new ProcessBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.CYAN));
    public static final Block CMP = new ProcessBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.LIGHT_GRAY));
    public static final Block DIE_TESTER = new TesterBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.GREEN));
    public static final Block CHIP_PACKAGER = new PackagerBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.GOLD));
    public static final Block HPC_RACK = new RackBlock(
            FabricBlockSettings.create().hardness(7F).resistance(14F).mapColor(MapColor.BLUE));
    public static final Block COOLING_MANIFOLD = new ManifoldBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.LIGHT_BLUE));
    public static final Block NETWORK_FABRIC = new WorkBlock(
            FabricBlockSettings.create().hardness(4F).resistance(8F).mapColor(MapColor.BLUE));
    public static final Block EDA_TERMINAL = new WorkBlock(
            FabricBlockSettings.create().hardness(3F).resistance(6F).mapColor(MapColor.GRAY));

    public static void register() {
        reg("a6s_lithography", LITHOGRAPHY);
        reg("a6s_cleanroom", CLEANROOM);
        reg("a6s_wafer_furnace", WAFER_FURNACE);
        reg("a6s_etcher", ETCHER);
        reg("a6s_deposition", DEPOSITION);
        reg("a6s_cmp", CMP);
        reg("a6s_die_tester", DIE_TESTER);
        reg("a6s_chip_packager", CHIP_PACKAGER);
        reg("a6s_hpc_rack", HPC_RACK);
        reg("a6s_cooling_manifold", COOLING_MANIFOLD);
        reg("a6s_network_fabric", NETWORK_FABRIC);
        reg("a6s_eda_terminal", EDA_TERMINAL);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(block, new Item.Settings()));
    }

    /** 全部 Alpha 6 功能方块接入市电求解器。 */
    public static boolean isA6(Block b) {
        return b == LITHOGRAPHY || b == CLEANROOM || b == WAFER_FURNACE || b == ETCHER
                || b == DEPOSITION || b == CMP || b == DIE_TESTER || b == CHIP_PACKAGER
                || b == HPC_RACK || b == COOLING_MANIFOLD || b == NETWORK_FABRIC || b == EDA_TERMINAL;
    }

    public static int processKind(Block b) {
        if (b == ETCHER) return FabProcessBlockEntity.ETCH;
        if (b == DEPOSITION) return FabProcessBlockEntity.DEPOSIT;
        if (b == CMP) return FabProcessBlockEntity.CMP;
        return FabProcessBlockEntity.ANNEAL;
    }

    public static int workKind(Block b) {
        if (b == CLEANROOM) return A6WorkBlockEntity.CLEANROOM;
        if (b == NETWORK_FABRIC) return A6WorkBlockEntity.FABRIC;
        return A6WorkBlockEntity.EDA;
    }

    /** 输出红石信号的通用基类。 */
    private abstract static class SignalBlock<T extends A6MachineBlockEntity> extends MachineBlock<T> {
        SignalBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return world.getBlockEntity(pos) instanceof A6MachineBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return getWeakRedstonePower(state, world, pos, d);
        }
    }

    public static final class LithographyBlock extends SignalBlock<LithographyBlockEntity> {
        public LithographyBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new LithographyBlockEntity(p, st); }
        @Override protected BlockEntityType<LithographyBlockEntity> getBlockEntityType() { return A6BlockEntities.LITHOGRAPHY; }
        @Nullable @Override protected BlockEntityTicker<LithographyBlockEntity> getServerTicker() { return LithographyBlockEntity::tick; }
    }

    public static final class ProcessBlock extends SignalBlock<FabProcessBlockEntity> {
        public ProcessBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) {
            return new FabProcessBlockEntity(p, st, processKind(st.getBlock()));
        }
        @Override protected BlockEntityType<FabProcessBlockEntity> getBlockEntityType() { return A6BlockEntities.PROCESS; }
        @Nullable @Override protected BlockEntityTicker<FabProcessBlockEntity> getServerTicker() { return FabProcessBlockEntity::tick; }
    }

    public static final class TesterBlock extends SignalBlock<DieTesterBlockEntity> {
        public TesterBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new DieTesterBlockEntity(p, st); }
        @Override protected BlockEntityType<DieTesterBlockEntity> getBlockEntityType() { return A6BlockEntities.TESTER; }
        @Nullable @Override protected BlockEntityTicker<DieTesterBlockEntity> getServerTicker() { return DieTesterBlockEntity::tick; }
    }

    public static final class PackagerBlock extends SignalBlock<PackagerBlockEntity> {
        public PackagerBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new PackagerBlockEntity(p, st); }
        @Override protected BlockEntityType<PackagerBlockEntity> getBlockEntityType() { return A6BlockEntities.PACKAGER; }
        @Nullable @Override protected BlockEntityTicker<PackagerBlockEntity> getServerTicker() { return PackagerBlockEntity::tick; }
    }

    public static final class RackBlock extends SignalBlock<HpcRackBlockEntity> {
        public RackBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new HpcRackBlockEntity(p, st); }
        @Override protected BlockEntityType<HpcRackBlockEntity> getBlockEntityType() { return A6BlockEntities.HPC_RACK; }
        @Nullable @Override protected BlockEntityTicker<HpcRackBlockEntity> getServerTicker() { return HpcRackBlockEntity::tick; }
    }

    public static final class ManifoldBlock extends SignalBlock<CoolingManifoldBlockEntity> {
        public ManifoldBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new CoolingManifoldBlockEntity(p, st); }
        @Override protected BlockEntityType<CoolingManifoldBlockEntity> getBlockEntityType() { return A6BlockEntities.COOLING; }
        @Nullable @Override protected BlockEntityTicker<CoolingManifoldBlockEntity> getServerTicker() { return CoolingManifoldBlockEntity::tick; }
    }

    public static final class WorkBlock extends SignalBlock<A6WorkBlockEntity> {
        public WorkBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) {
            return new A6WorkBlockEntity(p, st, workKind(st.getBlock()));
        }
        @Override protected BlockEntityType<A6WorkBlockEntity> getBlockEntityType() { return A6BlockEntities.WORK; }
        @Nullable @Override protected BlockEntityTicker<A6WorkBlockEntity> getServerTicker() { return A6WorkBlockEntity::tick; }
    }

    private A6Blocks() {}
}

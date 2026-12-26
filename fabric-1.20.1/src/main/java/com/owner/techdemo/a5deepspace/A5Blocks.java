package com.owner.techdemo.a5deepspace;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.a5deepspace.entity.A5WorkBlockEntity;
import com.owner.techdemo.a5deepspace.entity.DeepSpaceArrayBlockEntity;
import com.owner.techdemo.a5deepspace.entity.ElevatorAnchorBlockEntity;
import com.owner.techdemo.a5deepspace.entity.FusionReactorBlockEntity;
import com.owner.techdemo.a5deepspace.entity.IsotopeSeparatorBlockEntity;
import com.owner.techdemo.a5deepspace.entity.LifeSupportBlockEntity;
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

/** 1.3 Alpha 5 — 聚变 / 同位素 / 生命维持 / 深空通信 / 电梯 / 轨道船坞（12 方块）。 */
public final class A5Blocks {

    public static final Block FUSION_REACTOR = new FusionReactorBlock(FabricBlockSettings.create().hardness(10F).resistance(24F).mapColor(MapColor.CYAN));
    public static final Block ISOTOPE_SEPARATOR = new IsotopeSeparatorBlock(FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.LIGHT_BLUE));
    public static final Block LIFE_SUPPORT = new LifeSupportBlock(FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.LIME));
    public static final Block DEEP_SPACE_ARRAY = new DeepSpaceArrayBlock(FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.PURPLE));
    public static final Block ELEVATOR_ANCHOR = new ElevatorAnchorBlock(FabricBlockSettings.create().hardness(8F).resistance(20F).mapColor(MapColor.GRAY));
    public static final Block ORBITAL_SHIPYARD = new WorkBlock(FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.ORANGE));
    public static final Block STATION_CORE = new WorkBlock(FabricBlockSettings.create().hardness(4F).resistance(8F).mapColor(MapColor.GOLD));
    public static final Block ASTEROID_DOCK = new WorkBlock(FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.BROWN));
    public static final Block MISSION_CONSOLE = new WorkBlock(FabricBlockSettings.create().hardness(3F).resistance(6F).mapColor(MapColor.BLUE));
    public static final Block PROBE_ASSEMBLER = new WorkBlock(FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.RED));
    public static final Block FUSION_COIL = new Block(FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.LIGHT_BLUE));
    public static final Block RADIATION_SHIELD = new Block(FabricBlockSettings.create().hardness(8F).resistance(18F).mapColor(MapColor.GRAY));

    public static void register() {
        reg("a5d_fusion_reactor", FUSION_REACTOR);
        reg("a5d_isotope_separator", ISOTOPE_SEPARATOR);
        reg("a5d_life_support", LIFE_SUPPORT);
        reg("a5d_deep_space_array", DEEP_SPACE_ARRAY);
        reg("a5d_elevator_anchor", ELEVATOR_ANCHOR);
        reg("a5d_orbital_shipyard", ORBITAL_SHIPYARD);
        reg("a5d_station_core", STATION_CORE);
        reg("a5d_asteroid_dock", ASTEROID_DOCK);
        reg("a5d_mission_console", MISSION_CONSOLE);
        reg("a5d_probe_assembler", PROBE_ASSEMBLER);
        reg("a5d_fusion_coil", FUSION_COIL);
        reg("a5d_radiation_shield", RADIATION_SHIELD);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(block, new Item.Settings()));
    }

    public static boolean isA5(Block b) {
        return b == FUSION_REACTOR || b == ISOTOPE_SEPARATOR || b == LIFE_SUPPORT
                || b == DEEP_SPACE_ARRAY || b == ELEVATOR_ANCHOR || b == ORBITAL_SHIPYARD
                || b == STATION_CORE || b == ASTEROID_DOCK || b == MISSION_CONSOLE
                || b == PROBE_ASSEMBLER;
    }

    public static int workKind(Block b) {
        if (b == STATION_CORE) return A5WorkBlockEntity.STATION;
        if (b == ASTEROID_DOCK) return A5WorkBlockEntity.DOCK;
        if (b == MISSION_CONSOLE) return A5WorkBlockEntity.CONSOLE;
        return A5WorkBlockEntity.SHIPYARD;
    }

    public static final class FusionReactorBlock extends MachineBlock<FusionReactorBlockEntity> {
        public FusionReactorBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return world.getBlockEntity(pos) instanceof FusionReactorBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return getWeakRedstonePower(state, world, pos, d);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new FusionReactorBlockEntity(p, st); }
        @Override protected BlockEntityType<FusionReactorBlockEntity> getBlockEntityType() { return A5BlockEntities.FUSION_REACTOR; }
        @Nullable @Override protected BlockEntityTicker<FusionReactorBlockEntity> getServerTicker() { return FusionReactorBlockEntity::tick; }
    }

    public static final class IsotopeSeparatorBlock extends MachineBlock<IsotopeSeparatorBlockEntity> {
        public IsotopeSeparatorBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return world.getBlockEntity(pos) instanceof IsotopeSeparatorBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return getWeakRedstonePower(state, world, pos, d);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new IsotopeSeparatorBlockEntity(p, st); }
        @Override protected BlockEntityType<IsotopeSeparatorBlockEntity> getBlockEntityType() { return A5BlockEntities.ISOTOPE_SEPARATOR; }
        @Nullable @Override protected BlockEntityTicker<IsotopeSeparatorBlockEntity> getServerTicker() { return IsotopeSeparatorBlockEntity::tick; }
    }

    public static final class LifeSupportBlock extends MachineBlock<LifeSupportBlockEntity> {
        public LifeSupportBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return world.getBlockEntity(pos) instanceof LifeSupportBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return getWeakRedstonePower(state, world, pos, d);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new LifeSupportBlockEntity(p, st); }
        @Override protected BlockEntityType<LifeSupportBlockEntity> getBlockEntityType() { return A5BlockEntities.LIFE_SUPPORT; }
        @Nullable @Override protected BlockEntityTicker<LifeSupportBlockEntity> getServerTicker() { return LifeSupportBlockEntity::tick; }
    }

    public static final class DeepSpaceArrayBlock extends MachineBlock<DeepSpaceArrayBlockEntity> {
        public DeepSpaceArrayBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return world.getBlockEntity(pos) instanceof DeepSpaceArrayBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return getWeakRedstonePower(state, world, pos, d);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new DeepSpaceArrayBlockEntity(p, st); }
        @Override protected BlockEntityType<DeepSpaceArrayBlockEntity> getBlockEntityType() { return A5BlockEntities.DEEP_SPACE_ARRAY; }
        @Nullable @Override protected BlockEntityTicker<DeepSpaceArrayBlockEntity> getServerTicker() { return DeepSpaceArrayBlockEntity::tick; }
    }

    public static final class ElevatorAnchorBlock extends MachineBlock<ElevatorAnchorBlockEntity> {
        public ElevatorAnchorBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return world.getBlockEntity(pos) instanceof ElevatorAnchorBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return getWeakRedstonePower(state, world, pos, d);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new ElevatorAnchorBlockEntity(p, st); }
        @Override protected BlockEntityType<ElevatorAnchorBlockEntity> getBlockEntityType() { return A5BlockEntities.ELEVATOR_ANCHOR; }
        @Nullable @Override protected BlockEntityTicker<ElevatorAnchorBlockEntity> getServerTicker() { return ElevatorAnchorBlockEntity::tick; }
    }

    public static final class WorkBlock extends MachineBlock<A5WorkBlockEntity> {
        public WorkBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return world.getBlockEntity(pos) instanceof A5WorkBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return getWeakRedstonePower(state, world, pos, d);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) {
            return new A5WorkBlockEntity(p, st, workKind(st.getBlock()));
        }
        @Override protected BlockEntityType<A5WorkBlockEntity> getBlockEntityType() { return A5BlockEntities.WORK; }
        @Nullable @Override protected BlockEntityTicker<A5WorkBlockEntity> getServerTicker() { return A5WorkBlockEntity::tick; }
    }

    private A5Blocks() {}
}

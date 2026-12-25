package com.owner.techdemo.a3industry;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.a3industry.entity.AssemblyBlockEntity;
import com.owner.techdemo.a3industry.entity.DynoBlockEntity;
import com.owner.techdemo.a3industry.entity.ResearchRigBlockEntity;
import com.owner.techdemo.a3industry.entity.TorqueShaftBlockEntity;
import com.owner.techdemo.a3industry.entity.UnitGaugeBlockEntity;
import com.owner.techdemo.a3industry.entity.UtilityBlockEntity;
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

/** 1.3 Alpha 3 — 4 装配器 + 研究装置 + 6 实用机器 + 3 动力计量设备（14 方块）。 */
public final class A3Blocks {

    public static final Block FRAME_ASSEMBLER = new AssemblyBlock(FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.GRAY));
    public static final Block POWERTRAIN_ASSEMBLER = new AssemblyBlock(FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.ORANGE));
    public static final Block AVIONICS_ASSEMBLER = new AssemblyBlock(FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.CYAN));
    public static final Block FINAL_DOCK = new AssemblyBlock(FabricBlockSettings.create().hardness(8F).resistance(16F).mapColor(MapColor.GOLD));

    public static final Block RESEARCH_RIG = new ResearchRigBlock();

    public static final Block AUTO_MINER = new UtilityBlock(FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.GRAY));
    public static final Block AUTO_HARVESTER = new UtilityBlock(FabricBlockSettings.create().hardness(3F).resistance(6F).mapColor(MapColor.GREEN));
    public static final Block SORTER = new UtilityBlock(FabricBlockSettings.create().hardness(3F).resistance(6F).mapColor(MapColor.LIGHT_BLUE));
    public static final Block COMPRESSOR = new UtilityBlock(FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.RED));
    public static final Block CENTRIFUGE = new UtilityBlock(FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.PURPLE));
    public static final Block VEHICLE_CHARGER = new UtilityBlock(FabricBlockSettings.create().hardness(4F).resistance(8F).mapColor(MapColor.LIME));

    public static final Block TORQUE_SHAFT = new TorqueShaftBlock();
    public static final Block DYNO = new DynoBlock();
    public static final Block UNIT_GAUGE = new UnitGaugeBlock();

    public static void register() {
        reg("a3i_frame_assembler", FRAME_ASSEMBLER);
        reg("a3i_powertrain_assembler", POWERTRAIN_ASSEMBLER);
        reg("a3i_avionics_assembler", AVIONICS_ASSEMBLER);
        reg("a3i_final_dock", FINAL_DOCK);
        reg("a3i_research_rig", RESEARCH_RIG);
        reg("a3i_auto_miner", AUTO_MINER);
        reg("a3i_auto_harvester", AUTO_HARVESTER);
        reg("a3i_sorter", SORTER);
        reg("a3i_compressor", COMPRESSOR);
        reg("a3i_centrifuge", CENTRIFUGE);
        reg("a3i_vehicle_charger", VEHICLE_CHARGER);
        reg("a3i_torque_shaft", TORQUE_SHAFT);
        reg("a3i_dyno", DYNO);
        reg("a3i_unit_gauge", UNIT_GAUGE);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(block, new Item.Settings()));
    }

    public static boolean isA3(Block b) {
        return b instanceof AssemblyBlock || b instanceof UtilityBlock
                || b == RESEARCH_RIG || b == TORQUE_SHAFT || b == DYNO || b == UNIT_GAUGE;
    }

    /** 供审计与命令使用的 ID 前缀判定 */
    public static boolean isA3Id(String id) { return id.startsWith(A3Industry.PREFIX); }

    public static final class AssemblyBlock extends MachineBlock<AssemblyBlockEntity> {
        public AssemblyBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new AssemblyBlockEntity(p, st, 0); }
        @Override protected BlockEntityType<AssemblyBlockEntity> getBlockEntityType() { return A3BlockEntities.ASSEMBLY; }
        @Nullable @Override protected BlockEntityTicker<AssemblyBlockEntity> getServerTicker() { return AssemblyBlockEntity::tick; }
    }

    public static final class ResearchRigBlock extends MachineBlock<ResearchRigBlockEntity> {
        public ResearchRigBlock() { super(FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.BLUE)); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return world.getBlockEntity(pos) instanceof ResearchRigBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return getWeakRedstonePower(state, world, pos, direction);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new ResearchRigBlockEntity(p, st); }
        @Override protected BlockEntityType<ResearchRigBlockEntity> getBlockEntityType() { return A3BlockEntities.RESEARCH_RIG; }
        @Nullable @Override protected BlockEntityTicker<ResearchRigBlockEntity> getServerTicker() { return ResearchRigBlockEntity::tick; }
    }

    public static final class UtilityBlock extends MachineBlock<UtilityBlockEntity> {
        public UtilityBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return world.getBlockEntity(pos) instanceof UtilityBlockEntity be ? be.signal : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return getWeakRedstonePower(state, world, pos, direction);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new UtilityBlockEntity(p, st, 0); }
        @Override protected BlockEntityType<UtilityBlockEntity> getBlockEntityType() { return A3BlockEntities.UTILITY; }
        @Nullable @Override protected BlockEntityTicker<UtilityBlockEntity> getServerTicker() { return UtilityBlockEntity::tick; }
    }

    public static final class TorqueShaftBlock extends MachineBlock<TorqueShaftBlockEntity> {
        public TorqueShaftBlock() { super(FabricBlockSettings.create().hardness(4F).resistance(8F).mapColor(MapColor.GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new TorqueShaftBlockEntity(p, st); }
        @Override protected BlockEntityType<TorqueShaftBlockEntity> getBlockEntityType() { return A3BlockEntities.TORQUE_SHAFT; }
        @Nullable @Override protected BlockEntityTicker<TorqueShaftBlockEntity> getServerTicker() { return TorqueShaftBlockEntity::tick; }
    }

    public static final class DynoBlock extends MachineBlock<DynoBlockEntity> {
        public DynoBlock() { super(FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.GOLD)); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return world.getBlockEntity(pos) instanceof DynoBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return getWeakRedstonePower(state, world, pos, direction);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new DynoBlockEntity(p, st); }
        @Override protected BlockEntityType<DynoBlockEntity> getBlockEntityType() { return A3BlockEntities.DYNO; }
        @Nullable @Override protected BlockEntityTicker<DynoBlockEntity> getServerTicker() { return DynoBlockEntity::tick; }
    }

    public static final class UnitGaugeBlock extends MachineBlock<UnitGaugeBlockEntity> {
        public UnitGaugeBlock() { super(FabricBlockSettings.create().hardness(2F).resistance(4F).mapColor(MapColor.CYAN)); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return world.getBlockEntity(pos) instanceof UnitGaugeBlockEntity be ? be.signal : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return getWeakRedstonePower(state, world, pos, direction);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new UnitGaugeBlockEntity(p, st); }
        @Override protected BlockEntityType<UnitGaugeBlockEntity> getBlockEntityType() { return A3BlockEntities.UNIT_GAUGE; }
        @Nullable @Override protected BlockEntityTicker<UnitGaugeBlockEntity> getServerTicker() { return UnitGaugeBlockEntity::tick; }
    }

    private A3Blocks() {}
}

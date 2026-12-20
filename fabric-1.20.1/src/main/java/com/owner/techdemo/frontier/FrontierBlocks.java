package com.owner.techdemo.frontier;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.frontier.entity.*;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * 1.2 Beta 1 — 前沿工业系统：真正的多方块冶炼厂 + 研究台 + 深层采矿机。
 * 不是计数器方块——有结构检测、真 GUI、配方、库存、磨损、科技解锁。
 */
public final class FrontierBlocks {

    // 主机（多方块核心，带 GUI）
    public static final Block SMELTER_CORE = new SmelterCoreBlock();
    // 外壳（搭 3×3×3 框架，8 个成型）
    public static final Block SMELTER_CASING = simple(10F, MapColor.IRON_GRAY);
    // 研究台（科技树）
    public static final Block RESEARCH_TABLE = new ResearchTableBlock();
    // 深层采矿机（实用机器）
    public static final Block MINER = new MinerBlock();

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h * 2).mapColor(c));
    }

    public static void register() {
        reg("frontier_smelter_core", SMELTER_CORE);
        reg("frontier_smelter_casing", SMELTER_CASING);
        reg("frontier_research_table", RESEARCH_TABLE);
        reg("frontier_miner", MINER);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    // 多方块核心：运行时发光的机器方块
    public static final class SmelterCoreBlock extends MachineBlock<SmelterCoreBlockEntity> {
        public SmelterCoreBlock() {
            super(FabricBlockSettings.create().hardness(12F).luminance(15).mapColor(MapColor.ORANGE));
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SmelterCoreBlockEntity(p, s); }
        @Override protected BlockEntityType<SmelterCoreBlockEntity> getBlockEntityType() { return FrontierBlockEntities.SMELTER_CORE; }
        @Nullable @Override protected BlockEntityTicker<SmelterCoreBlockEntity> getServerTicker() { return SmelterCoreBlockEntity::tick; }
    }

    public static final class ResearchTableBlock extends MachineBlock<ResearchTableBlockEntity> {
        public ResearchTableBlock() {
            super(FabricBlockSettings.create().hardness(8F).luminance(9).mapColor(MapColor.PURPLE));
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ResearchTableBlockEntity(p, s); }
        @Override protected BlockEntityType<ResearchTableBlockEntity> getBlockEntityType() { return FrontierBlockEntities.RESEARCH_TABLE; }
        @Nullable @Override protected BlockEntityTicker<ResearchTableBlockEntity> getServerTicker() { return ResearchTableBlockEntity::tick; }
    }

    public static final class MinerBlock extends MachineBlock<FrontierMinerBlockEntity> {
        public MinerBlock() {
            super(FabricBlockSettings.create().hardness(10F).luminance(7).mapColor(MapColor.STONE_GRAY));
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new FrontierMinerBlockEntity(p, s); }
        @Override protected BlockEntityType<FrontierMinerBlockEntity> getBlockEntityType() { return FrontierBlockEntities.MINER; }
        @Nullable @Override protected BlockEntityTicker<FrontierMinerBlockEntity> getServerTicker() { return FrontierMinerBlockEntity::tick; }
    }

    private FrontierBlocks() {}
}

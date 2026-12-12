package com.owner.techdemo.pa1;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.pa1.entity.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** Pre-Alpha 1 全部方块注册 - 19 个新内容 */
public final class PA1Blocks {

    // ===== 带 BlockEntity 的机器 =====
    public static final Block ITEM_VIEWER = new ItemViewerBlock();
    public static final Block ADVANCED_FURNACE = new AdvancedFurnaceBlock();
    public static final Block EXPLOSION_GENERATOR = new ExplosionGeneratorBlock();
    public static final Block MEGA_CHEST = new MegaChestBlock();
    public static final Block POWER_STATION = new PowerStationBlock();

    // ===== 纯功能方块 =====
    public static final Block MID_PC_CASE = simple(4.0F, MapColor.GRAY);
    public static final Block CABLE = simple(1.0F, MapColor.ORANGE);
    public static final Block PIPE = simple(1.0F, MapColor.LIGHT_BLUE);
    public static final Block LAMP = new LampBlock();
    public static final Block PARKING_SPACE = simple(2.0F, MapColor.YELLOW);
    public static final Block LOCK = new LockBlock();
    public static final Block FAST_REDSTONE_REPEATER = new FastRepeaterBlock();
    public static final Block BLOCK_HEATER = new BlockHeaterBlock();
    public static final Block GEAR = simple(4.0F, MapColor.IRON_GRAY);
    public static final Block MAX_TNT = new MaxTntBlock();
    public static final Block EXPLOSION_SUPPRESSOR = simple(5.0F, MapColor.CYAN);
    public static final Block PULL_ROPE = new PullRopeBlock();

    private static Block simple(float hardness, MapColor color) {
        return new Block(FabricBlockSettings.create().hardness(hardness).resistance(hardness * 2).mapColor(color));
    }

    public static void register() {
        register("item_viewer", ITEM_VIEWER);
        register("advanced_furnace", ADVANCED_FURNACE);
        register("explosion_generator", EXPLOSION_GENERATOR);
        register("mega_shared_chest", MEGA_CHEST);
        register("power_station", POWER_STATION);
        register("mid_pc_case", MID_PC_CASE);
        register("cable", CABLE);
        register("pipe", PIPE);
        register("lamp", LAMP);
        register("parking_space", PARKING_SPACE);
        register("lock", LOCK);
        register("fast_redstone_repeater", FAST_REDSTONE_REPEATER);
        register("block_heater", BLOCK_HEATER);
        register("gear", GEAR);
        register("max_tnt", MAX_TNT);
        register("explosion_suppressor", EXPLOSION_SUPPRESSOR);
        register("pull_rope", PULL_ROPE);
    }

    private static void register(String path, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(path), block);
        Registry.register(Registries.ITEM, TechDemo.id(path),
                new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    // ===== 机器方块类（复用 MachineBlock 基类） =====

    public static final class ItemViewerBlock extends MachineBlock<ItemViewerBlockEntity> {
        public ItemViewerBlock() { super(FabricBlockSettings.create().hardness(3.0F).resistance(6.0F).luminance(5).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ItemViewerBlockEntity(p, s); }
        @Override protected BlockEntityType<ItemViewerBlockEntity> getBlockEntityType() { return PA1BlockEntities.ITEM_VIEWER; }
        @Nullable @Override protected BlockEntityTicker<ItemViewerBlockEntity> getServerTicker() { return null; }
    }

    public static final class AdvancedFurnaceBlock extends MachineBlock<AdvancedFurnaceBlockEntity> {
        public AdvancedFurnaceBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(10.0F).luminance(10).mapColor(MapColor.STONE_GRAY)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AdvancedFurnaceBlockEntity(p, s); }
        @Override protected BlockEntityType<AdvancedFurnaceBlockEntity> getBlockEntityType() { return PA1BlockEntities.ADVANCED_FURNACE; }
        @Nullable @Override protected BlockEntityTicker<AdvancedFurnaceBlockEntity> getServerTicker() { return AdvancedFurnaceBlockEntity::tick; }
    }

    public static final class ExplosionGeneratorBlock extends MachineBlock<ExplosionGeneratorBlockEntity> {
        public ExplosionGeneratorBlock() { super(FabricBlockSettings.create().hardness(6.0F).resistance(12.0F).mapColor(MapColor.RED)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new ExplosionGeneratorBlockEntity(p, s); }
        @Override protected BlockEntityType<ExplosionGeneratorBlockEntity> getBlockEntityType() { return PA1BlockEntities.EXPLOSION_GENERATOR; }
        @Nullable @Override protected BlockEntityTicker<ExplosionGeneratorBlockEntity> getServerTicker() { return ExplosionGeneratorBlockEntity::tick; }
        @Override public void neighborUpdate(BlockState state, World world, BlockPos pos, Block block, BlockPos fromPos, boolean notify) {
            super.neighborUpdate(state, world, pos, block, fromPos, notify);
            if (!world.isClient && world.isReceivingRedstonePower(pos)) {
                BlockEntity be = world.getBlockEntity(pos);
                if (be instanceof ExplosionGeneratorBlockEntity gen) gen.trigger();
            }
        }
    }

    public static final class MegaChestBlock extends MachineBlock<MegaSharedChestBlockEntity> {
        public MegaChestBlock() { super(FabricBlockSettings.create().hardness(4.0F).resistance(8.0F).mapColor(MapColor.BROWN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new MegaSharedChestBlockEntity(p, s); }
        @Override protected BlockEntityType<MegaSharedChestBlockEntity> getBlockEntityType() { return PA1BlockEntities.MEGA_CHEST; }
        @Nullable @Override protected BlockEntityTicker<MegaSharedChestBlockEntity> getServerTicker() { return null; }
    }

    public static final class PowerStationBlock extends MachineBlock<PowerStationBlockEntity> {
        public PowerStationBlock() { super(FabricBlockSettings.create().hardness(6.0F).resistance(12.0F).luminance(12).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PowerStationBlockEntity(p, s); }
        @Override protected BlockEntityType<PowerStationBlockEntity> getBlockEntityType() { return PA1BlockEntities.POWER_STATION; }
        @Nullable @Override protected BlockEntityTicker<PowerStationBlockEntity> getServerTicker() { return PowerStationBlockEntity::tick; }
    }

    // ===== 纯功能方块（用 Block + 属性/覆盖方法实现功能） =====

    /** 灯：强发光方块 */
    public static final class LampBlock extends Block {
        public LampBlock() { super(FabricBlockSettings.create().hardness(0.5F).luminance(15).mapColor(MapColor.YELLOW)); }
    }

    /** 锁：硬方块，作为"可锁定容器"的标记（配合 LockItem 使用） */
    public static final class LockBlock extends Block {
        public LockBlock() { super(FabricBlockSettings.create().hardness(5.0F).resistance(30.0F).mapColor(MapColor.GOLD)); }
    }

    /** 高速红石中继器：发出恒强红石信号的方块（演示"高速"=零延迟Constant信号） */
    public static final class FastRepeaterBlock extends Block {
        public FastRepeaterBlock() { super(FabricBlockSettings.create().hardness(1.0F).mapColor(MapColor.RED)); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getStrongRedstonePower(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, net.minecraft.util.math.Direction dir) { return 15; }
        @Override public int getWeakRedstonePower(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, net.minecraft.util.math.Direction dir) { return 15; }
    }

    /** 方块加热器：每 tick 加热上方方块 */
    public static final class BlockHeaterBlock extends Block implements BlockEntityProvider {
        public BlockHeaterBlock() { super(FabricBlockSettings.create().hardness(4.0F).luminance(8).mapColor(MapColor.RED)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new HeaterBlockEntity(p, s); }
        @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World w, BlockState s, BlockEntityType<T> t) {
            if (!w.isClient && t == PA1BlockEntities.HEATER) {
                return (w1,p,s1,be) -> { PA1Logic.heatAbove(w1, p); ((HeaterBlockEntity) be).increment(); };
            }
            return null;
        }
    }

    /** Max-TNT：被破坏或红石激活时产生超大爆炸 */
    public static final class MaxTntBlock extends Block {
        public MaxTntBlock() { super(FabricBlockSettings.create().hardness(0.5F).mapColor(MapColor.RED)); }
        @Override public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
            super.onBlockAdded(state, world, pos, oldState, notify);
            if (!world.isClient && world.isReceivingRedstonePower(pos)) {
                explode(world, pos);
            }
        }
        @Override public void neighborUpdate(BlockState state, World world, BlockPos pos, Block block, BlockPos fromPos, boolean notify) {
            super.neighborUpdate(state, world, pos, block, fromPos, notify);
            if (!world.isClient && world.isReceivingRedstonePower(pos)) explode(world, pos);
        }
        private void explode(World world, BlockPos pos) {
            if (PA1Logic.hasSuppressorNear(world, pos, 8)) {
                world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState()); // 被抑制：直接消失，不爆炸
                return;
            }
            world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState());
            PA1Logic.explode(world, pos, 12.0F); // Max 当量
        }
    }

    /** 拉绳：被红石激活时向聊天广播"拉绳触发"（配合 PullRopeLogic） */
    public static final class PullRopeBlock extends Block {
        public PullRopeBlock() { super(FabricBlockSettings.create().hardness(0.5F).mapColor(MapColor.BROWN)); }
        @Override public void neighborUpdate(BlockState state, World world, BlockPos pos, Block block, BlockPos fromPos, boolean notify) {
            super.neighborUpdate(state, world, pos, block, fromPos, notify);
            // 红石信号变化即为"拉动"事件，交给日志系统记录
            if (!world.isClient && world.isReceivingRedstonePower(pos)) {
                PA1Logic.markPull(world, pos);
            }
        }
    }
}

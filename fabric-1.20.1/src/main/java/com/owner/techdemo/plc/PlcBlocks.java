package com.owner.techdemo.plc;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.block.MachineBlock;
import com.owner.techdemo.plc.entity.PlcBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** 1.3 build43a — PLC 可编程逻辑控制器方块 + 配套部件 */
public final class PlcBlocks {
    public static final Block PLC = new PlcBlock();
    public static final Block PLC_PROGRAMMER = simple(5.0F, net.minecraft.block.MapColor.CYAN);
    public static final Block LOGIC_ANALYZER = simple(4.0F, net.minecraft.block.MapColor.LIME);

    private static Block simple(float h, net.minecraft.block.MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h * 2).mapColor(c));
    }

    public static void register() {
        reg("plc43_controller", PLC);
        reg("plc43_programmer", PLC_PROGRAMMER);
        reg("plc43_analyzer", LOGIC_ANALYZER);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    /** PLC 方块：红石输出强度 = 程序 OUT 端口最大值 */
    public static final class PlcBlock extends MachineBlock<PlcBlockEntity> {
        public PlcBlock() { super(FabricBlockSettings.create().hardness(5.0F).luminance(6).mapColor(net.minecraft.block.MapColor.CYAN)); }

        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new PlcBlockEntity(p, s); }
        @Override protected BlockEntityType<PlcBlockEntity> getBlockEntityType() { return PlcBlockEntities.PLC; }
        @Nullable @Override protected BlockEntityTicker<PlcBlockEntity> getServerTicker() { return PlcBlockEntity::tick; }

        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return output(world, pos);
        }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return output(world, pos);
        }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }

        private static int output(BlockView world, BlockPos pos) {
            BlockEntity be = world.getBlockEntity(pos);
            if (be instanceof PlcBlockEntity plc) {
                int max = 0;
                for (int i = 0; i < PlcVm.PORT_COUNT; i++) max = Math.max(max, plc.getOutput(i));
                return max;
            }
            return 0;
        }
    }

    private PlcBlocks() {}
}

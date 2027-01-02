package com.owner.techdemo.p20b;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.p20b.entity.P20bWorkBlockEntity;
import com.owner.techdemo.p20proto.P20Blocks;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * 2.0 原型 2 — 多方块结构方块与轨道计轴/闭塞信号方块。
 */
public final class P20bBlocks {

    public static final Block FRAME = plain(6.0F, MapColor.GRAY, 0);
    public static final Block DEPOT_CORE = work(8.0F, MapColor.BLUE, 8, 0);
    public static final Block SCALE_CORE = work(8.0F, MapColor.LIGHT_GRAY, 6, 1);
    public static final Block LAYER_CORE = work(8.0F, MapColor.ORANGE, 6, 2);
    public static final Block TOWER_CORE = work(8.0F, MapColor.YELLOW, 6, 3);
    public static final Block AXLE_COUNTER = work(5.0F, MapColor.RED, 4, 4);
    public static final Block BLOCK_SIGNAL = work(5.0F, MapColor.LIME, 12, 5);
    public static final Block RAIL_TERMINAL = work(6.0F, MapColor.CYAN, 8, 6);

    public static final Map<Block, Integer> KINDS = new HashMap<>();
    private static int nextKind = 0;

    private static Block plain(float h, MapColor c, int light) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h * 2.0F)
                .mapColor(c).luminance(light));
    }

    private static Block work(float h, MapColor c, int light, int kind) {
        return new WorkBlock(FabricBlockSettings.create().hardness(h).resistance(h * 2.0F)
                .mapColor(c).luminance(light), kind);
    }

    public static void register() {
        reg("p20b_frame", FRAME, false);
        reg("p20b_depot_core", DEPOT_CORE, true);
        reg("p20b_scale_core", SCALE_CORE, true);
        reg("p20b_layer_core", LAYER_CORE, true);
        reg("p20b_tower_core", TOWER_CORE, true);
        reg("p20b_axle_counter", AXLE_COUNTER, true);
        reg("p20b_block_signal", BLOCK_SIGNAL, true);
        reg("p20b_rail_terminal", RAIL_TERMINAL, true);
    }

    private static void reg(String id, Block b, boolean hasEntity) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(b, new Item.Settings()));
        if (hasEntity) KINDS.put(b, nextKind++);
    }

    public static boolean isP20b(Block b) { return b == FRAME || KINDS.containsKey(b); }
    public static int kindOf(Block b) { return KINDS.getOrDefault(b, -1); }
    public static boolean isP20bMains(Block b) { return KINDS.containsKey(b); }
    public static boolean isP20bFluid(Block b) { return b == DEPOT_CORE || b == TOWER_CORE; }
    public static boolean isP20bThermal(Block b) { return b == DEPOT_CORE || b == LAYER_CORE; }

    public static final class WorkBlock extends Block implements BlockEntityProvider {
        private final int kind;
        public WorkBlock(FabricBlockSettings settings, int kind) {
            super(settings);
            this.kind = kind;
            this.setDefaultState(this.stateManager.getDefaultState()
                    .with(P20Blocks.SIGNAL, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(P20Blocks.SIGNAL);
        }

        @Override
        public boolean emitsRedstonePower(BlockState state) { return true; }

        @Override
        public int getWeakRedstonePower(BlockState state, BlockView view, BlockPos pos, net.minecraft.util.math.Direction dir) {
            return state.get(P20Blocks.SIGNAL) * 5;
        }

        @Nullable @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new P20bWorkBlockEntity(pos, state, kind);
        }

        @Nullable @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
            return world.isClient ? null : (w, p, s, be) -> {
                if (be instanceof P20bWorkBlockEntity m) m.tick(w, p);
            };
        }
    }

    private P20bBlocks() {}
}

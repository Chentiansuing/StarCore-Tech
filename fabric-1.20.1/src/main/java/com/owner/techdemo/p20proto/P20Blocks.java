package com.owner.techdemo.p20proto;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.p20proto.entity.P20WorkBlockEntity;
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
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** 2.0 原型 1 — 20 个重载运输与动力机械方块。 */
public final class P20Blocks {

    public static final IntProperty SIGNAL = IntProperty.of("p20_signal", 0, 3);
    public static final Map<Block, Integer> KINDS = new HashMap<>();

    public static final Block DIESEL_LOCO = work(8.0F, MapColor.GREEN, 6);
    public static final Block ELECTRIC_LOCO = work(8.0F, MapColor.BLUE, 8);
    public static final Block MINING_TRUCK = work(8.0F, MapColor.YELLOW, 6);
    public static final Block FLATCAR = work(6.0F, MapColor.GRAY, 0);
    public static final Block CONTAINER = work(5.0F, MapColor.RED, 0);
    public static final Block RAIL_TRACK = work(6.0F, MapColor.LIGHT_GRAY, 0);
    public static final Block RAIL_SWITCH = work(6.0F, MapColor.ORANGE, 4);
    public static final Block RAIL_SIGNAL = work(4.0F, MapColor.LIME, 12);
    public static final Block LEVEL_CROSSING = work(5.0F, MapColor.RED, 8);
    public static final Block TURNTABLE = work(7.0F, MapColor.GRAY, 2);
    public static final Block COAL_TENDER = work(6.0F, MapColor.BLACK, 0);
    public static final Block FUELING_STATION = work(5.0F, MapColor.YELLOW, 6);
    public static final Block WEIGHBRIDGE = work(6.0F, MapColor.LIGHT_GRAY, 4);
    public static final Block LOADING_HOPPER = work(7.0F, MapColor.ORANGE, 4);
    public static final Block UNLOADER = work(7.0F, MapColor.CYAN, 4);
    public static final Block DISPATCH_TOWER = work(7.0F, MapColor.BLUE, 10);
    public static final Block MILESTONE = work(3.0F, MapColor.WHITE, 0);
    public static final Block SLEEPER = work(4.0F, MapColor.BROWN, 0);
    public static final Block MAINTENANCE_BAY = work(6.0F, MapColor.GRAY, 6);
    public static final Block BRAKE_TEST_BENCH = work(5.0F, MapColor.RED, 6);

    private static Block work(float hardness, MapColor color, int light) {
        return new WorkBlock(FabricBlockSettings.create()
                .hardness(hardness).resistance(hardness * 2.0F).mapColor(color).luminance(light));
    }

    public static void register() {
        reg("p20_diesel_loco", DIESEL_LOCO, 0);
        reg("p20_electric_loco", ELECTRIC_LOCO, 1);
        reg("p20_mining_truck", MINING_TRUCK, 2);
        reg("p20_flatcar", FLATCAR, 3);
        reg("p20_container", CONTAINER, 4);
        reg("p20_rail_track", RAIL_TRACK, 5);
        reg("p20_rail_switch", RAIL_SWITCH, 6);
        reg("p20_rail_signal", RAIL_SIGNAL, 7);
        reg("p20_level_crossing", LEVEL_CROSSING, 8);
        reg("p20_turntable", TURNTABLE, 9);
        reg("p20_coal_tender", COAL_TENDER, 10);
        reg("p20_fueling_station", FUELING_STATION, 11);
        reg("p20_weighbridge", WEIGHBRIDGE, 12);
        reg("p20_loading_hopper", LOADING_HOPPER, 13);
        reg("p20_unloader", UNLOADER, 14);
        reg("p20_dispatch_tower", DISPATCH_TOWER, 15);
        reg("p20_milestone", MILESTONE, 16);
        reg("p20_sleeper", SLEEPER, 17);
        reg("p20_maintenance_bay", MAINTENANCE_BAY, 18);
        reg("p20_brake_test_bench", BRAKE_TEST_BENCH, 19);
    }

    private static void reg(String id, Block b, int kind) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(b, new Item.Settings()));
        KINDS.put(b, kind);
    }

    public static boolean isP20(Block b) { return KINDS.containsKey(b); }
    public static int kindOf(Block b) { return KINDS.getOrDefault(b, -1); }
    public static boolean isP20Mains(Block b) { return KINDS.containsKey(b) && (kindOf(b) < 3 || (kindOf(b) >= 6 && kindOf(b) <= 19)); }
    public static boolean isP20Fluid(Block b) {
        int k = kindOf(b);
        return k == 0 || k == 10 || k == 11 || k == 18;
    }
    public static boolean isP20Thermal(Block b) {
        int k = kindOf(b);
        return k == 0 || k == 1 || k == 18;
    }

    public static final class WorkBlock extends Block implements BlockEntityProvider {
        public WorkBlock(FabricBlockSettings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(SIGNAL, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(SIGNAL);
        }

        @Override
        public boolean emitsRedstonePower(BlockState state) {
            return state.get(SIGNAL) > 0;
        }

        @Override
        public int getWeakRedstonePower(BlockState state, net.minecraft.world.BlockView view, BlockPos pos, net.minecraft.util.math.Direction dir) {
            return state.get(SIGNAL) * 5;
        }

        @Nullable @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new P20WorkBlockEntity(pos, state, P20Blocks.kindOf(state.getBlock()));
        }

        @Nullable @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
            return world.isClient ? null : (w, p, s, be) -> {
                if (be instanceof P20WorkBlockEntity m) m.tick(w, p);
            };
        }
    }

    private P20Blocks() {}
}

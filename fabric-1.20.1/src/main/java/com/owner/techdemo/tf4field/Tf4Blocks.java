package com.owner.techdemo.tf4field;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.tf4field.entity.Tf4WorkBlockEntity;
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
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * 2.0 原型 4 — StarCore Comprehensive 30 个场物理与工业结构方块。
 * p30_signal 属性 0..3 表示档位/状态，输出红石。
 */
public final class Tf4Blocks {

    public static final IntProperty SIGNAL = IntProperty.of("tf4_mode", 0, 3);

    public static final String[] IDS = {
            "tf4_rope_anchor", "tf4_rope_tensioner", "tf4_guyline", "tf4_bolt_bank", "tf4_torque_bench",
            "tf4_seismic_base", "tf4_tmd", "tf4_x_brace", "tf4_shear_key", "tf4_flex_joint", "tf4_seismic_sensor",
            "tf4_socket_2pin", "tf4_socket_3pin", "tf4_patch_panel", "tf4_junction_box",
            "tf4_cable_tray", "tf4_conduit", "tf4_power_cable", "tf4_fiber_cable",
            "tf4_gravity_plating", "tf4_gravity_lift", "tf4_gravimeter",
            "tf4_magnet_neodymium", "tf4_magnet_electro", "tf4_magnet_super",
            "tf4_magnetic_clamp", "tf4_magnetic_separator", "tf4_hall_sensor", "tf4_coil_winding", "tf4_field_generator"
    };

    private static final MapColor[] COLORS = {
            MapColor.ORANGE, MapColor.GOLD, MapColor.YELLOW, MapColor.GRAY, MapColor.LIGHT_GRAY,
            MapColor.BLACK, MapColor.RED, MapColor.GRAY, MapColor.BROWN, MapColor.BLUE, MapColor.YELLOW,
            MapColor.WHITE, MapColor.YELLOW, MapColor.BLUE, MapColor.GRAY,
            MapColor.LIGHT_GRAY, MapColor.GRAY, MapColor.ORANGE, MapColor.CYAN,
            MapColor.PURPLE, MapColor.PURPLE, MapColor.BLUE,
            MapColor.RED, MapColor.RED, MapColor.CYAN,
            MapColor.ORANGE, MapColor.GRAY, MapColor.LIME, MapColor.ORANGE, MapColor.PURPLE
    };

    public static final Block[] ALL = new Block[IDS.length];
    public static final Map<Block, Integer> KINDS = new HashMap<>();

    static {
        for (int i = 0; i < IDS.length; i++) {
            ALL[i] = new WorkBlock(FabricBlockSettings.create()
                    .hardness(3.0F + (i / 5) * 0.6F).resistance(9.0F).mapColor(COLORS[i])
                    .luminance(i == 10 || i == 21 || i == 27 || i == 29 ? 8 : 0));
        }
    }

    public static void register() {
        for (int i = 0; i < IDS.length; i++) {
            Registry.register(Registries.BLOCK, TechDemo.id(IDS[i]), ALL[i]);
            Registry.register(Registries.ITEM, TechDemo.id(IDS[i]), new BlockItem(ALL[i], new Item.Settings()));
            KINDS.put(ALL[i], i);
        }
    }

    public static boolean isTf4(Block b) { return KINDS.containsKey(b); }
    public static int kindOf(Block b) { return KINDS.getOrDefault(b, -1); }
    public static boolean isTf4Mains(Block b) {
        int k = kindOf(b);
        return k >= 0 && (k >= 11 || k == 3 || k == 4 || k == 6 || k == 10);
    }
    public static boolean isTf4Fluid(Block b) {
        int k = kindOf(b);
        return k == 5 || k == 6 || k == 24 || k == 29;
    }
    public static boolean isTf4Thermal(Block b) {
        int k = kindOf(b);
        return k == 23 || k == 24 || k == 28 || k == 29;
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
        public boolean emitsRedstonePower(BlockState state) { return true; }

        @Override
        public int getWeakRedstonePower(BlockState state, BlockView view, BlockPos pos, net.minecraft.util.math.Direction dir) {
            return state.get(SIGNAL) * 5;
        }

        @Nullable @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Tf4WorkBlockEntity(pos, state, kindOf(state.getBlock()));
        }

        @Nullable @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
            return world.isClient ? null : (w, p, s, be) -> {
                if (be instanceof Tf4WorkBlockEntity m) m.tick(w, p);
            };
        }
    }

    private Tf4Blocks() {}
}

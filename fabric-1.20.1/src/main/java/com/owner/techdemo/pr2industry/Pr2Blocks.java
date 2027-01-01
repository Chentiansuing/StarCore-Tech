package com.owner.techdemo.pr2industry;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.pr2industry.entity.Pr2WorkBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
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

/** 1.3 Prerelease 2 — 36 个纯科技重工业方块：矿山采选 12 / 冶金轧制 12 / 厂房物流 12。 */
public final class Pr2Blocks {

    // === 矿山采选（12）===
    public static final Block ROCK_DRILL = work(5.5F, MapColor.GRAY);
    public static final Block BUCKET_EXCAVATOR = work(7F, MapColor.YELLOW);
    public static final Block JAW_CRUSHER = work(7F, MapColor.BROWN);
    public static final Block CONE_CRUSHER = work(7.5F, MapColor.ORANGE);
    public static final Block VIBRATING_SCREEN = work(5F, MapColor.LIGHT_GRAY);
    public static final Block MAGNETIC_SEPARATOR = work(5.5F, MapColor.RED);
    public static final Block FLOTATION_CELL = work(5F, MapColor.BLUE);
    public static final Block ORE_WASHER = work(5F, MapColor.CYAN);
    public static final Block BELT_CONVEYOR = work(4F, MapColor.BLACK);
    public static final Block STACK_RECLAIMER = work(6F, MapColor.YELLOW);
    public static final Block ORE_SILO = work(6.5F, MapColor.LIGHT_GRAY);
    public static final Block DUST_COLLECTOR = work(4.5F, MapColor.GRAY);

    // === 冶金轧制（12）===
    public static final Block BLAST_FURNACE = work(9F, MapColor.RED);
    public static final Block HOT_BLAST_STOVE = work(8F, MapColor.ORANGE);
    public static final Block BASIC_OXYGEN_FURNACE = work(9F, MapColor.RED);
    public static final Block CONTINUOUS_CASTER = work(8F, MapColor.GOLD);
    public static final Block SLAB_REHEAT_FURNACE = work(8F, MapColor.ORANGE);
    public static final Block ROUGHING_MILL = work(9F, MapColor.GRAY);
    public static final Block FINISHING_MILL = work(9F, MapColor.LIGHT_GRAY);
    public static final Block COIL_REEL = work(7F, MapColor.CYAN);
    public static final Block ANNEALING_FURNACE = work(7F, MapColor.BROWN);
    public static final Block QUENCH_TANK = work(6F, MapColor.BLUE);
    public static final Block TEMPER_FURNACE = work(7F, MapColor.ORANGE);
    public static final Block HARDNESS_TESTER = work(6F, MapColor.CYAN);

    // === 厂房物流（12）===
    public static final Block CONCRETE_MIXER = work(6F, MapColor.LIGHT_GRAY);
    public static final Block PRECAST_MOLD = work(5F, MapColor.GRAY);
    public static final Block STEEL_COLUMN = work(6F, MapColor.GRAY);
    public static final Block STEEL_TRUSS = work(6F, MapColor.LIGHT_GRAY);
    public static final Block OVERHEAD_CRANE = work(7F, MapColor.YELLOW);
    public static final Block GANTRY_CRANE = work(7.5F, MapColor.ORANGE);
    public static final Block FORKLIFT = work(5F, MapColor.YELLOW);
    public static final Block RAIL_LOADER = work(7F, MapColor.BROWN);
    public static final Block WEIGHBRIDGE = work(6F, MapColor.GRAY);
    public static final Block PALLET_RACK = work(5F, MapColor.BLUE);
    public static final Block CABLE_TRAY = work(3F, MapColor.LIGHT_GRAY);
    public static final Block FIRE_SUPPRESSION = work(4F, MapColor.RED);

    private static Block work(float hardness, MapColor color) {
        return new WorkBlock(FabricBlockSettings.create()
                .hardness(hardness).resistance(hardness * 2.0F).mapColor(color));
    }

    public static void register() {
        // 矿山采选
        reg("pr2m_rock_drill", ROCK_DRILL, 0);
        reg("pr2m_bucket_excavator", BUCKET_EXCAVATOR, 1);
        reg("pr2m_jaw_crusher", JAW_CRUSHER, 2);
        reg("pr2m_cone_crusher", CONE_CRUSHER, 3);
        reg("pr2m_vibrating_screen", VIBRATING_SCREEN, 4);
        reg("pr2m_magnetic_separator", MAGNETIC_SEPARATOR, 5);
        reg("pr2m_flotation_cell", FLOTATION_CELL, 6);
        reg("pr2m_ore_washer", ORE_WASHER, 7);
        reg("pr2m_belt_conveyor", BELT_CONVEYOR, 8);
        reg("pr2m_stack_reclaimer", STACK_RECLAIMER, 9);
        reg("pr2m_ore_silo", ORE_SILO, 10);
        reg("pr2m_dust_collector", DUST_COLLECTOR, 11);
        // 冶金轧制
        reg("pr2f_blast_furnace", BLAST_FURNACE, 12);
        reg("pr2f_hot_blast_stove", HOT_BLAST_STOVE, 13);
        reg("pr2f_basic_oxygen_furnace", BASIC_OXYGEN_FURNACE, 14);
        reg("pr2f_continuous_caster", CONTINUOUS_CASTER, 15);
        reg("pr2f_slab_reheat_furnace", SLAB_REHEAT_FURNACE, 16);
        reg("pr2f_roughing_mill", ROUGHING_MILL, 17);
        reg("pr2f_finishing_mill", FINISHING_MILL, 18);
        reg("pr2f_coil_reel", COIL_REEL, 19);
        reg("pr2f_annealing_furnace", ANNEALING_FURNACE, 20);
        reg("pr2f_quench_tank", QUENCH_TANK, 21);
        reg("pr2f_temper_furnace", TEMPER_FURNACE, 22);
        reg("pr2f_hardness_tester", HARDNESS_TESTER, 23);
        // 厂房物流
        reg("pr2p_concrete_mixer", CONCRETE_MIXER, 24);
        reg("pr2p_precast_mold", PRECAST_MOLD, 25);
        reg("pr2p_steel_column", STEEL_COLUMN, 26);
        reg("pr2p_steel_truss", STEEL_TRUSS, 27);
        reg("pr2p_overhead_crane", OVERHEAD_CRANE, 28);
        reg("pr2p_gantry_crane", GANTRY_CRANE, 29);
        reg("pr2p_forklift", FORKLIFT, 30);
        reg("pr2p_rail_loader", RAIL_LOADER, 31);
        reg("pr2p_weighbridge", WEIGHBRIDGE, 32);
        reg("pr2p_pallet_rack", PALLET_RACK, 33);
        reg("pr2p_cable_tray", CABLE_TRAY, 34);
        reg("pr2p_fire_suppression", FIRE_SUPPRESSION, 35);
    }

    private static void reg(String id, Block b, int kind) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id),
                new BlockItem(b, new Item.Settings()));
        KINDS.put(b, kind);
    }

    public static final java.util.Map<Block, Integer> KINDS = new java.util.HashMap<>();

    /** 全部 36 个方块接入市电求解器（工厂设备）。 */
    public static boolean isPr2(Block b) { return KINDS.containsKey(b); }

    /** 耗水/冷却液/工艺介质设备接流体网。 */
    public static boolean isPr2Fluid(Block b) {
        return b == ORE_WASHER || b == FLOTATION_CELL || b == DUST_COLLECTOR
                || b == QUENCH_TANK || b == BLAST_FURNACE || b == CONCRETE_MIXER
                || b == FIRE_SUPPRESSION;
    }

    /** 炉窑/轧机/热处理接热网。 */
    public static boolean isPr2Thermal(Block b) {
        return b == BLAST_FURNACE || b == HOT_BLAST_STOVE || b == BASIC_OXYGEN_FURNACE
                || b == CONTINUOUS_CASTER || b == SLAB_REHEAT_FURNACE || b == ROUGHING_MILL
                || b == FINISHING_MILL || b == ANNEALING_FURNACE || b == QUENCH_TANK
                || b == TEMPER_FURNACE || b == JAW_CRUSHER || b == CONE_CRUSHER;
    }

    public static int kindOf(Block b) { return KINDS.getOrDefault(b, -1); }

    public static final class WorkBlock extends Block implements net.minecraft.block.BlockEntityProvider {
        public WorkBlock(FabricBlockSettings settings) { super(settings); }

        @Nullable @Override
        public BlockEntity createBlockEntity(BlockPos pos, net.minecraft.block.BlockState state) {
            return new Pr2WorkBlockEntity(pos, state, Pr2Blocks.kindOf(state.getBlock()));
        }

        @Nullable @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
                net.minecraft.world.World world, net.minecraft.block.BlockState state, BlockEntityType<T> type) {
            return world.isClient ? null : (w, p, s, be) -> {
                if (be instanceof Pr2WorkBlockEntity m) m.tick(w, p);
            };
        }
    }

    private Pr2Blocks() {}
}

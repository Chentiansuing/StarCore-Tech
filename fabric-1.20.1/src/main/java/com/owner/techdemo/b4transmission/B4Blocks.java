package com.owner.techdemo.b4transmission;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.b4transmission.entity.B4MachineBlockEntity;
import com.owner.techdemo.b4transmission.entity.B4WorkBlockEntity;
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

/** 1.3 Beta 4 — 12 个机械传动设备 + 10 个机壳装饰方块（纯科技，零学习成本）。 */
public final class B4Blocks {

    // ---- 12 个传动设备（接入市电 / 流体 / 热网）----
    public static final Block DRIVE_SHAFT = new WorkBlock(
            FabricBlockSettings.create().hardness(5.5F).resistance(11F).mapColor(MapColor.GRAY));
    public static final Block GEAR_PAIR = new WorkBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.GOLD));
    public static final Block PLANETARY_GEAR = new WorkBlock(
            FabricBlockSettings.create().hardness(7F).resistance(14F).mapColor(MapColor.BROWN));
    public static final Block BELT_DRIVE = new WorkBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.BLACK));
    public static final Block CHAIN_DRIVE = new WorkBlock(
            FabricBlockSettings.create().hardness(5.5F).resistance(11F).mapColor(MapColor.GRAY));
    public static final Block CLUTCH = new WorkBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.ORANGE));
    public static final Block COUPLING = new WorkBlock(
            FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.LIGHT_GRAY));
    public static final Block FLYWHEEL = new WorkBlock(
            FabricBlockSettings.create().hardness(8F).resistance(16F).mapColor(MapColor.BLACK));
    public static final Block BEARING_BLOCK = new WorkBlock(
            FabricBlockSettings.create().hardness(5.5F).resistance(11F).mapColor(MapColor.LIGHT_GRAY));
    public static final Block STEAM_TURBINE = new WorkBlock(
            FabricBlockSettings.create().hardness(8F).resistance(16F).mapColor(MapColor.ORANGE));
    public static final Block DYNAMOMETER = new WorkBlock(
            FabricBlockSettings.create().hardness(6.5F).resistance(13F).mapColor(MapColor.CYAN));
    public static final Block CENTRIFUGAL_GOVERNOR = new WorkBlock(
            FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.RED));

    // ---- 10 个机壳装饰方块（Create 风格工业外壳，零耗电、可自由搭建产线外观）----
    public static final Block MACHINE_CASING = casing(MapColor.GRAY);
    public static final Block TRANSMISSION_CASING = casing(MapColor.LIGHT_GRAY);
    public static final Block GEAR_CASING = casing(MapColor.GOLD);
    public static final Block BRASS_CASING = casing(MapColor.GOLD);
    public static final Block DARK_STEEL_CASING = casing(MapColor.BLACK);
    public static final Block GLASS_CASING = casing(MapColor.CYAN);
    public static final Block VENT_CASING = casing(MapColor.GRAY);
    public static final Block HAZARD_CASING = casing(MapColor.YELLOW);
    public static final Block FRAME_CASING = casing(MapColor.LIGHT_GRAY);
    public static final Block RIVETED_PLATE = casing(MapColor.GRAY);

    private static Block casing(MapColor color) {
        return new Block(FabricBlockSettings.create().hardness(4F).resistance(8F).mapColor(color));
    }

    public static void register() {
        reg("b4t_drive_shaft", DRIVE_SHAFT);
        reg("b4t_gear_pair", GEAR_PAIR);
        reg("b4t_planetary_gear", PLANETARY_GEAR);
        reg("b4t_belt_drive", BELT_DRIVE);
        reg("b4t_chain_drive", CHAIN_DRIVE);
        reg("b4t_clutch", CLUTCH);
        reg("b4t_coupling", COUPLING);
        reg("b4t_flywheel", FLYWHEEL);
        reg("b4t_bearing_block", BEARING_BLOCK);
        reg("b4t_steam_turbine", STEAM_TURBINE);
        reg("b4t_dynamometer", DYNAMOMETER);
        reg("b4t_centrifugal_governor", CENTRIFUGAL_GOVERNOR);
        reg("b4c_machine_casing", MACHINE_CASING);
        reg("b4c_transmission_casing", TRANSMISSION_CASING);
        reg("b4c_gear_casing", GEAR_CASING);
        reg("b4c_brass_casing", BRASS_CASING);
        reg("b4c_dark_steel_casing", DARK_STEEL_CASING);
        reg("b4c_glass_casing", GLASS_CASING);
        reg("b4c_vent_casing", VENT_CASING);
        reg("b4c_hazard_casing", HAZARD_CASING);
        reg("b4c_frame_casing", FRAME_CASING);
        reg("b4c_riveted_plate", RIVETED_PLATE);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(block, new Item.Settings()));
    }

    /** 12 个传动设备全部接入市电求解器。 */
    public static boolean isB4(Block b) {
        return b == DRIVE_SHAFT || b == GEAR_PAIR || b == PLANETARY_GEAR || b == BELT_DRIVE
                || b == CHAIN_DRIVE || b == CLUTCH || b == COUPLING || b == FLYWHEEL
                || b == BEARING_BLOCK || b == STEAM_TURBINE || b == DYNAMOMETER || b == CENTRIFUGAL_GOVERNOR;
    }

    /** 接入 220b 流体网（蒸汽轮机冷凝水 / 轴承润滑油）。 */
    public static boolean isB4Fluid(Block b) {
        return b == STEAM_TURBINE || b == BEARING_BLOCK;
    }

    /** 接入 301a 热网（蒸汽轮机抽热、轴承与离合器排热、测功机吸收热量）。 */
    public static boolean isB4Thermal(Block b) {
        return b == STEAM_TURBINE || b == BEARING_BLOCK || b == CLUTCH || b == DYNAMOMETER
                || b == GEAR_PAIR || b == PLANETARY_GEAR;
    }

    public static int workKind(Block b) {
        if (b == GEAR_PAIR) return B4Transmission.GEAR;
        if (b == PLANETARY_GEAR) return B4Transmission.PLANETARY;
        if (b == BELT_DRIVE) return B4Transmission.BELT;
        if (b == CHAIN_DRIVE) return B4Transmission.CHAIN;
        if (b == CLUTCH) return B4Transmission.CLUTCH;
        if (b == COUPLING) return B4Transmission.COUPLING;
        if (b == FLYWHEEL) return B4Transmission.FLYWHEEL;
        if (b == BEARING_BLOCK) return B4Transmission.BEARING;
        if (b == STEAM_TURBINE) return B4Transmission.TURBINE;
        if (b == DYNAMOMETER) return B4Transmission.DYNO;
        if (b == CENTRIFUGAL_GOVERNOR) return B4Transmission.GOVERNOR;
        return B4Transmission.SHAFT;
    }

    private abstract static class SignalBlock<T extends B4MachineBlockEntity> extends MachineBlock<T> {
        SignalBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return world.getBlockEntity(pos) instanceof B4MachineBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction d) {
            return getWeakRedstonePower(state, world, pos, d);
        }
    }

    public static final class WorkBlock extends SignalBlock<B4WorkBlockEntity> {
        public WorkBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) {
            return new B4WorkBlockEntity(p, st, workKind(st.getBlock()));
        }
        @Override protected BlockEntityType<B4WorkBlockEntity> getBlockEntityType() { return B4BlockEntities.WORK; }
        @Nullable @Override protected BlockEntityTicker<B4WorkBlockEntity> getServerTicker() { return B4WorkBlockEntity::tick; }
    }

    private B4Blocks() {}
}

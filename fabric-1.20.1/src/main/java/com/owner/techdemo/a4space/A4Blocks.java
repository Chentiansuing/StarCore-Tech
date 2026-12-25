package com.owner.techdemo.a4space;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.a4space.entity.A4WorkBlockEntity;
import com.owner.techdemo.a4space.entity.CryoCoolerBlockEntity;
import com.owner.techdemo.a4space.entity.LaunchPadBlockEntity;
import com.owner.techdemo.a4space.entity.MissionConsoleBlockEntity;
import com.owner.techdemo.a4space.entity.PropellantTankBlockEntity;
import com.owner.techdemo.a4space.entity.SatelliteTrackerBlockEntity;
import com.owner.techdemo.a4space.entity.SolarArrayBlockEntity;
import com.owner.techdemo.a4space.entity.TelemetryDishBlockEntity;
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

/** 1.3 Alpha 4 — 发射台/推进剂/深冷/总装/测控/能源/轨道载荷（12 方块）。 */
public final class A4Blocks {

    public static final Block LAUNCH_PAD = new LaunchPadBlock(FabricBlockSettings.create().hardness(8F).resistance(20F).mapColor(MapColor.GRAY));
    public static final Block PROPELLANT_TANK = new PropellantTankBlock(FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.WHITE));
    public static final Block CRYO_COOLER = new CryoCoolerBlock(FabricBlockSettings.create().hardness(5F).resistance(10F).mapColor(MapColor.LIGHT_BLUE));
    public static final Block ROCKET_ASSEMBLER = new WorkBlock(FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.ORANGE));
    public static final Block TELEMETRY_DISH = new TelemetryDishBlock(FabricBlockSettings.create().hardness(4F).resistance(8F).mapColor(MapColor.CYAN));
    public static final Block MISSION_CONSOLE = new MissionConsoleBlock(FabricBlockSettings.create().hardness(4F).resistance(8F).mapColor(MapColor.GOLD));
    public static final Block SOLAR_ARRAY = new SolarArrayBlock(FabricBlockSettings.create().hardness(3F).resistance(6F).mapColor(MapColor.BLUE));
    public static final Block ORBIT_RELAY = new WorkBlock(FabricBlockSettings.create().hardness(3F).resistance(6F).mapColor(MapColor.PURPLE));
    public static final Block EARTH_OBSERVER = new WorkBlock(FabricBlockSettings.create().hardness(3F).resistance(6F).mapColor(MapColor.LIME));
    public static final Block MICROGRAVITY_LAB = new WorkBlock(FabricBlockSettings.create().hardness(3F).resistance(6F).mapColor(MapColor.MAGENTA));
    public static final Block ORBIT_TETHER = new WorkBlock(FabricBlockSettings.create().hardness(6F).resistance(12F).mapColor(MapColor.GRAY));
    public static final Block SATELLITE_TRACKER = new SatelliteTrackerBlock(FabricBlockSettings.create().hardness(2F).resistance(4F).mapColor(MapColor.CYAN));

    public static void register() {
        reg("a4s_launch_pad", LAUNCH_PAD);
        reg("a4s_propellant_tank", PROPELLANT_TANK);
        reg("a4s_cryo_cooler", CRYO_COOLER);
        reg("a4s_rocket_assembler", ROCKET_ASSEMBLER);
        reg("a4s_telemetry_dish", TELEMETRY_DISH);
        reg("a4s_mission_console", MISSION_CONSOLE);
        reg("a4s_solar_array", SOLAR_ARRAY);
        reg("a4s_orbit_relay", ORBIT_RELAY);
        reg("a4s_earth_observer", EARTH_OBSERVER);
        reg("a4s_microgravity_lab", MICROGRAVITY_LAB);
        reg("a4s_orbit_tether", ORBIT_TETHER);
        reg("a4s_satellite_tracker", SATELLITE_TRACKER);
    }

    private static void reg(String id, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), block);
        Registry.register(Registries.ITEM, TechDemo.id(id), new BlockItem(block, new Item.Settings()));
    }

    public static boolean isA4(Block b) {
        return b instanceof LaunchPadBlock || b instanceof PropellantTankBlock || b instanceof CryoCoolerBlock
                || b instanceof WorkBlock || b instanceof TelemetryDishBlock || b instanceof MissionConsoleBlock
                || b instanceof SolarArrayBlock || b instanceof SatelliteTrackerBlock;
    }

    public static int workKind(Block b) {
        if (b == ORBIT_RELAY) return A4WorkBlockEntity.RELAY;
        if (b == EARTH_OBSERVER) return A4WorkBlockEntity.OBSERVER;
        if (b == MICROGRAVITY_LAB) return A4WorkBlockEntity.LAB;
        if (b == ORBIT_TETHER) return A4WorkBlockEntity.TETHER;
        return A4WorkBlockEntity.ASSEMBLER;
    }

    public static final class LaunchPadBlock extends MachineBlock<LaunchPadBlockEntity> {
        public LaunchPadBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
            return world.getBlockEntity(pos) instanceof LaunchPadBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
            return getWeakRedstonePower(state, world, pos, direction);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new LaunchPadBlockEntity(p, st); }
        @Override protected BlockEntityType<LaunchPadBlockEntity> getBlockEntityType() { return A4BlockEntities.LAUNCH_PAD; }
        @Nullable @Override protected BlockEntityTicker<LaunchPadBlockEntity> getServerTicker() { return LaunchPadBlockEntity::tick; }
    }

    public static final class PropellantTankBlock extends MachineBlock<PropellantTankBlockEntity> {
        public PropellantTankBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
            return world.getBlockEntity(pos) instanceof PropellantTankBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
            return getWeakRedstonePower(state, world, pos, direction);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new PropellantTankBlockEntity(p, st); }
        @Override protected BlockEntityType<PropellantTankBlockEntity> getBlockEntityType() { return A4BlockEntities.PROPELLANT_TANK; }
        @Nullable @Override protected BlockEntityTicker<PropellantTankBlockEntity> getServerTicker() { return PropellantTankBlockEntity::tick; }
    }

    public static final class CryoCoolerBlock extends MachineBlock<CryoCoolerBlockEntity> {
        public CryoCoolerBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
            return world.getBlockEntity(pos) instanceof CryoCoolerBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
            return getWeakRedstonePower(state, world, pos, direction);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new CryoCoolerBlockEntity(p, st); }
        @Override protected BlockEntityType<CryoCoolerBlockEntity> getBlockEntityType() { return A4BlockEntities.CRYO_COOLER; }
        @Nullable @Override protected BlockEntityTicker<CryoCoolerBlockEntity> getServerTicker() { return CryoCoolerBlockEntity::tick; }
    }

    public static final class WorkBlock extends MachineBlock<A4WorkBlockEntity> {
        public WorkBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
            return world.getBlockEntity(pos) instanceof A4WorkBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
            return getWeakRedstonePower(state, world, pos, direction);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) {
            return new A4WorkBlockEntity(p, st, workKind(st.getBlock()));
        }
        @Override protected BlockEntityType<A4WorkBlockEntity> getBlockEntityType() { return A4BlockEntities.WORK; }
        @Nullable @Override protected BlockEntityTicker<A4WorkBlockEntity> getServerTicker() { return A4WorkBlockEntity::tick; }
    }

    public static final class TelemetryDishBlock extends MachineBlock<TelemetryDishBlockEntity> {
        public TelemetryDishBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
            return world.getBlockEntity(pos) instanceof TelemetryDishBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
            return getWeakRedstonePower(state, world, pos, direction);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new TelemetryDishBlockEntity(p, st); }
        @Override protected BlockEntityType<TelemetryDishBlockEntity> getBlockEntityType() { return A4BlockEntities.TELEMETRY_DISH; }
        @Nullable @Override protected BlockEntityTicker<TelemetryDishBlockEntity> getServerTicker() { return TelemetryDishBlockEntity::tick; }
    }

    public static final class MissionConsoleBlock extends MachineBlock<MissionConsoleBlockEntity> {
        public MissionConsoleBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
            return world.getBlockEntity(pos) instanceof MissionConsoleBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
            return getWeakRedstonePower(state, world, pos, direction);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new MissionConsoleBlockEntity(p, st); }
        @Override protected BlockEntityType<MissionConsoleBlockEntity> getBlockEntityType() { return A4BlockEntities.MISSION_CONSOLE; }
        @Nullable @Override protected BlockEntityTicker<MissionConsoleBlockEntity> getServerTicker() { return MissionConsoleBlockEntity::tick; }
    }

    public static final class SolarArrayBlock extends MachineBlock<SolarArrayBlockEntity> {
        public SolarArrayBlock(FabricBlockSettings s) { super(s); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new SolarArrayBlockEntity(p, st); }
        @Override protected BlockEntityType<SolarArrayBlockEntity> getBlockEntityType() { return A4BlockEntities.SOLAR_ARRAY; }
        @Nullable @Override protected BlockEntityTicker<SolarArrayBlockEntity> getServerTicker() { return SolarArrayBlockEntity::tick; }
    }

    public static final class SatelliteTrackerBlock extends MachineBlock<SatelliteTrackerBlockEntity> {
        public SatelliteTrackerBlock(FabricBlockSettings s) { super(s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
            return world.getBlockEntity(pos) instanceof SatelliteTrackerBlockEntity be ? be.signal() : 0;
        }
        @Override public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
            return getWeakRedstonePower(state, world, pos, direction);
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) { return new SatelliteTrackerBlockEntity(p, st); }
        @Override protected BlockEntityType<SatelliteTrackerBlockEntity> getBlockEntityType() { return A4BlockEntities.SATELLITE_TRACKER; }
        @Nullable @Override protected BlockEntityTicker<SatelliteTrackerBlockEntity> getServerTicker() { return SatelliteTrackerBlockEntity::tick; }
    }

    private A4Blocks() {}
}

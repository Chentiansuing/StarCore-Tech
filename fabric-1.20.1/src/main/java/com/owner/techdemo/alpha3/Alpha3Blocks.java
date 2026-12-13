package com.owner.techdemo.alpha3;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha3.entity.*;
import com.owner.techdemo.block.MachineBlock;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/** Alpha 3 方块 —— 组合机械 + 自动轨道 + 大量功能方块（量大管饱） */
public final class Alpha3Blocks {

    public static final Map<String, Block> MACHINE_BLOCKS = new LinkedHashMap<>();
    public static final Map<String, Block> UTILITY_BLOCKS = new LinkedHashMap<>();

    private static final String[] MACHINE_KINDS = {
            "auto_workbench","combo_furnace","pulverizer","compressor","assembler","smelter",
            "crafter","recycler","presser","cutter","mixer","separator"
    };
    private static final String[] UTILITY_KINDS = {"trash","collector","magnet","timer","counter"};

    static {
        for (String k : MACHINE_KINDS) MACHINE_BLOCKS.put(k, new ComboMachine(k));
        for (String k : UTILITY_KINDS) UTILITY_BLOCKS.put(k, new Utility(k));
    }

    public static final Block AUTO_WORKBENCH = MACHINE_BLOCKS.get("auto_workbench");
    public static final Block AUTO_FURNACE = MACHINE_BLOCKS.get("combo_furnace");
    public static final Block PULVERIZER = MACHINE_BLOCKS.get("pulverizer");
    public static final Block TRASH = UTILITY_BLOCKS.get("trash");
    public static final Block COLLECTOR = UTILITY_BLOCKS.get("collector");
    public static final Block MAGNET = UTILITY_BLOCKS.get("magnet");

    // 自动轨道系列
    public static final Block POWERED_RAIL = new PoweredRail();
    public static final Block DETECTOR_RAIL = new DetectorRail();
    public static final Block BOOSTER_RAIL = new BoosterRail();
    public static final Block CART_LOADER = new CartRail("loader");
    public static final Block CART_UNLOADER = new CartRail("unloader");

    // 大量功能方块（数据表驱动）
    public static final Block ALLOY_FURNACE = simple(5F, MapColor.ORANGE);
    public static final Block QUARRY = simple(6F, MapColor.STONE_GRAY);
    public static final Block PLANTER = simple(2F, MapColor.GREEN);
    public static final Block HARVESTER = simple(2F, MapColor.YELLOW);
    public static final Block WATER_PUMP = simple(3F, MapColor.BLUE);
    public static final Block LIQUID_TANK = simple(3F, MapColor.LIGHT_BLUE);
    public static final Block SILO = simple(4F, MapColor.BROWN);
    public static final Block REDSTONE_CLOCK = new RedstoneClock();
    public static final Block INDUSTRIAL_LIGHT = new Block(FabricBlockSettings.create().hardness(0.5F).luminance(15).mapColor(MapColor.YELLOW));
    public static final Block REINFORCED_GLASS = simple(3F, MapColor.LIGHT_BLUE);
    public static final Block MACHINE_CASING = simple(5F, MapColor.GRAY);
    public static final Block COPPER_BLOCK = simple(4F, MapColor.ORANGE);
    public static final Block STEEL_BLOCK = simple(6F, MapColor.IRON_GRAY);
    public static final Block RUBBER_BLOCK = simple(2F, MapColor.BLACK);
    public static final Block CIRCUIT_BOARD = simple(2F, MapColor.GREEN);
    public static final Block GEARBOX = simple(5F, MapColor.IRON_GRAY);
    public static final Block BEARING = simple(4F, MapColor.GRAY);
    public static final Block FLYWHEEL = simple(5F, MapColor.IRON_GRAY);
    public static final Block CLUTCH = simple(4F, MapColor.GRAY);
    public static final Block PISTON_HEAD = simple(5F, MapColor.LIGHT_GRAY);
    public static final Block DRILL_BIT = simple(6F, MapColor.IRON_GRAY);
    public static final Block SAW_BLADE = simple(5F, MapColor.LIGHT_GRAY);
    public static final Block CRUSHER_JAW = simple(6F, MapColor.STONE_GRAY);
    public static final Block HEAT_EXCHANGER = simple(4F, MapColor.RED);
    public static final Block COOLING_FIN = simple(3F, MapColor.CYAN);
    public static final Block PRESSURE_GAUGE = simple(2F, MapColor.WHITE);
    public static final Block VALVE_WHEEL = simple(3F, MapColor.RED);
    public static final Block FILTER_MESH = simple(2F, MapColor.GRAY);
    public static final Block INTAKE_FAN = simple(2F, MapColor.LIGHT_BLUE);
    public static final Block EXHAUST_PIPE = simple(3F, MapColor.GRAY);
    public static final Block LUBRICANT_TANK = simple(2F, MapColor.BROWN);
    public static final Block REDSTONE_BATTERY = simple(2F, MapColor.RED);
    public static final Block SOLENOID = simple(3F, MapColor.BLUE);
    public static final Block CAPACITOR = simple(2F, MapColor.CYAN);
    public static final Block TRANSFORMER = simple(4F, MapColor.ORANGE);
    public static final Block BREAKER = simple(4F, MapColor.BLACK);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        for (Map.Entry<String,Block> e : MACHINE_BLOCKS.entrySet()) reg(e.getKey(), e.getValue());
        for (Map.Entry<String,Block> e : UTILITY_BLOCKS.entrySet()) reg(e.getKey(), e.getValue());
        reg("powered_rail", POWERED_RAIL); reg("detector_rail", DETECTOR_RAIL); reg("booster_rail", BOOSTER_RAIL);
        reg("cart_loader", CART_LOADER); reg("cart_unloader", CART_UNLOADER);
        reg("alloy_furnace", ALLOY_FURNACE); reg("quarry", QUARRY); reg("planter", PLANTER);
        reg("harvester", HARVESTER); reg("water_pump", WATER_PUMP); reg("liquid_tank", LIQUID_TANK);
        reg("silo", SILO); reg("redstone_clock", REDSTONE_CLOCK); reg("industrial_light", INDUSTRIAL_LIGHT);
        reg("reinforced_glass", REINFORCED_GLASS); reg("machine_casing", MACHINE_CASING);
        reg("copper_block", COPPER_BLOCK); reg("steel_block", STEEL_BLOCK); reg("rubber_block", RUBBER_BLOCK);
        reg("circuit_board", CIRCUIT_BOARD); reg("gearbox", GEARBOX); reg("bearing", BEARING);
        reg("flywheel", FLYWHEEL); reg("clutch", CLUTCH); reg("piston_head", PISTON_HEAD);
        reg("drill_bit", DRILL_BIT); reg("saw_blade", SAW_BLADE); reg("crusher_jaw", CRUSHER_JAW);
        reg("heat_exchanger", HEAT_EXCHANGER); reg("cooling_fin", COOLING_FIN);
        reg("pressure_gauge", PRESSURE_GAUGE); reg("valve_wheel", VALVE_WHEEL);
        reg("filter_mesh", FILTER_MESH); reg("intake_fan", INTAKE_FAN); reg("exhaust_pipe", EXHAUST_PIPE);
        reg("lubricant_tank", LUBRICANT_TANK); reg("redstone_battery", REDSTONE_BATTERY);
        reg("solenoid", SOLENOID); reg("capacitor", CAPACITOR); reg("transformer", TRANSFORMER); reg("breaker", BREAKER);
    }

    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    /** 组合机械方块（延迟查表避免静态循环依赖） */
    public static final class ComboMachine extends MachineBlock<ComboMachineBlockEntity> {
        private final String kind;
        public ComboMachine(String kind) {
            super(FabricBlockSettings.create().hardness(4F).luminance(4).mapColor(MapColor.STONE_GRAY));
            this.kind = kind;
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) {
            BlockEntityType<ComboMachineBlockEntity> type = Alpha3BlockEntities.MACHINE_TYPE_MAP.get(kind);
            return type == null ? null : new ComboMachineBlockEntity(p, s, kind, type);
        }
        @Override protected BlockEntityType<ComboMachineBlockEntity> getBlockEntityType() {
            return Alpha3BlockEntities.MACHINE_TYPE_MAP.get(kind);
        }
        @Nullable @Override protected BlockEntityTicker<ComboMachineBlockEntity> getServerTicker() { return ComboMachineBlockEntity::tick; }
    }

    /** 工具方块（延迟查表） */
    public static final class Utility extends MachineBlock<UtilityBlockEntity> {
        private final String kind;
        public Utility(String kind) {
            super(FabricBlockSettings.create().hardness(2F).mapColor(MapColor.GRAY));
            this.kind = kind;
        }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) {
            BlockEntityType<UtilityBlockEntity> type = Alpha3BlockEntities.UTILITY_TYPE_MAP.get(kind);
            return type == null ? null : new UtilityBlockEntity(p,s,kind,type);
        }
        @Override protected BlockEntityType<UtilityBlockEntity> getBlockEntityType() {
            return Alpha3BlockEntities.UTILITY_TYPE_MAP.get(kind);
        }
        @Nullable @Override protected BlockEntityTicker<UtilityBlockEntity> getServerTicker() { return UtilityBlockEntity::tick; }
    }

    /** 动力轨道 - ticker 推动矿车 */
    public static final class PoweredRail extends Block implements BlockEntityProvider {
        public PoweredRail() { super(FabricBlockSettings.create().hardness(1F)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RailBE(p,s); }
        @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World w, BlockState s, BlockEntityType<T> t) {
            return w.isClient ? null : (w1,p,s1,be) -> RailLogic.poweredTick(w1,p,0.2);
        }
    }
    public static final class BoosterRail extends Block implements BlockEntityProvider {
        public BoosterRail() { super(FabricBlockSettings.create().hardness(1F)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RailBE(p,s); }
        @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World w, BlockState s, BlockEntityType<T> t) {
            return w.isClient ? null : (w1,p,s1,be) -> RailLogic.poweredTick(w1,p,0.5);
        }
    }
    public static final class DetectorRail extends Block implements BlockEntityProvider {
        public DetectorRail() { super(FabricBlockSettings.create().hardness(1F)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RailBE(p,s); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getStrongRedstonePower(BlockState s, net.minecraft.world.BlockView w, BlockPos p, net.minecraft.util.math.Direction d) {
            return w instanceof World world ? RailLogic.detectPower(world, p) : 0;
        }
        @Override public int getWeakRedstonePower(BlockState s, net.minecraft.world.BlockView w, BlockPos p, net.minecraft.util.math.Direction d) {
            return getStrongRedstonePower(s,w,p,d);
        }
    }
    public static final class CartRail extends Block implements BlockEntityProvider {
        private final String mode;
        public CartRail(String mode) { super(FabricBlockSettings.create().hardness(2F)); this.mode = mode; }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new RailBE(p,s); }
        @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World w, BlockState s, BlockEntityType<T> t) {
            return w.isClient ? null : (w1,p,s1,be) -> {
                if (mode.equals("loader")) RailLogic.loaderTick(w1,p); else RailLogic.unloaderTick(w1,p);
            };
        }
    }

    public static final class RailBE extends BlockEntity {
        public RailBE(BlockPos p, BlockState s) { super(Alpha3BlockEntities.RAIL, p, s); }
    }

    /** 红石时钟 - 周期输出红石 */
    public static final class RedstoneClock extends Block {
        public RedstoneClock() { super(FabricBlockSettings.create().hardness(1F)); }
        @Override public boolean emitsRedstonePower(BlockState state) { return true; }
        @Override public int getStrongRedstonePower(BlockState s, net.minecraft.world.BlockView w, BlockPos p, net.minecraft.util.math.Direction d) {
            return (p.getX()+p.getY()+p.getZ() + (w instanceof World world ? (int)(world.getTime()/20) : 0)) % 2 == 0 ? 15 : 0;
        }
    }
}

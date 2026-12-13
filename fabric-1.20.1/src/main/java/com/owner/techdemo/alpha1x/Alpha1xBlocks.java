package com.owner.techdemo.alpha1x;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.alpha1x.entity.*;
import com.owner.techdemo.block.MachineBlock;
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
 * 1.1 Alpha 1 方块 - 智慧农业 + 机器人。
 * 注意：所有 MachineBlock 子类只存 kind 字符串，构造器绝不读 BlockEntities 静态字段
 * （三次启动崩溃的教训：延迟查表，单向依赖）。
 */
public final class Alpha1xBlocks {

    // 功能方块（构造器不碰 BE）
    public static final Block SMART_FARM = new SmartFarmBlock();
    public static final Block AI_CORE = new AiCoreBlock();
    public static final Block DRONE_PAD = new DronePadBlock();

    // 农业系列
    public static final Block HYDROPONICS_BED = simple(2F, MapColor.GREEN);
    public static final Block IRRIGATION_SPRINKLER = simple(2F, MapColor.BLUE);
    public static final Block GREENHOUSE_GLASS = new Block(FabricBlockSettings.create().hardness(0.5F).luminance(2).mapColor(MapColor.CYAN));
    public static final Block COMPOST_TUMBLER = simple(3F, MapColor.BROWN);
    public static final Block BIOGAS_GENERATOR = simple(5F, MapColor.LIME);
    public static final Block MUSHROOM_FARM = simple(2F, MapColor.PURPLE);
    public static final Block APIARY = simple(4F, MapColor.YELLOW);
    public static final Block SEED_ANALYZER = simple(3F, MapColor.GREEN);
    public static final Block CROP_SCANNER = simple(3F, MapColor.CYAN);
    public static final Block FERTILIZER_MIXER = simple(4F, MapColor.BROWN);
    public static final Block AUTO_PLANTER = simple(4F, MapColor.GREEN);
    public static final Block HARVESTER_MK2 = simple(5F, MapColor.GOLD);

    // 机器人系列
    public static final Block ROBOT_PLATFORM = simple(5F, MapColor.IRON_GRAY);
    public static final Block ROBOT_ARM_MK3 = simple(6F, MapColor.LIGHT_BLUE);
    public static final Block ROBOT_CHARGER = simple(4F, MapColor.YELLOW);
    public static final Block ROBOT_PROGRAMMER = simple(5F, MapColor.PURPLE);
    public static final Block SENSOR_ARRAY = simple(3F, MapColor.CYAN);
    public static final Block SERVO_MOTOR = simple(4F, MapColor.IRON_GRAY);
    public static final Block HYDRAULIC_PISTON = simple(5F, MapColor.GRAY);
    public static final Block AI_SERVER = simple(6F, MapColor.BLUE);
    public static final Block DRONE_LAUNCHER = simple(5F, MapColor.LIGHT_BLUE);
    public static final Block ROBOT_STORAGE = simple(4F, MapColor.STONE_GRAY);
    public static final Block SIGNAL_TOWER = simple(5F, MapColor.RED);
    public static final Block MAINTENANCE_BAY = simple(6F, MapColor.IRON_GRAY);

    private static Block simple(float h, MapColor c) {
        return new Block(FabricBlockSettings.create().hardness(h).resistance(h*2).mapColor(c));
    }

    public static void register() {
        reg("smart_farm", SMART_FARM); reg("ai_core", AI_CORE); reg("drone_pad", DRONE_PAD);
        reg("hydroponics_bed", HYDROPONICS_BED); reg("irrigation_sprinkler", IRRIGATION_SPRINKLER);
        reg("greenhouse_glass", GREENHOUSE_GLASS); reg("compost_tumbler", COMPOST_TUMBLER);
        reg("biogas_generator", BIOGAS_GENERATOR); reg("mushroom_farm", MUSHROOM_FARM);
        reg("apiary", APIARY); reg("seed_analyzer", SEED_ANALYZER); reg("crop_scanner", CROP_SCANNER);
        reg("fertilizer_mixer", FERTILIZER_MIXER); reg("auto_planter", AUTO_PLANTER); reg("harvester_mk2", HARVESTER_MK2);
        reg("robot_platform", ROBOT_PLATFORM); reg("robot_arm_mk3", ROBOT_ARM_MK3);
        reg("robot_charger", ROBOT_CHARGER); reg("robot_programmer", ROBOT_PROGRAMMER);
        reg("sensor_array", SENSOR_ARRAY); reg("servo_motor", SERVO_MOTOR);
        reg("hydraulic_piston", HYDRAULIC_PISTON); reg("ai_server", AI_SERVER);
        reg("drone_launcher", DRONE_LAUNCHER); reg("robot_storage", ROBOT_STORAGE);
        reg("signal_tower", SIGNAL_TOWER); reg("maintenance_bay", MAINTENANCE_BAY);
    }

    private static void reg(String id, Block b) {
        Registry.register(Registries.BLOCK, TechDemo.id(id), b);
        Registry.register(Registries.ITEM, TechDemo.id(id), new net.minecraft.item.BlockItem(b, new net.minecraft.item.Item.Settings()));
    }

    // 功能方块：getBlockEntityType() 在方法内延迟读 BE（运行时调用，安全；构造器不读）
    public static final class SmartFarmBlock extends MachineBlock<SmartFarmBlockEntity> {
        public SmartFarmBlock() { super(FabricBlockSettings.create().hardness(5F).luminance(8).mapColor(MapColor.GREEN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new SmartFarmBlockEntity(p,s); }
        @Override protected BlockEntityType<SmartFarmBlockEntity> getBlockEntityType() { return Alpha1xBlockEntities.SMART_FARM; }
        @Nullable @Override protected BlockEntityTicker<SmartFarmBlockEntity> getServerTicker() { return SmartFarmBlockEntity::tick; }
    }
    public static final class AiCoreBlock extends MachineBlock<AiCoreBlockEntity> {
        public AiCoreBlock() { super(FabricBlockSettings.create().hardness(6F).luminance(12).mapColor(MapColor.CYAN)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new AiCoreBlockEntity(p,s); }
        @Override protected BlockEntityType<AiCoreBlockEntity> getBlockEntityType() { return Alpha1xBlockEntities.AI_CORE; }
        @Nullable @Override protected BlockEntityTicker<AiCoreBlockEntity> getServerTicker() { return AiCoreBlockEntity::tick; }
    }
    public static final class DronePadBlock extends MachineBlock<DronePadBlockEntity> {
        public DronePadBlock() { super(FabricBlockSettings.create().hardness(5F).luminance(6).mapColor(MapColor.LIGHT_BLUE)); }
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return new DronePadBlockEntity(p,s); }
        @Override protected BlockEntityType<DronePadBlockEntity> getBlockEntityType() { return Alpha1xBlockEntities.DRONE_PAD; }
        @Nullable @Override protected BlockEntityTicker<DronePadBlockEntity> getServerTicker() { return DronePadBlockEntity::tick; }
    }
}

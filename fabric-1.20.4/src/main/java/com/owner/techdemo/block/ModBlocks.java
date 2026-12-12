package com.owner.techdemo.block;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.storage.StorageTier;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * Demo 3 全部方块注册。
 * 10 个新方块：高级漏斗、风扇、传送带、纸壳、初级电脑机箱、
 * 车轮、超级马达、共享箱、传送器、机轴。
 */
public final class ModBlocks {

    // 功能性方块（部分带 BlockEntity）
    public static final Block ADVANCED_HOPPER = new AdvancedHopperBlock();
    public static final Block FAN = new FanBlock();
    public static final Block CONVEYOR = new ConveyorBlock();
    public static final Block SHARED_CHEST = new SharedChestBlock();
    public static final Block TELEPORTER = new TeleporterBlock();

    // 特性 / 材质方块
    public static final Block CARDBOARD = simple(3.0F, MapColor.PALE_YELLOW);
    public static final Block PC_CASE = simple(4.0F, MapColor.GRAY);
    public static final Block WHEEL = simple(2.5F, MapColor.BLACK);
    public static final Block SUPER_MOTOR = simple(5.0F, MapColor.ORANGE);
    public static final Block AXLE = simple(5.0F, MapColor.IRON_GRAY);

    // Demo 4: 存储大扩充 + 功能机器
    public static final Block LARGE_CHEST = new LargeChestBlock();
    public static final Block BATTERY_BASIC = new BatteryBlock(StorageTier.BASIC);
    public static final Block BATTERY_ADVANCED = new BatteryBlock(StorageTier.ADVANCED);
    public static final Block BATTERY_ULTIMATE = new BatteryBlock(StorageTier.ULTIMATE);
    public static final Block FLUID_TANK = new FluidTankBlock();
    public static final Block AUTO_FURNACE = new AutoFurnaceBlock();

    private static Block simple(float hardness, MapColor color) {
        return new Block(FabricBlockSettings.create().hardness(hardness).resistance(hardness * 2).mapColor(color));
    }

    public static void register() {
        register("advanced_hopper", ADVANCED_HOPPER);
        register("fan", FAN);
        register("conveyor", CONVEYOR);
        register("shared_chest", SHARED_CHEST);
        register("teleporter", TELEPORTER);
        register("cardboard", CARDBOARD);
        register("pc_case", PC_CASE);
        register("wheel", WHEEL);
        register("super_motor", SUPER_MOTOR);
        register("axle", AXLE);
        // Demo 4
        register("large_chest", LARGE_CHEST);
        register("battery_basic", BATTERY_BASIC);
        register("battery_advanced", BATTERY_ADVANCED);
        register("battery_ultimate", BATTERY_ULTIMATE);
        register("fluid_tank", FLUID_TANK);
        register("auto_furnace", AUTO_FURNACE);
    }

    private static void register(String path, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(path), block);
        Registry.register(Registries.ITEM, TechDemo.id(path),
                new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private ModBlocks() {
    }
}

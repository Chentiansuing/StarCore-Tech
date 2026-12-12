package com.owner.techdemo.block;

import com.owner.techdemo.TechDemo;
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
    }

    private static void register(String path, Block block) {
        Registry.register(Registries.BLOCK, TechDemo.id(path), block);
        Registry.register(Registries.ITEM, TechDemo.id(path),
                new net.minecraft.item.BlockItem(block, new net.minecraft.item.Item.Settings()));
    }

    private ModBlocks() {
    }
}

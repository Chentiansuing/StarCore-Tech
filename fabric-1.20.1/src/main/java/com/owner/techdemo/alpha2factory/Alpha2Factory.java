package com.owner.techdemo.alpha2factory;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.Map;

/**
 * 1.3 Alpha 2 — 四网联调与工厂总控常量 / 显示工具。
 *
 * <p>把 58z/113a 市电、177a 经济、220b 流体、301a 热工四个独立求解器
 * 通过统一的工厂域与库存/订单账本串成完整闭环：
 * 市电 → 热工/流体产线 → 出货仓 → 动态行情 → 生产调度 → 市电配额。
 */
public final class Alpha2Factory {

    public static final String STOCK_KEY = "starcoretech_alpha2factory_stock";
    public static final int TICK_INTERVAL = 20;
    public static final int MAX_DOMAIN_NODES = 128;

    /** 热网安全上限（°C）；超过即安全联锁切断全部优先继电器。 */
    public static final double SAFE_TEMP_C = 1450.0;
    /** 流体安全上限（kPa）；超过即安全联锁。 */
    public static final double SAFE_PRESSURE_KPA = 350.0;
    /** 市电欠压阈值（V）。 */
    public static final double MIN_BUS_VOLTAGE = 176.0;

    private static final Map<String, String> NAMES = Map.ofEntries(
            Map.entry("minecraft:coal", "煤炭"),
            Map.entry("minecraft:copper_ingot", "铜锭"),
            Map.entry("minecraft:iron_ingot", "铁锭"),
            Map.entry("minecraft:redstone", "红石粉"),
            Map.entry("minecraft:gold_ingot", "金锭"),
            Map.entry("minecraft:wheat", "小麦"),
            Map.entry("minecraft:diamond", "钻石"),
            Map.entry("starcoretech:p58z_coil", "市电线圈"),
            Map.entry("starcoretech:m113a_motor", "工业电动机"),
            Map.entry("starcoretech:t301a_steel_ingot", "淬火钢锭"),
            Map.entry("starcoretech:t301a_alloy_plate", "热工合金板"),
            Map.entry("starcoretech:t301a_polymer", "聚合物颗粒"),
            Map.entry("starcoretech:a2f_chip", "总控芯片"),
            Map.entry("starcoretech:a2f_bus_module", "总线模块"),
            Map.entry("starcoretech:a2f_contract", "电子合同")
    );

    public static String display(String itemId) {
        if (itemId == null || itemId.isEmpty()) return "空";
        String n = NAMES.get(itemId);
        if (n != null) return n;
        Identifier id = Identifier.tryParse(itemId);
        Item item = id == null ? null : Registries.ITEM.getOrEmpty(id).orElse(null);
        return item != null ? item.getName().getString() : itemId;
    }

    public static String display(ItemStack stack) {
        return stack.isEmpty() ? "空" : display(Registries.ITEM.getId(stack.getItem()).toString()) + "×" + stack.getCount();
    }

    public static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    public static String fmt(double v) { return String.format("%.1f", v); }

    private Alpha2Factory() {}
}

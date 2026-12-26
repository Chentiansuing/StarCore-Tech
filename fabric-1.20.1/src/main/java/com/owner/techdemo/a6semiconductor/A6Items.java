package com.owner.techdemo.a6semiconductor;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Alpha 6 — 晶圆、掩模、光刻胶、裸片与逻辑芯片（8 种物品）。 */
public final class A6Items {

    public static final Item SILICON_WAFER = new Item(new Item.Settings());
    public static final Item PHOTORESIST = new Item(new Item.Settings());
    public static final Item EUV_MASK = new Item(new Item.Settings());
    public static final Item PROCESSED_WAFER = new Item(new Item.Settings());
    public static final Item DIE_GOOD = new Item(new Item.Settings());
    public static final Item LOGIC_CHIP = new Item(new Item.Settings());
    public static final Item ULPA_FILTER = new Item(new Item.Settings());
    public static final Item THERMAL_INTERFACE = new Item(new Item.Settings());

    public static void register() {
        reg("a6s_silicon_wafer", SILICON_WAFER);
        reg("a6s_photoresist", PHOTORESIST);
        reg("a6s_euv_mask", EUV_MASK);
        reg("a6s_processed_wafer", PROCESSED_WAFER);
        reg("a6s_die_good", DIE_GOOD);
        reg("a6s_logic_chip", LOGIC_CHIP);
        reg("a6s_ulpa_filter", ULPA_FILTER);
        reg("a6s_thermal_interface", THERMAL_INTERFACE);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    public static boolean isA6(Item item) {
        return item == SILICON_WAFER || item == PHOTORESIST || item == EUV_MASK
                || item == PROCESSED_WAFER || item == DIE_GOOD || item == LOGIC_CHIP
                || item == ULPA_FILTER || item == THERMAL_INTERFACE;
    }

    private A6Items() {}
}

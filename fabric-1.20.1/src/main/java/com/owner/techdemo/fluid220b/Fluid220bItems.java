package com.owner.techdemo.fluid220b;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 build 220b — 流体系统部件（4 种）：密封件 / 叶轮 / 换热芯 / 表盘玻璃。 */
public final class Fluid220bItems {
    public static final Item SEAL = new Item(new Item.Settings());
    public static final Item IMPELLER = new Item(new Item.Settings());
    public static final Item HEAT_CORE = new Item(new Item.Settings());
    public static final Item GAUGE_GLASS = new Item(new Item.Settings());

    public static void register() {
        reg("f220b_seal", SEAL);
        reg("f220b_impeller", IMPELLER);
        reg("f220b_heat_core", HEAT_CORE);
        reg("f220b_gauge_glass", GAUGE_GLASS);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    private Fluid220bItems() {}
}

package com.owner.techdemo.p30struct;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 2.0 原型 3 — 结构连接与传感部件。 */
public final class P30Items {

    public static final Item BOLT_M20 = new Item(new Item.Settings());
    public static final Item STRUCT_STEEL = new Item(new Item.Settings());
    public static final Item REBAR_BUNDLE = new Item(new Item.Settings());
    public static final Item STRAND = new Item(new Item.Settings());
    public static final Item DAMPER_FLUID = new Item(new Item.Settings());
    public static final Item GAUGE_CABLE = new Item(new Item.Settings());

    public static void register() {
        reg("p30i_bolt_m20", BOLT_M20);
        reg("p30i_struct_steel", STRUCT_STEEL);
        reg("p30i_rebar_bundle", REBAR_BUNDLE);
        reg("p30i_strand", STRAND);
        reg("p30i_damper_fluid", DAMPER_FLUID);
        reg("p30i_gauge_cable", GAUGE_CABLE);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    private P30Items() {}
}

package com.owner.techdemo.relswitch;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 正式版 — 8 种开关电器核心部件。 */
public final class RelItems {

    public static final Item FUSE_63A = new Item(new Item.Settings());
    public static final Item CONTACT_KIT = new Item(new Item.Settings());
    public static final Item ARC_CHUTE = new Item(new Item.Settings());
    public static final Item RELAY_MODULE = new Item(new Item.Settings());
    public static final Item SPRING_MECHANISM = new Item(new Item.Settings());
    public static final Item SHUNT_TRIP = new Item(new Item.Settings());
    public static final Item CT_CORE = new Item(new Item.Settings());
    public static final Item WARNING_PLATE = new Item(new Item.Settings());

    public static void register() {
        reg("reli_fuse_63a", FUSE_63A);
        reg("reli_contact_kit", CONTACT_KIT);
        reg("reli_arc_chute", ARC_CHUTE);
        reg("reli_relay_module", RELAY_MODULE);
        reg("reli_spring_mechanism", SPRING_MECHANISM);
        reg("reli_shunt_trip", SHUNT_TRIP);
        reg("reli_ct_core", CT_CORE);
        reg("reli_warning_plate", WARNING_PLATE);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    private RelItems() {}
}

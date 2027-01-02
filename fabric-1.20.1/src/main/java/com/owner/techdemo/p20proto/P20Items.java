package com.owner.techdemo.p20proto;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 2.0 原型 1 — 8 种重载运输核心部件。 */
public final class P20Items {

    public static final Item DIESEL_ENGINE = new Item(new Item.Settings());
    public static final Item TRACTION_MOTOR = new Item(new Item.Settings());
    public static final Item BOGIE = new Item(new Item.Settings());
    public static final Item COUPLER = new Item(new Item.Settings());
    public static final Item RAIL_SECTION = new Item(new Item.Settings());
    public static final Item BRAKE_SHOE = new Item(new Item.Settings());
    public static final Item CONTAINER_SHELL = new Item(new Item.Settings());
    public static final Item WAYBILL = new Item(new Item.Settings());

    public static void register() {
        reg("p20i_diesel_engine", DIESEL_ENGINE);
        reg("p20i_traction_motor", TRACTION_MOTOR);
        reg("p20i_bogie", BOGIE);
        reg("p20i_coupler", COUPLER);
        reg("p20i_rail_section", RAIL_SECTION);
        reg("p20i_brake_shoe", BRAKE_SHOE);
        reg("p20i_container_shell", CONTAINER_SHELL);
        reg("p20i_waybill", WAYBILL);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    private P20Items() {}
}

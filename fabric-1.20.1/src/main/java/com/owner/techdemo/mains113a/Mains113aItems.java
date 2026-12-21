package com.owner.techdemo.mains113a;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class Mains113aItems {
    public static final Item INSULATOR = new Item(new Item.Settings());
    public static final Item COPPER_BUS = new Item(new Item.Settings());
    public static final Item MOTOR = new Item(new Item.Settings());
    public static final Item HEATING_WIRE = new Item(new Item.Settings());
    public static final Item FUSE_LINK = new Item(new Item.Settings());

    public static void register() {
        reg("m113a_insulator", INSULATOR);
        reg("m113a_copper_bus", COPPER_BUS);
        reg("m113a_motor", MOTOR);
        reg("m113a_heating_wire", HEATING_WIRE);
        reg("m113a_fuse_link", FUSE_LINK);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    private Mains113aItems() {}
}

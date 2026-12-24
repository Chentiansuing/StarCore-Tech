package com.owner.techdemo.thermal301a;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 build 301a — 热工部件与冶金化工产物（4 部件 + 3 材料）。 */
public final class Thermal301aItems {
    public static final Item REFRACTORY_BRICK = new Item(new Item.Settings());
    public static final Item HEATING_COIL = new Item(new Item.Settings());
    public static final Item THERMOCOUPLE = new Item(new Item.Settings());
    public static final Item CATALYST = new Item(new Item.Settings());
    public static final Item STEEL_INGOT = new Item(new Item.Settings());
    public static final Item ALLOY_PLATE = new Item(new Item.Settings());
    public static final Item POLYMER = new Item(new Item.Settings());

    public static void register() {
        reg("t301a_refractory_brick", REFRACTORY_BRICK);
        reg("t301a_heating_coil", HEATING_COIL);
        reg("t301a_thermocouple", THERMOCOUPLE);
        reg("t301a_catalyst", CATALYST);
        reg("t301a_steel_ingot", STEEL_INGOT);
        reg("t301a_alloy_plate", ALLOY_PLATE);
        reg("t301a_polymer", POLYMER);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    private Thermal301aItems() {}
}

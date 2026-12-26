package com.owner.techdemo.a5deepspace;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Alpha 5 — 聚变燃料棒、超导带材、离子推进器与深空密钥（8 种物品）。 */
public final class A5Items {

    public static final Item DEUTERIUM_CELL = new Item(new Item.Settings());
    public static final Item TRITIUM_CELL = new Item(new Item.Settings());
    public static final Item HELIUM3_CELL = new Item(new Item.Settings());
    public static final Item SUPERCONDUCTOR = new Item(new Item.Settings());
    public static final Item ION_THRUSTER = new Item(new Item.Settings());
    public static final Item PROBE_KEY = new Item(new Item.Settings());
    public static final Item STATION_KEY = new Item(new Item.Settings());
    public static final Item ORE_CAPSULE = new Item(new Item.Settings());

    public static void register() {
        reg("a5d_deuterium_cell", DEUTERIUM_CELL);
        reg("a5d_tritium_cell", TRITIUM_CELL);
        reg("a5d_helium3_cell", HELIUM3_CELL);
        reg("a5d_superconductor", SUPERCONDUCTOR);
        reg("a5d_ion_thruster", ION_THRUSTER);
        reg("a5d_probe_key", PROBE_KEY);
        reg("a5d_station_key", STATION_KEY);
        reg("a5d_ore_capsule", ORE_CAPSULE);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    public static boolean isA5(Item item) {
        return item == DEUTERIUM_CELL || item == TRITIUM_CELL || item == HELIUM3_CELL
                || item == SUPERCONDUCTOR || item == ION_THRUSTER || item == PROBE_KEY
                || item == STATION_KEY || item == ORE_CAPSULE;
    }

    private A5Items() {}
}

package com.owner.techdemo.alpha2factory;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Alpha 2 — 工厂总控部件（3 种）。 */
public final class Alpha2FactoryItems {

    public static final Item CHIP = new Item(new Item.Settings());
    public static final Item BUS_MODULE = new Item(new Item.Settings());
    public static final Item CONTRACT = new Item(new Item.Settings());

    public static void register() {
        Registry.register(Registries.ITEM, TechDemo.id("a2f_chip"), CHIP);
        Registry.register(Registries.ITEM, TechDemo.id("a2f_bus_module"), BUS_MODULE);
        Registry.register(Registries.ITEM, TechDemo.id("a2f_contract"), CONTRACT);
    }

    private Alpha2FactoryItems() {}
}

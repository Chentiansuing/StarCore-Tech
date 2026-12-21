package com.owner.techdemo.mains58z;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 build58z — 市电系统部件（3 种） */
public final class MainsItems {
    public static final Item COIL = new Item(new Item.Settings());
    public static final Item FUSE = new Item(new Item.Settings());
    public static final Item BULB = new Item(new Item.Settings());

    public static void register() {
        reg("p58z_coil", COIL);
        reg("p58z_fuse", FUSE);
        reg("p58z_bulb", BULB);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    private MainsItems() {}
}

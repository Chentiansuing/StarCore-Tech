package com.owner.techdemo.tf4field;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 2.0 原型 4 — 螺丝、紧固件与线缆材料。 */
public final class Tf4Items {

    public static final Item[] ALL = new Item[8];
    public static final String[] IDS = {
            "tf4i_bolt_m8", "tf4i_bolt_m12", "tf4i_bolt_m16", "tf4i_nut",
            "tf4i_washer", "tf4i_anchor_bolt", "tf4i_cable_copper", "tf4i_cable_fiber"
    };

    static {
        for (int i = 0; i < IDS.length; i++) ALL[i] = new Item(new Item.Settings());
    }

    public static void register() {
        for (int i = 0; i < IDS.length; i++) {
            Registry.register(Registries.ITEM, TechDemo.id(IDS[i]), ALL[i]);
        }
    }

    private Tf4Items() {}
}

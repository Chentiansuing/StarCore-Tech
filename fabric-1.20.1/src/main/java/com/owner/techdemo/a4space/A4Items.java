package com.owner.techdemo.a4space;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Alpha 4 — 推进剂罐、火箭发动机部件与发射密钥（10 种物品）。 */
public final class A4Items {

    public static final Item RP1_CANISTER = new Item(new Item.Settings());
    public static final Item LOX_CANISTER = new Item(new Item.Settings());
    public static final Item LH2_CANISTER = new Item(new Item.Settings());
    public static final Item NOZZLE = new Item(new Item.Settings());
    public static final Item TURBOPUMP = new Item(new Item.Settings());
    public static final Item GUIDANCE_CORE = new Item(new Item.Settings());
    public static final Item HEAT_SHIELD = new Item(new Item.Settings());
    public static final Item SOLAR_PANEL = new Item(new Item.Settings());
    public static final Item ROCKET_KEY = new Item(new Item.Settings());
    public static final Item SATELLITE_KEY = new Item(new Item.Settings());

    public static void register() {
        reg("a4s_rp1_canister", RP1_CANISTER);
        reg("a4s_lox_canister", LOX_CANISTER);
        reg("a4s_lh2_canister", LH2_CANISTER);
        reg("a4s_nozzle", NOZZLE);
        reg("a4s_turbopump", TURBOPUMP);
        reg("a4s_guidance_core", GUIDANCE_CORE);
        reg("a4s_heat_shield", HEAT_SHIELD);
        reg("a4s_solar_panel", SOLAR_PANEL);
        reg("a4s_rocket_key", ROCKET_KEY);
        reg("a4s_satellite_key", SATELLITE_KEY);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    public static boolean isA4(Item item) {
        return item == RP1_CANISTER || item == LOX_CANISTER || item == LH2_CANISTER
                || item == NOZZLE || item == TURBOPUMP || item == GUIDANCE_CORE
                || item == HEAT_SHIELD || item == SOLAR_PANEL
                || item == ROCKET_KEY || item == SATELLITE_KEY;
    }

    private A4Items() {}
}

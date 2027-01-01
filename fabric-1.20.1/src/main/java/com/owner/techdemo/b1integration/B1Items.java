package com.owner.techdemo.b1integration;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Beta 1 — 工业 4.0 精密部件（8 种物品）。 */
public final class B1Items {

    public static final Item SERVO_DRIVE = new Item(new Item.Settings());
    public static final Item LINEAR_RAIL = new Item(new Item.Settings());
    public static final Item VISION_CAMERA = new Item(new Item.Settings());
    public static final Item AGV_BATTERY = new Item(new Item.Settings());
    public static final Item OHT_TROLLEY = new Item(new Item.Settings());
    public static final Item EDGE_NODE = new Item(new Item.Settings());
    public static final Item FIBER_PATCH = new Item(new Item.Settings());
    public static final Item HARMONIC_REDUCER = new Item(new Item.Settings());

    public static void register() {
        reg("b1i_servo_drive", SERVO_DRIVE);
        reg("b1i_linear_rail", LINEAR_RAIL);
        reg("b1i_vision_camera", VISION_CAMERA);
        reg("b1i_agv_battery", AGV_BATTERY);
        reg("b1i_oht_trolley", OHT_TROLLEY);
        reg("b1i_edge_node", EDGE_NODE);
        reg("b1i_fiber_patch", FIBER_PATCH);
        reg("b1i_harmonic_reducer", HARMONIC_REDUCER);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    public static boolean isB1(Item item) {
        return item == SERVO_DRIVE || item == LINEAR_RAIL || item == VISION_CAMERA
                || item == AGV_BATTERY || item == OHT_TROLLEY || item == EDGE_NODE
                || item == FIBER_PATCH || item == HARMONIC_REDUCER;
    }

    private B1Items() {}
}

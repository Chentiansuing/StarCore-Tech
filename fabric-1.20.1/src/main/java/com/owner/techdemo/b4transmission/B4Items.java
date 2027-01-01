package com.owner.techdemo.b4transmission;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Beta 4 — 机械传动精密部件（8 种）。 */
public final class B4Items {

    public static final Item STEEL_SHAFT = new Item(new Item.Settings());
    public static final Item HELICAL_GEAR = new Item(new Item.Settings());
    public static final Item V_BELT = new Item(new Item.Settings());
    public static final Item ROLLER_CHAIN = new Item(new Item.Settings());
    public static final Item FRICTION_DISC = new Item(new Item.Settings());
    public static final Item BALL_BEARING = new Item(new Item.Settings());
    public static final Item TORQUE_FLANGE = new Item(new Item.Settings());
    public static final Item CASING_PANEL = new Item(new Item.Settings());

    public static void register() {
        reg("b4t_steel_shaft", STEEL_SHAFT);
        reg("b4t_helical_gear", HELICAL_GEAR);
        reg("b4t_v_belt", V_BELT);
        reg("b4t_roller_chain", ROLLER_CHAIN);
        reg("b4t_friction_disc", FRICTION_DISC);
        reg("b4t_ball_bearing", BALL_BEARING);
        reg("b4t_torque_flange", TORQUE_FLANGE);
        reg("b4c_casing_panel", CASING_PANEL);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    public static boolean isB4(Item item) {
        return item == STEEL_SHAFT || item == HELICAL_GEAR || item == V_BELT || item == ROLLER_CHAIN
                || item == FRICTION_DISC || item == BALL_BEARING || item == TORQUE_FLANGE
                || item == CASING_PANEL;
    }

    private B4Items() {}
}

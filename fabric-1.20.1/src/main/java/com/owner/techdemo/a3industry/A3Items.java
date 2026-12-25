package com.owner.techdemo.a3industry;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Alpha 3 — 装配部件、航空材料与载具点火钥匙。 */
public final class A3Items {

    public static final Item SERVO = new Item(new Item.Settings());
    public static final Item WHEEL_SET = new Item(new Item.Settings());
    public static final Item AVIATION_ALLOY = new Item(new Item.Settings());
    public static final Item FUSION_CELL = new Item(new Item.Settings());

    public static final Item CAR_FRAME = new Item(new Item.Settings());
    public static final Item PLANE_FRAME = new Item(new Item.Settings());
    public static final Item ELECTRIC_DRIVE = new Item(new Item.Settings());
    public static final Item ICE_ENGINE = new Item(new Item.Settings());
    public static final Item TURBOFAN = new Item(new Item.Settings());
    public static final Item MOTOR_CONTROLLER = new Item(new Item.Settings());
    public static final Item NAV_MODULE = new Item(new Item.Settings());

    public static final Item CAR_KEY = new Item(new Item.Settings());
    public static final Item PLANE_KEY = new Item(new Item.Settings());

    public static void register() {
        reg("a3i_servo", SERVO);
        reg("a3i_wheel_set", WHEEL_SET);
        reg("a3i_aviation_alloy", AVIATION_ALLOY);
        reg("a3i_fusion_cell", FUSION_CELL);
        reg("a3i_car_frame", CAR_FRAME);
        reg("a3i_plane_frame", PLANE_FRAME);
        reg("a3i_electric_drive", ELECTRIC_DRIVE);
        reg("a3i_ice_engine", ICE_ENGINE);
        reg("a3i_turbofan", TURBOFAN);
        reg("a3i_motor_controller", MOTOR_CONTROLLER);
        reg("a3i_nav_module", NAV_MODULE);
        reg("a3i_car_key", CAR_KEY);
        reg("a3i_plane_key", PLANE_KEY);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    private A3Items() {}
}

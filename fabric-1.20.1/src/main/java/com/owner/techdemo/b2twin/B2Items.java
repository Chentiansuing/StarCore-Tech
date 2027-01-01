package com.owner.techdemo.b2twin;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Beta 2 — 预测性维护精密部件（8 种）。 */
public final class B2Items {

    public static final Item MEMS_ACCEL = new Item(new Item.Settings());
    public static final Item IR_THERMOPILE = new Item(new Item.Settings());
    public static final Item PIEZO_TRANSDUCER = new Item(new Item.Settings());
    public static final Item ADC_MODULE = new Item(new Item.Settings());
    public static final Item RUBIDIUM_CLOCK = new Item(new Item.Settings());
    public static final Item PROPORTIONAL_VALVE = new Item(new Item.Settings());
    public static final Item RFID_READER = new Item(new Item.Settings());
    public static final Item INDUSTRIAL_SSD = new Item(new Item.Settings());

    public static void register() {
        reg("b2t_mems_accel", MEMS_ACCEL);
        reg("b2t_ir_thermopile", IR_THERMOPILE);
        reg("b2t_piezo_transducer", PIEZO_TRANSDUCER);
        reg("b2t_adc_module", ADC_MODULE);
        reg("b2t_rubidium_clock", RUBIDIUM_CLOCK);
        reg("b2t_proportional_valve", PROPORTIONAL_VALVE);
        reg("b2t_rfid_reader", RFID_READER);
        reg("b2t_industrial_ssd", INDUSTRIAL_SSD);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    public static boolean isB2(Item item) {
        return item == MEMS_ACCEL || item == IR_THERMOPILE || item == PIEZO_TRANSDUCER
                || item == ADC_MODULE || item == RUBIDIUM_CLOCK || item == PROPORTIONAL_VALVE
                || item == RFID_READER || item == INDUSTRIAL_SSD;
    }

    private B2Items() {}
}

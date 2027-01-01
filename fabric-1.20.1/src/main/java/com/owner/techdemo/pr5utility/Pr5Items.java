package com.owner.techdemo.pr5utility;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Prerelease 5 — 20 种化工原料/中间体、仓储载具与电气元件。 */
public final class Pr5Items {

    public static final Item ACID = new Item(new Item.Settings());
    public static final Item SODA_ASH = new Item(new Item.Settings());
    public static final Item AMMONIA = new Item(new Item.Settings());
    public static final Item ETHANOL = new Item(new Item.Settings());
    public static final Item LITHIUM_SALT = new Item(new Item.Settings());
    public static final Item ALUMINA = new Item(new Item.Settings());
    public static final Item POLYMER = new Item(new Item.Settings());
    public static final Item CATALYST = new Item(new Item.Settings());
    public static final Item SOLVENT = new Item(new Item.Settings());
    public static final Item SALT_SLURRY = new Item(new Item.Settings());
    public static final Item EUROPALLET = new Item(new Item.Settings());
    public static final Item SHRINK_WRAP = new Item(new Item.Settings());
    public static final Item SHIPPING_LABEL = new Item(new Item.Settings());
    public static final Item BARCODE_TAG = new Item(new Item.Settings());
    public static final Item AGV_BATTERY = new Item(new Item.Settings());
    public static final Item COPPER_BUSBAR = new Item(new Item.Settings());
    public static final Item SILICON_STEEL = new Item(new Item.Settings());
    public static final Item CAPACITOR_CELL = new Item(new Item.Settings());
    public static final Item FUEL_DIESEL = new Item(new Item.Settings());
    public static final Item BLUEPRINT = new Item(new Item.Settings());

    public static final String[] IDS = {
            "pr5i_acid", "pr5i_soda_ash", "pr5i_ammonia", "pr5i_ethanol",
            "pr5i_lithium_salt", "pr5i_alumina", "pr5i_polymer", "pr5i_catalyst",
            "pr5i_solvent", "pr5i_salt_slurry",
            "pr5i_europallet", "pr5i_shrink_wrap", "pr5i_shipping_label", "pr5i_barcode_tag",
            "pr5i_agv_battery", "pr5i_copper_busbar", "pr5i_silicon_steel", "pr5i_capacitor_cell",
            "pr5i_fuel_diesel", "pr5i_blueprint"
    };

    public static final Item[] ALL = {
            ACID, SODA_ASH, AMMONIA, ETHANOL,
            LITHIUM_SALT, ALUMINA, POLYMER, CATALYST,
            SOLVENT, SALT_SLURRY,
            EUROPALLET, SHRINK_WRAP, SHIPPING_LABEL, BARCODE_TAG,
            AGV_BATTERY, COPPER_BUSBAR, SILICON_STEEL, CAPACITOR_CELL,
            FUEL_DIESEL, BLUEPRINT
    };

    public static void register() {
        reg("pr5i_acid", ACID);
        reg("pr5i_soda_ash", SODA_ASH);
        reg("pr5i_ammonia", AMMONIA);
        reg("pr5i_ethanol", ETHANOL);
        reg("pr5i_lithium_salt", LITHIUM_SALT);
        reg("pr5i_alumina", ALUMINA);
        reg("pr5i_polymer", POLYMER);
        reg("pr5i_catalyst", CATALYST);
        reg("pr5i_solvent", SOLVENT);
        reg("pr5i_salt_slurry", SALT_SLURRY);
        reg("pr5i_europallet", EUROPALLET);
        reg("pr5i_shrink_wrap", SHRINK_WRAP);
        reg("pr5i_shipping_label", SHIPPING_LABEL);
        reg("pr5i_barcode_tag", BARCODE_TAG);
        reg("pr5i_agv_battery", AGV_BATTERY);
        reg("pr5i_copper_busbar", COPPER_BUSBAR);
        reg("pr5i_silicon_steel", SILICON_STEEL);
        reg("pr5i_capacitor_cell", CAPACITOR_CELL);
        reg("pr5i_fuel_diesel", FUEL_DIESEL);
        reg("pr5i_blueprint", BLUEPRINT);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    private Pr5Items() {}
}

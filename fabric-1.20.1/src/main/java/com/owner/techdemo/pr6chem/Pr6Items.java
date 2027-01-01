package com.owner.techdemo.pr6chem;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Prerelease 6 — 16 种矿物筛分产物、盐化工中间体与打印介质。 */
public final class Pr6Items {

    public static final Item COARSE_SALT = new Item(new Item.Settings());
    public static final Item BRINE = new Item(new Item.Settings());
    public static final Item FILTERED_BRINE = new Item(new Item.Settings());
    public static final Item FINE_SALT = new Item(new Item.Settings());
    public static final Item REFINED_SALT = new Item(new Item.Settings());
    public static final Item CAUSTIC_SODA = new Item(new Item.Settings());
    public static final Item HCL = new Item(new Item.Settings());
    public static final Item CHLORINE = new Item(new Item.Settings());
    public static final Item HYDROGEN = new Item(new Item.Settings());
    public static final Item SODIUM = new Item(new Item.Settings());
    public static final Item ORE_CONCENTRATE = new Item(new Item.Settings());
    public static final Item ORE_TAILINGS = new Item(new Item.Settings());
    public static final Item ELEMENT_CARD = new Item(new Item.Settings());
    public static final Item PRINTED_REPORT = new Item(new Item.Settings());
    public static final Item CSV_DISC = new Item(new Item.Settings());
    public static final Item REACTION_KIT = new Item(new Item.Settings());

    public static void register() {
        reg("pr6i_coarse_salt", COARSE_SALT);
        reg("pr6i_brine", BRINE);
        reg("pr6i_filtered_brine", FILTERED_BRINE);
        reg("pr6i_fine_salt", FINE_SALT);
        reg("pr6i_refined_salt", REFINED_SALT);
        reg("pr6i_caustic_soda", CAUSTIC_SODA);
        reg("pr6i_hcl", HCL);
        reg("pr6i_chlorine", CHLORINE);
        reg("pr6i_hydrogen", HYDROGEN);
        reg("pr6i_sodium", SODIUM);
        reg("pr6i_ore_concentrate", ORE_CONCENTRATE);
        reg("pr6i_ore_tailings", ORE_TAILINGS);
        reg("pr6i_element_card", ELEMENT_CARD);
        reg("pr6i_printed_report", PRINTED_REPORT);
        reg("pr6i_csv_disc", CSV_DISC);
        reg("pr6i_reaction_kit", REACTION_KIT);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    private Pr6Items() {}
}

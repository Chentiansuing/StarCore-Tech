package com.owner.techdemo.pr2industry;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 Prerelease 2 — 采选 / 冶金 / 基建物料与工业部件（20 种）。 */
public final class Pr2Items {

    public static final Item CRUSHED_STONE = new Item(new Item.Settings());
    public static final Item IRON_CONCENTRATE = new Item(new Item.Settings());
    public static final Item GRAVEL_SAND = new Item(new Item.Settings());
    public static final Item COAL_LUMP = new Item(new Item.Settings());
    public static final Item CONVEYOR_BELT = new Item(new Item.Settings());
    public static final Item BEARING_ROLLER = new Item(new Item.Settings());

    public static final Item PIG_IRON = new Item(new Item.Settings());
    public static final Item STEEL_BILLET = new Item(new Item.Settings());
    public static final Item HEATED_BILLET = new Item(new Item.Settings());
    public static final Item HOT_ROLLED_PLATE = new Item(new Item.Settings());
    public static final Item COLD_ROLLED_COIL = new Item(new Item.Settings());
    public static final Item TOOL_STEEL = new Item(new Item.Settings());
    public static final Item SLAG = new Item(new Item.Settings());

    public static final Item CEMENT = new Item(new Item.Settings());
    public static final Item CONCRETE_BLOCK = new Item(new Item.Settings());
    public static final Item I_BEAM = new Item(new Item.Settings());
    public static final Item WIRE_ROPE = new Item(new Item.Settings());
    public static final Item PALLET = new Item(new Item.Settings());
    public static final Item SHIPPING_MANIFEST = new Item(new Item.Settings());

    public static void register() {
        reg("pr2m_crushed_stone", CRUSHED_STONE);
        reg("pr2m_iron_ore_concentrate", IRON_CONCENTRATE);
        reg("pr2m_gravel", GRAVEL_SAND);
        reg("pr2m_coal_lump", COAL_LUMP);
        reg("pr2m_conveyor_belt", CONVEYOR_BELT);
        reg("pr2m_bearing_roller", BEARING_ROLLER);
        reg("pr2f_pig_iron", PIG_IRON);
        reg("pr2f_steel_billet", STEEL_BILLET);
        reg("pr2f_heated_billet", HEATED_BILLET);
        reg("pr2f_hot_rolled_plate", HOT_ROLLED_PLATE);
        reg("pr2f_cold_rolled_coil", COLD_ROLLED_COIL);
        reg("pr2f_tool_steel", TOOL_STEEL);
        reg("pr2f_slag", SLAG);
        reg("pr2p_cement", CEMENT);
        reg("pr2p_concrete_block", CONCRETE_BLOCK);
        reg("pr2p_prismatic_beam", I_BEAM);
        reg("pr2p_steel_cable", WIRE_ROPE);
        reg("pr2p_pallet", PALLET);
        reg("pr2p_shipping_manifest", SHIPPING_MANIFEST);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    public static boolean isPr2(Item item) {
        return Registries.ITEM.getId(item).getPath().startsWith("pr2");
    }

    private Pr2Items() {}
}

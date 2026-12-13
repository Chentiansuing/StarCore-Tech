package com.owner.techdemo.alpha1c;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** build157a 太空纪元物品 */
public final class Alpha1cItems {
    public static final Item MOONSTONE_INGOT = new Item(new Item.Settings().maxCount(64));
    public static final Item LUNAR_IRON_INGOT = new Item(new Item.Settings().maxCount(64));
    public static final Item ROCKET_FUEL = new Item(new Item.Settings().maxCount(16));
    public static final Item SPACESUIT = new Item(new Item.Settings().maxCount(1));
    public static final Item STAR_CHART = new Item(new Item.Settings().maxCount(1));

    public static void register() {
        reg("moonstone_ingot", MOONSTONE_INGOT);
        reg("lunar_iron_ingot", LUNAR_IRON_INGOT);
        reg("rocket_fuel", ROCKET_FUEL);
        reg("spacesuit", SPACESUIT);
        reg("star_chart", STAR_CHART);
    }

    private static void reg(String id, Item i) {
        Registry.register(Registries.ITEM, TechDemo.id(id), i);
    }

    private Alpha1cItems() {}
}

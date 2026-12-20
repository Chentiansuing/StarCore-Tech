package com.owner.techdemo.alpha1f;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** build302a 化工中间产物 */
public final class Alpha1fItems {
    public static final Item ORE_CONCENTRATE = new Item(new Item.Settings().maxCount(64));
    public static final Item CRYSTAL_SHARD = new Item(new Item.Settings().maxCount(64));
    public static final Item CHEMICAL_CATALYST = new Item(new Item.Settings().maxCount(64));
    public static final Item PURIFIED_INGOT = new Item(new Item.Settings().maxCount(64));

    public static void register() {
        Registry.register(Registries.ITEM, TechDemo.id("ore_concentrate"), ORE_CONCENTRATE);
        Registry.register(Registries.ITEM, TechDemo.id("crystal_shard"), CRYSTAL_SHARD);
        Registry.register(Registries.ITEM, TechDemo.id("chemical_catalyst"), CHEMICAL_CATALYST);
        Registry.register(Registries.ITEM, TechDemo.id("purified_ingot"), PURIFIED_INGOT);
    }
    private Alpha1fItems() {}
}

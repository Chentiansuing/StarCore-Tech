package com.owner.techdemo.beta1;

import com.owner.techdemo.TechDemo;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Beta 1 升级卡物品 - 插入升级站提供加成 */
public final class Beta1Items {

    public static final Item SPEED_UPGRADE = new Item(new Item.Settings().maxCount(16));
    public static final Item ENERGY_UPGRADE = new Item(new Item.Settings().maxCount(16));
    public static final Item RANGE_UPGRADE = new Item(new Item.Settings().maxCount(16));
    public static final Item PORTAL_KEY = new Item(new Item.Settings().maxCount(1));
    public static final Item NANITE = new Item(new Item.Settings().maxCount(64));

    public static void register() {
        Registry.register(Registries.ITEM, TechDemo.id("speed_upgrade"), SPEED_UPGRADE);
        Registry.register(Registries.ITEM, TechDemo.id("energy_upgrade"), ENERGY_UPGRADE);
        Registry.register(Registries.ITEM, TechDemo.id("range_upgrade"), RANGE_UPGRADE);
        Registry.register(Registries.ITEM, TechDemo.id("portal_key"), PORTAL_KEY);
        Registry.register(Registries.ITEM, TechDemo.id("nanite"), NANITE);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register(entries -> {
            entries.add(SPEED_UPGRADE); entries.add(ENERGY_UPGRADE); entries.add(RANGE_UPGRADE);
            entries.add(PORTAL_KEY); entries.add(NANITE);
        });
    }

    private Beta1Items() {}
}

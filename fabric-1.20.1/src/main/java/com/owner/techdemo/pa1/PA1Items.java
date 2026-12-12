package com.owner.techdemo.pa1;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;

/** Pre-Alpha 1 物品注册 - 自行车、齿轮、锁、便携传送器 */
public final class PA1Items {

    public static final Item BICYCLE = new Item(new Item.Settings().maxCount(1));
    public static final Item GEAR_ITEM = new Item(new Item.Settings().maxCount(64));
    public static final Item LOCK_ITEM = new Item(new Item.Settings().maxCount(16));
    public static final Item PORTABLE_TELEPORTER = new Item(new Item.Settings().maxCount(1));

    public static void register() {
        Registry.register(Registries.ITEM, TechDemo.id("bicycle"), BICYCLE);
        Registry.register(Registries.ITEM, TechDemo.id("gear_item"), GEAR_ITEM);
        Registry.register(Registries.ITEM, TechDemo.id("lock_item"), LOCK_ITEM);
        Registry.register(Registries.ITEM, TechDemo.id("portable_teleporter"), PORTABLE_TELEPORTER);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register(entries -> {
            entries.add(BICYCLE);
            entries.add(GEAR_ITEM);
            entries.add(LOCK_ITEM);
            entries.add(PORTABLE_TELEPORTER);
        });
    }

    private PA1Items() {}
}

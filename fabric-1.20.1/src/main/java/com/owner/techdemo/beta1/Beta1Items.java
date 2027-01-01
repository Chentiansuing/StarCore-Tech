package com.owner.techdemo.beta1;

import com.owner.techdemo.TechDemo;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Beta 1 升级卡物品 - 插入升级站提供加成 */
public final class Beta1Items {
    public static final Item PORTAL_KEY = new Item(new Item.Settings().maxCount(1));
    public static final Item NANITE = new Item(new Item.Settings().maxCount(64));

    public static void register() {
        Registry.register(Registries.ITEM, TechDemo.id("portal_key"), PORTAL_KEY);
        Registry.register(Registries.ITEM, TechDemo.id("nanite"), NANITE);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register(entries -> {
            
            entries.add(PORTAL_KEY); entries.add(NANITE);
        });
    }

    private Beta1Items() {}
}

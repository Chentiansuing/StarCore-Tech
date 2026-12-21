package com.owner.techdemo.alpha1;

import com.owner.techdemo.TechDemo;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Alpha 1 物品 - 唱片、齿轮物品等 */
public final class Alpha1Items {

    // 唱片已于 1.3 Prototype 1 清理（不符主题），字段同步移除，避免未注册 intrusive holder 启动崩溃
    public static final Item GEAR_ITEM = new Item(new Item.Settings().maxCount(64));
    public static final Item CABLE_ITEM = new Item(new Item.Settings().maxCount(64));

    public static void register() {
        Registry.register(Registries.ITEM, TechDemo.id("gear_item_a1"), GEAR_ITEM);
        Registry.register(Registries.ITEM, TechDemo.id("cable_item"), CABLE_ITEM);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register(entries -> {
            entries.add(GEAR_ITEM); entries.add(CABLE_ITEM);
        });
    }

    private Alpha1Items() {}
}

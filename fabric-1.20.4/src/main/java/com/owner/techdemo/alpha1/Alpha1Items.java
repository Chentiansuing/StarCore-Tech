package com.owner.techdemo.alpha1;

import com.owner.techdemo.TechDemo;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Alpha 1 物品 - 唱片、齿轮物品等 */
public final class Alpha1Items {

    // 唱片（用 vanilla MusicDisc 基类需 SoundEvent，这里用普通 Item + 右击播放提示）
    public static final Item DISC_STAR = new Item(new Item.Settings().maxCount(1));
    public static final Item DISC_NOTE = new Item(new Item.Settings().maxCount(1));
    public static final Item DISC_SUN = new Item(new Item.Settings().maxCount(1));
    public static final Item GEAR_ITEM = new Item(new Item.Settings().maxCount(64));
    public static final Item CABLE_ITEM = new Item(new Item.Settings().maxCount(64));

    public static void register() {
        Registry.register(Registries.ITEM, TechDemo.id("disc_star"), DISC_STAR);
        Registry.register(Registries.ITEM, TechDemo.id("disc_note"), DISC_NOTE);
        Registry.register(Registries.ITEM, TechDemo.id("disc_sun"), DISC_SUN);
        Registry.register(Registries.ITEM, TechDemo.id("gear_item_a1"), GEAR_ITEM);
        Registry.register(Registries.ITEM, TechDemo.id("cable_item"), CABLE_ITEM);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register(entries -> {
            entries.add(DISC_STAR); entries.add(DISC_NOTE); entries.add(DISC_SUN);
            entries.add(GEAR_ITEM); entries.add(CABLE_ITEM);
        });
    }

    private Alpha1Items() {}
}

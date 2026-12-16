package com.owner.techdemo.alpha1g;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** build379a 智能存储网络物品（存储单元） */
public final class Alpha1gItems {
    public static final Item STORAGE_CELL_4K = new Item(new Item.Settings().maxCount(16));
    public static final Item STORAGE_CELL_16K = new Item(new Item.Settings().maxCount(16));
    public static final Item STORAGE_CELL_64K = new Item(new Item.Settings().maxCount(16));

    public static void register() {
        reg("storage_cell_4k", STORAGE_CELL_4K);
        reg("storage_cell_16k", STORAGE_CELL_16K);
        reg("storage_cell_64k", STORAGE_CELL_64K);
    }
    private static void reg(String id, Item i) { Registry.register(Registries.ITEM, TechDemo.id(id), i); }
    private Alpha1gItems() {}
}

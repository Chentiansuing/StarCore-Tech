package com.owner.techdemo.beta3;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Beta 3 物品 - 公司系列物品 + 核燃料 */
public final class Beta3Items {

    // 公司系列物品（让总数达到 80 物品/方块）
    public static final Item CORP_COIN = new Item(new Item.Settings().maxCount(64));      // MixinExtras 掉落
    public static final Item URANIUM_ORE_ITEM = new Item(new Item.Settings());
    public static final Item ENRICHED_URANIUM = new Item(new Item.Settings());
    public static final Item FUEL_ROD_ITEM = new Item(new Item.Settings());
    public static final Item CORP_SEAL = new Item(new Item.Settings().maxCount(16));
    public static final Item CORP_CONTRACT = new Item(new Item.Settings().maxCount(1));
    public static final Item CORP_BADGE = new Item(new Item.Settings().maxCount(1));
    public static final Item CORP_STOCK = new Item(new Item.Settings().maxCount(64));
    public static final Item CORP_BOND = new Item(new Item.Settings().maxCount(64));
    public static final Item CORP_BRIEFCASE = new Item(new Item.Settings().maxCount(1));

    // 更多公司物品凑齐系列
    public static final java.util.List<Item> CORP_ITEMS = new java.util.ArrayList<>();
    private static final String[] EXTRA_ITEM_NAMES = {
        "corp_pen", "corp_notebook", "corp_folder", "corp_stamp", "corp_ink",
        "corp_calculator_item", "corp_receipt", "corp_check", "corp_coupon", "corp_gift_card",
    };

    public static void register() {
        Registry.register(Registries.ITEM, TechDemo.id("corp_coin"), CORP_COIN);
        Registry.register(Registries.ITEM, TechDemo.id("uranium_ore_item"), URANIUM_ORE_ITEM);
        Registry.register(Registries.ITEM, TechDemo.id("enriched_uranium"), ENRICHED_URANIUM);
        Registry.register(Registries.ITEM, TechDemo.id("fuel_rod_item"), FUEL_ROD_ITEM);
        Registry.register(Registries.ITEM, TechDemo.id("corp_seal"), CORP_SEAL);
        Registry.register(Registries.ITEM, TechDemo.id("corp_contract"), CORP_CONTRACT);
        Registry.register(Registries.ITEM, TechDemo.id("corp_badge"), CORP_BADGE);
        Registry.register(Registries.ITEM, TechDemo.id("corp_stock"), CORP_STOCK);
        Registry.register(Registries.ITEM, TechDemo.id("corp_bond"), CORP_BOND);
        Registry.register(Registries.ITEM, TechDemo.id("corp_briefcase"), CORP_BRIEFCASE);
        for (String name : EXTRA_ITEM_NAMES) {
            Item item = new Item(new Item.Settings().maxCount(64));
            CORP_ITEMS.add(item);
            Registry.register(Registries.ITEM, TechDemo.id(name), item);
        }
    }

    private Beta3Items() {}
}

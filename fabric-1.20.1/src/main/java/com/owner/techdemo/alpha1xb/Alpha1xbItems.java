package com.owner.techdemo.alpha1xb;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** build110a 物品 - 游戏内虚构道具 */
public final class Alpha1xbItems {
    public static final Item TOY_NUKE = new Item(new Item.Settings().maxCount(16));          // 玩具核弹（装饰）
    public static final Item PRINTED_DOCUMENT = new Item(new Item.Settings().maxCount(64));   // 打印文件
    public static final Item ALUMINUM_INGOT = new Item(new Item.Settings().maxCount(64));     // 铝锭
    public static final Item ECO_FERTILIZER_ITEM = new Item(new Item.Settings().maxCount(64));// 生态肥料
    public static final Item GITHUB_CARD = new Item(new Item.Settings().maxCount(1));         // GitHub 跳转卡

    public static void register() {
        reg("toy_nuke", TOY_NUKE);
        reg("printed_document", PRINTED_DOCUMENT);
        reg("aluminum_ingot", ALUMINUM_INGOT);
        reg("eco_fertilizer_item", ECO_FERTILIZER_ITEM);
        reg("github_card", GITHUB_CARD);
    }

    private static void reg(String id, Item i) {
        Registry.register(Registries.ITEM, TechDemo.id(id), i);
    }

    private Alpha1xbItems() {}
}

package com.owner.techdemo.item;

import com.owner.techdemo.TechDemo;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

/**
 * Alpha2 build171a — 独立创造标签页。
 * 171a 之前所有模组物品挤在红石组里，现在单独开 "StarCore Comprehensive" 标签页，
 * 收录全部模组物品（不再塞进红石组）。
 */
public final class StarCoreItemGroup {

    public static final ItemGroup GROUP = Registry.register(
            Registries.ITEM_GROUP,
            TechDemo.id("starcoretech"),
            FabricItemGroup.builder()
                    .displayName(Text.literal("§bStarCore Comprehensive"))
                    .icon(() -> new ItemStack(TechDemo.TECH_CORE))
                    .entries((ctx, entries) -> {
                        // 全部模组物品/方块，一处集中
                        Registries.ITEM.forEach(item -> {
                            if (Registries.ITEM.getId(item).getNamespace().equals(TechDemo.MOD_ID)) {
                                entries.add(item);
                            }
                        });
                    })
                    .build());

    public static void register() {
        // GROUP 为静态字段，首次访问即完成注册；条目由 builder.entries(...) 填充。
        // 不需要 ItemGroupEvents.modifyEntriesEvent（那是给原版组追加用的）。
        if (GROUP == null) throw new IllegalStateException("StarCore item group failed to register");
    }

    private StarCoreItemGroup() {}
}

/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.Item
 *  net.minecraft.item.Item.Settings
 *  net.minecraft.registry.Registry
 *  net.minecraft.util.Identifier
 *  net.minecraft.registry.Registries
 */
package com.owner.techdemo.alpha1f;

import com.owner.techdemo.TechDemo;
import net.minecraft.item.Item;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public final class Alpha1fItems {
    public static final net.minecraft.item.Item ORE_CONCENTRATE = new net.minecraft.item.Item(new net.minecraft.item.Item.Settings().maxCount(64));
    public static final net.minecraft.item.Item CRYSTAL_SHARD = new net.minecraft.item.Item(new net.minecraft.item.Item.Settings().maxCount(64));
    public static final net.minecraft.item.Item CHEMICAL_CATALYST = new net.minecraft.item.Item(new net.minecraft.item.Item.Settings().maxCount(64));
    public static final net.minecraft.item.Item PURIFIED_INGOT = new net.minecraft.item.Item(new net.minecraft.item.Item.Settings().maxCount(64));

    public static void register() {
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id("ore_concentrate"), (Object)ORE_CONCENTRATE);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id("crystal_shard"), (Object)CRYSTAL_SHARD);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id("chemical_catalyst"), (Object)CHEMICAL_CATALYST);
        net.minecraft.registry.Registry.register((net.minecraft.registry.Registry)net.minecraft.registry.Registries.ITEM, (net.minecraft.util.Identifier)TechDemo.id("purified_ingot"), (Object)PURIFIED_INGOT);
    }

    private Alpha1fItems() {
    }
}


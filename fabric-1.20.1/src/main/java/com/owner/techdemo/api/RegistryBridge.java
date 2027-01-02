package com.owner.techdemo.api;

import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * Registration helpers for addons building on StarCore Comprehensive.
 * IDs are always namespaced to the caller's mod — never to starcoretech.
 *
 * @since 1.2.0-dev1 (build 221a)
 */
public final class RegistryBridge {

    /** Register a block + its BlockItem under the given mod id. */
    public Block block(String modId, String path, Block block) {
        Identifier id = new Identifier(modId, path);
        Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return block;
    }

    /** Register a plain item under the given mod id. */
    public Item item(String modId, String path, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(modId, path), item);
    }

    /** Look up a StarCore block by path. */
    public Block block(String path) {
        return Registries.BLOCK.get(StarCoreApi.id(path));
    }

    /** Look up a StarCore item by path. */
    public Item item(String path) {
        return Registries.ITEM.get(StarCoreApi.id(path));
    }

    RegistryBridge() {}
}

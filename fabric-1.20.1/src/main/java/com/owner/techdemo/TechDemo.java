package com.owner.techdemo;

import com.owner.techdemo.block.TechCoreBlock;
import com.owner.techdemo.block.entity.ModBlockEntities;
import com.owner.techdemo.item.EnergyChipItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * StarCore Tech - 科技 / 自动化模组入口 (Fabric 1.20.1)
 */
public class TechDemo implements ModInitializer {

    public static final String MOD_ID = "starcoretech";

    public static final Block TECH_CORE = new TechCoreBlock();
    public static final Item ENERGY_CHIP = new EnergyChipItem();

    @Override
    public void onInitialize() {
        Registry.register(Registries.BLOCK, id("tech_core"), TECH_CORE);
        Registry.register(Registries.ITEM, id("tech_core"), new BlockItem(TECH_CORE, new Item.Settings()));
        Registry.register(Registries.ITEM, id("energy_chip"), ENERGY_CHIP);

        // Demo 2: 注册方块实体类型
        ModBlockEntities.register();

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register(entries -> {
            entries.add(TECH_CORE);
            entries.add(ENERGY_CHIP);
        });

        System.out.println("[StarCore Tech] Core online. (Fabric 1.20.1, Demo 2)");
    }

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }
}

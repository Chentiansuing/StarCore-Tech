package com.owner.techdemo.alpha4.recipe;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

/**
 * Alpha 4 机器配方（1.20.4 版）。
 * 1.20.4 的 RecipeSerializer 改用 Codec 系统，与 1.20.1 差异大；
 * 此版本用轻量数据表实现同等功能（机器加工逻辑一致）。
 * 完整 RecipeType/JEI 兼容在 1.20.1 版提供。
 */
public final class MachineRecipe {

    public enum Kind { ASSEMBLING, CRUSHING, REFINING }

    private final Identifier id;
    private final Kind kind;
    private final Identifier inputItem;
    private final ItemStack output;
    private final int count;
    private final int energyCost;

    public MachineRecipe(Identifier id, Kind kind, Identifier inputItem, ItemStack output, int count, int energyCost) {
        this.id = id;
        this.kind = kind;
        this.inputItem = inputItem;
        this.output = output;
        this.count = count;
        this.energyCost = energyCost;
    }

    public Kind getKind() { return kind; }
    public int getEnergyCost() { return energyCost; }
    public int getCount() { return count; }
    public ItemStack getResult() { return output.copy(); }
    public Identifier getId() { return id; }

    public boolean matches(Inventory inv) {
        if (inv.isEmpty()) return false;
        Item item = Registries.ITEM.get(inputItem);
        return inv.getStack(0).isOf(item) && inv.getStack(0).getCount() >= count;
    }

    public ItemStack craft(Inventory inv) {
        if (!matches(inv)) return ItemStack.EMPTY;
        inv.getStack(0).decrement(count);
        return output.copy();
    }

    /** 内置配方表（12 条） */
    public static final java.util.List<MachineRecipe> ALL = builtins();

    private static java.util.List<MachineRecipe> builtins() {
        java.util.List<MachineRecipe> list = new java.util.ArrayList<>();
        add(list,"assembly_iron_block",Kind.ASSEMBLING,"minecraft:iron_ingot","minecraft:iron_block",9,200);
        add(list,"assembly_gold_block",Kind.ASSEMBLING,"minecraft:gold_ingot","minecraft:gold_block",9,200);
        add(list,"assembly_diamond_block",Kind.ASSEMBLING,"minecraft:diamond","minecraft:diamond_block",9,300);
        add(list,"crush_cobble",Kind.CRUSHING,"minecraft:cobblestone","minecraft:gravel",1,100);
        add(list,"crush_gravel",Kind.CRUSHING,"minecraft:gravel","minecraft:sand",1,100);
        add(list,"crush_stone",Kind.CRUSHING,"minecraft:stone","minecraft:cobblestone",1,80);
        add(list,"crush_ore_iron",Kind.CRUSHING,"minecraft:iron_ore","minecraft:raw_iron",1,150);
        add(list,"crush_ore_gold",Kind.CRUSHING,"minecraft:gold_ore","minecraft:raw_gold",1,150);
        add(list,"refine_iron",Kind.REFINING,"minecraft:raw_iron","minecraft:iron_ingot",1,120);
        add(list,"refine_gold",Kind.REFINING,"minecraft:raw_gold","minecraft:gold_ingot",1,120);
        add(list,"refine_sand",Kind.REFINING,"minecraft:sand","minecraft:glass",1,100);
        add(list,"refine_oak",Kind.REFINING,"minecraft:oak_log","minecraft:charcoal",1,100);
        return java.util.Collections.unmodifiableList(list);
    }

    private static void add(java.util.List<MachineRecipe> l, String name, Kind kind,
                            String in, String out, int count, int energy) {
        Item outItem = Registries.ITEM.get(new Identifier(out));
        l.add(new MachineRecipe(new Identifier("starcoretech", name), kind,
                new Identifier(in), new ItemStack(outItem), count, energy));
    }

    public static void register() {}
}

package com.owner.techdemo.alpha4.recipe;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** 配方查找工具（1.20.4 版，基于内置数据表） */
public final class RecipeLookup {

    /** 按种类与输入物品找配方 */
    public static MachineRecipe find(World world, MachineRecipe.Kind kind, ItemStack input) {
        if (input.isEmpty()) return null;
        for (MachineRecipe r : MachineRecipe.ALL) {
            if (r.getKind() != kind) continue;
            // 用临时库存匹配输入物品
            net.minecraft.inventory.SimpleInventory tmp = new net.minecraft.inventory.SimpleInventory(1);
            tmp.setStack(0, input.copy());
            if (r.matches(tmp)) return r;
        }
        return null;
    }

    /** 列出某类型所有配方（GUI/命令用） */
    public static List<MachineRecipe> list(World world, MachineRecipe.Kind kind) {
        List<MachineRecipe> out = new ArrayList<>();
        for (MachineRecipe r : MachineRecipe.ALL) if (r.getKind() == kind) out.add(r);
        return out;
    }

    private RecipeLookup() {}
}

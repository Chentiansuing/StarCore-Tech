package com.owner.techdemo.alpha4.recipe;

import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** 配方查找工具 - 机器实体调用，也从资源包加载配方 */
public final class RecipeLookup {

    /** 按种类与输入物品找配方 */
    public static MachineRecipe find(World world, MachineRecipe.Kind kind, ItemStack input) {
        if (!(world instanceof ServerWorld server)) return null;
        Collection<MachineRecipe> all = server.getRecipeManager().listAllOfType(MachineRecipe.TYPE);
        for (MachineRecipe r : all) {
            if (r.getKind() == kind && r.getInput().test(input)) return r;
        }
        return null;
    }

    /** 列出某类型所有配方（GUI/JEI 用） */
    public static List<MachineRecipe> list(World world, MachineRecipe.Kind kind) {
        List<MachineRecipe> out = new ArrayList<>();
        if (!(world instanceof ServerWorld server)) return out;
        for (MachineRecipe r : server.getRecipeManager().listAllOfType(MachineRecipe.TYPE)) {
            if (r.getKind() == kind) out.add(r);
        }
        return out;
    }

    private RecipeLookup() {}
}

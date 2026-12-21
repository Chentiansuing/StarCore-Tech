package com.owner.techdemo.mains113a;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.SmeltingRecipe;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public final class Mains113aUtil {
    private Mains113aUtil() {}

    public static ItemStack smeltOutput(World world, ItemStack input) {
        if (input.isEmpty()) return ItemStack.EMPTY;
        for (SmeltingRecipe r : world.getRecipeManager().listAllOfType(RecipeType.SMELTING)) {
            if (r.getIngredients().isEmpty()) continue;
            if (r.getIngredients().get(0).test(input)) {
                return r.getOutput(world.getRegistryManager()).copy();
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean insertIntoNeighbor(World world, BlockPos pos, ItemStack stack) {
        for (Direction d : Direction.values()) {
            if (world.getBlockEntity(pos.offset(d)) instanceof Inventory inv) {
                if (insert(inv, stack)) {
                    inv.markDirty();
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean insert(Inventory inv, ItemStack stack) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack slot = inv.getStack(i);
            if (slot.isEmpty()) {
                if (!inv.isValid(i, stack)) continue;
                inv.setStack(i, stack.copy());
                stack.setCount(0);
                return true;
            }
            if (slot.getItem() == stack.getItem() && slot.getCount() + stack.getCount() <= slot.getMaxCount()) {
                slot.increment(stack.getCount());
                stack.setCount(0);
                return true;
            }
        }
        return false;
    }
}

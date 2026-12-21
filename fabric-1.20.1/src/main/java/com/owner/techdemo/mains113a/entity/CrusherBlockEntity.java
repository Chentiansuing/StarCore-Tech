package com.owner.techdemo.mains113a.entity;

import com.owner.techdemo.mains113a.Mains113aBlockEntities;
import com.owner.techdemo.mains113a.Mains113aUtil;
import net.minecraft.block.BlockState;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

public class CrusherBlockEntity extends Mains113aBlockEntity {
    private static final Map<Item, ItemStack> TABLE = new HashMap<>();

    static {
        TABLE.put(Items.STONE, new ItemStack(Items.COBBLESTONE));
        TABLE.put(Items.COBBLESTONE, new ItemStack(Items.GRAVEL));
        TABLE.put(Items.GRAVEL, new ItemStack(Items.SAND));
        TABLE.put(Items.SANDSTONE, new ItemStack(Items.SAND, 1));
        TABLE.put(Items.DEEPSLATE, new ItemStack(Items.COBBLED_DEEPSLATE));
        TABLE.put(Items.COBBLED_DEEPSLATE, new ItemStack(Items.GRAVEL));
        TABLE.put(Items.BONE, new ItemStack(Items.BONE_MEAL, 3));
        TABLE.put(Items.BLAZE_ROD, new ItemStack(Items.BLAZE_POWDER, 2));
    }

    public CrusherBlockEntity(BlockPos pos, BlockState state) {
        super(Mains113aBlockEntities.CRUSHER, pos, state);
    }

    @Override
    public double ratedAmps() { return 7.0; }

    @Override
    public double minVoltage() { return 180.0; }

    public static void tick(World world, BlockPos pos, BlockState state, CrusherBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 40 != 0) return;
        boolean on = be.refreshPower(world, pos);
        if (!on) return;
        if (be.crushOnce(world, pos)) be.countWork();
    }

    private boolean crushOnce(World world, BlockPos pos) {
        for (Direction d : Direction.values()) {
            if (!(world.getBlockEntity(pos.offset(d)) instanceof Inventory inv)) continue;
            for (int i = 0; i < inv.size(); i++) {
                ItemStack input = inv.getStack(i);
                if (input.isEmpty()) continue;
                ItemStack template = TABLE.get(input.getItem());
                if (template == null) continue;
                ItemStack out = template.copy();
                if (Mains113aUtil.insertIntoNeighbor(world, pos, out)) {
                    input.decrement(1);
                    inv.markDirty();
                    return true;
                }
                return false;
            }
        }
        return false;
    }
}

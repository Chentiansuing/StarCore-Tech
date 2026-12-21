package com.owner.techdemo.mains113a.entity;

import com.owner.techdemo.mains113a.Mains113aBlockEntities;
import com.owner.techdemo.mains113a.Mains113aUtil;
import net.minecraft.block.BlockState;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class ElectricFurnaceBlockEntity extends Mains113aBlockEntity {
    public ElectricFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(Mains113aBlockEntities.ELECTRIC_FURNACE, pos, state);
    }

    @Override
    public double ratedAmps() { return 10.0; }

    @Override
    public double minVoltage() { return 180.0; }

    public static void tick(World world, BlockPos pos, BlockState state, ElectricFurnaceBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        boolean on = be.refreshPower(world, pos);
        if (!on) return;
        if (be.smeltOnce(world, pos)) {
            be.countWork();
        }
    }

    private boolean smeltOnce(World world, BlockPos pos) {
        for (Direction d : Direction.values()) {
            if (!(world.getBlockEntity(pos.offset(d)) instanceof Inventory inv)) continue;
            for (int i = 0; i < inv.size(); i++) {
                ItemStack input = inv.getStack(i);
                if (input.isEmpty()) continue;
                ItemStack out = Mains113aUtil.smeltOutput(world, input);
                if (out.isEmpty()) continue;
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

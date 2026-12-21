package com.owner.techdemo.mains113a.entity;

import com.owner.techdemo.mains113a.Mains113aBlockEntities;
import com.owner.techdemo.mains113a.Mains113aBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class FridgeBlockEntity extends Mains113aBlockEntity {
    public FridgeBlockEntity(BlockPos pos, BlockState state) {
        super(Mains113aBlockEntities.FRIDGE, pos, state);
    }

    @Override
    public double ratedAmps() { return 6.0; }

    @Override
    public double minVoltage() { return 180.0; }

    @Override
    protected void onActiveChanged(World world, BlockPos pos) {
        BlockState s = world.getBlockState(pos);
        if (s.getBlock() == Mains113aBlocks.FRIDGE) {
            BlockState ns = s.with(Mains113aBlocks.FridgeBlock.COOLING, active);
            if (ns != s) world.setBlockState(pos, ns);
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, FridgeBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        boolean on = be.refreshPower(world, pos);
        if (!on) return;
        int changed = 0;
        for (int dx = -2; dx <= 2 && changed < 4; dx++) {
            for (int dy = -1; dy <= 2 && changed < 4; dy++) {
                for (int dz = -2; dz <= 2 && changed < 4; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    BlockPos p = pos.add(dx, dy, dz);
                    BlockState s = world.getBlockState(p);
                    if (s.isOf(Blocks.WATER) && s.getFluidState().isStill()) {
                        world.setBlockState(p, Blocks.ICE.getDefaultState());
                        changed++;
                    }
                }
            }
        }
        if (changed > 0) be.countWork();
    }
}

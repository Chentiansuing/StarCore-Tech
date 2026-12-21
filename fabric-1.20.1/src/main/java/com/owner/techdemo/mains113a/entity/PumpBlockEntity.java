package com.owner.techdemo.mains113a.entity;

import com.owner.techdemo.mains113a.Mains113aBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PumpBlockEntity extends Mains113aBlockEntity {
    public PumpBlockEntity(BlockPos pos, BlockState state) {
        super(Mains113aBlockEntities.PUMP, pos, state);
    }

    @Override
    public double ratedAmps() { return 3.0; }

    @Override
    public double minVoltage() { return 150.0; }

    public static void tick(World world, BlockPos pos, BlockState state, PumpBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 40 != 0) return;
        boolean on = be.refreshPower(world, pos);
        if (!on) return;
        int changed = 0;
        for (int dx = -3; dx <= 3 && changed < 12; dx++) {
            for (int dy = -2; dy <= 2 && changed < 12; dy++) {
                for (int dz = -3; dz <= 3 && changed < 12; dz++) {
                    BlockPos p = pos.add(dx, dy, dz);
                    BlockState s = world.getBlockState(p);
                    if (!s.isOf(Blocks.FARMLAND)) continue;
                    if (s.get(FarmlandBlock.MOISTURE) < 7) {
                        world.setBlockState(p, s.with(FarmlandBlock.MOISTURE, 7));
                        changed++;
                    }
                }
            }
        }
        if (changed > 0) be.countWork();
    }
}

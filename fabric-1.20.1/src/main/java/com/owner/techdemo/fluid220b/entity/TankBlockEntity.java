package com.owner.techdemo.fluid220b.entity;

import com.owner.techdemo.fluid220b.Fluid220bBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

/** 储液罐：16,000 mB，六向连通，提供 +100 kPa 静压。 */
public class TankBlockEntity extends FluidMachineBlockEntity {
    public TankBlockEntity(BlockPos pos, BlockState state) {
        super(Fluid220bBlockEntities.TANK, pos, state);
    }

    @Override public double ratedAmps() { return 0.0; }
    @Override public double minVoltage() { return 0.0; }
    @Override public int capacityMb() { return 16000; }
    @Override public double pressureBoost() { return 100.0; }

    public double fillRatio() { return (double) amountMb / capacityMb(); }
}

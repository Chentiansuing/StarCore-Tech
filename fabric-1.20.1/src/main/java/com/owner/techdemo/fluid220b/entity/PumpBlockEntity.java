package com.owner.techdemo.fluid220b.entity;

import com.owner.techdemo.fluid220b.Fluid220b;
import com.owner.techdemo.fluid220b.Fluid220bBlockEntities;
import com.owner.techdemo.fluid220b.FluidGrid;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 电动泵：3A / ≥100V，从相邻水源（水/岩浆静水）吸入并给管网 +220 kPa 增压。 */
public class PumpBlockEntity extends FluidMachineBlockEntity {
    public PumpBlockEntity(BlockPos pos, BlockState state) {
        super(Fluid220bBlockEntities.PUMP, pos, state);
    }

    @Override public double ratedAmps() { return 3.0; }
    @Override public double minVoltage() { return 100.0; }
    @Override public int capacityMb() { return 2000; }
    @Override public double pressureBoost() { return 220.0; }

    public static void tick(World world, BlockPos pos, BlockState state, PumpBlockEntity be) {
        if (world.isClient || world.getTime() % 10 != 0) return;
        if (!be.refreshPower(world, pos)) return;
        be.lastPressure = FluidGrid.at(world, pos).peakPressure;
        if (be.amountMb >= 1000) return;
        for (Direction d : Direction.values()) {
            String id = Fluid220b.fromBlock(world.getBlockState(pos.offset(d)));
            if (id.isEmpty()) continue;
            int put = be.fillSide(world, pos, d, id, 1000 - be.amountMb);
            if (put > 0) be.countWork();
            break;
        }
    }
}

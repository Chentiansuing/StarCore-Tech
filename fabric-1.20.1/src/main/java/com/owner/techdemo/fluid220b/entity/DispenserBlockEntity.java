package com.owner.techdemo.fluid220b.entity;

import com.owner.techdemo.fluid220b.Fluid220bBlockEntities;
import com.owner.techdemo.fluid220b.FluidGrid;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 灌装机：3A / ≥100V，自动把管网流体灌入相邻储液罐；手持空桶右键可装水/岩浆/牛奶。 */
public class DispenserBlockEntity extends FluidMachineBlockEntity {
    public DispenserBlockEntity(BlockPos pos, BlockState state) {
        super(Fluid220bBlockEntities.DISPENSER, pos, state);
    }

    @Override public double ratedAmps() { return 3.0; }
    @Override public double minVoltage() { return 100.0; }
    @Override public boolean uniformSides() { return false; }

    public static void tick(World world, BlockPos pos, BlockState state, DispenserBlockEntity be) {
        if (world.isClient || world.getTime() % 20 != 0) return;
        if (!be.refreshPower(world, pos)) return;
        FluidGrid.Grid g = FluidGrid.at(world, pos);
        be.lastPressure = g.peakPressure;
        if (g.fluid.isEmpty() || g.peakPressure < 60.0) return;
        for (Direction d : Direction.values()) {
            if (!(world.getBlockEntity(pos.offset(d)) instanceof TankBlockEntity tank)) continue;
            int taken = g.consume(world, g.fluid, 1000);
            if (taken <= 0) break;
            int put = tank.fillSide(world, pos.offset(d), d.getOpposite(), g.fluid, taken);
            if (put > 0) be.countWork();
            break;
        }
    }
}

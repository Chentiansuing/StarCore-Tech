package com.owner.techdemo.fluid220b.entity;

import com.owner.techdemo.fluid220b.Fluid220b;
import com.owner.techdemo.fluid220b.Fluid220bBlockEntities;
import com.owner.techdemo.fluid220b.Fluid220bBlocks;
import com.owner.techdemo.fluid220b.FluidGrid;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 蒸汽轮机：背面进高压蒸汽 500 mB/20tick（≥150 kPa），发电 220V·8A 并输出红石 15。 */
public class TurbineBlockEntity extends FluidMachineBlockEntity {
    public TurbineBlockEntity(BlockPos pos, BlockState state) {
        super(Fluid220bBlockEntities.TURBINE, pos, state);
    }

    @Override public double ratedAmps() { return 0.0; }
    @Override public double minVoltage() { return 0.0; }
    @Override public boolean uniformSides() { return false; }

    private Direction inputSide(World world, BlockPos pos) {
        BlockState s = world.getBlockState(pos);
        Direction f = s.contains(Fluid220bBlocks.ConverterBlock.FACING)
                ? s.get(Fluid220bBlocks.ConverterBlock.FACING) : Direction.NORTH;
        return f.getOpposite();
    }

    @Override
    public boolean sideConducts(World world, BlockPos pos, Direction toward) {
        return toward == inputSide(world, pos);
    }

    @Override
    public String sideFluid(World world, BlockPos pos, Direction toward) {
        return toward == inputSide(world, pos) ? Fluid220b.STEAM : "";
    }

    @Override
    public double mainsSourceEmf(World world, BlockPos pos) {
        return enabled && active ? 220.0 : 0.0;
    }

    @Override
    public double mainsSourceAmps(World world, BlockPos pos) {
        return enabled && active ? 8.0 : 0.0;
    }

    public static void tick(World world, BlockPos pos, BlockState state, TurbineBlockEntity be) {
        if (world.isClient || world.getTime() % 20 != 0) return;
        Direction in = be.inputSide(world, pos);
        FluidGrid.Grid g = FluidGrid.at(world, pos.offset(in));
        boolean on = be.enabled && g.hasFluid(Fluid220b.STEAM) && g.peakPressure >= 150.0
                && g.consume(world, Fluid220b.STEAM, 500) == 500;
        if (on != be.active) {
            be.active = on;
            be.markDirty();
        }
        if (on) {
            be.lastPressure = g.peakPressure;
            be.countWork();
        }
    }
}

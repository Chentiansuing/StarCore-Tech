package com.owner.techdemo.fluid220b.entity;

import com.owner.techdemo.fluid220b.Fluid220b;
import com.owner.techdemo.fluid220b.Fluid220bBlockEntities;
import com.owner.techdemo.fluid220b.FluidGrid;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 蒸汽锅炉：10A / ≥180V，背面进水 1000 mB → 正面产出 1000 mB 高压蒸汽（+220 kPa）。 */
public class BoilerBlockEntity extends ConverterBlockEntity {
    public BoilerBlockEntity(BlockPos pos, BlockState state) {
        super(Fluid220bBlockEntities.BOILER, pos, state);
    }

    @Override public String inputFluid() { return Fluid220b.WATER; }
    @Override public String outputFluid() { return Fluid220b.STEAM; }
    @Override public double ratedAmps() { return 10.0; }
    @Override public double minVoltage() { return 180.0; }
    @Override public double pressureBoost() { return 220.0; }

    public static void tick(World world, BlockPos pos, BlockState state, BoilerBlockEntity be) {
        if (world.isClient || world.getTime() % 100 != 0) return;
        if (!be.refreshPower(world, pos)) return;
        be.lastPressure = FluidGrid.at(world, pos.offset(be.inputSide(world, pos))).peakPressure;
        if (be.intake(world, pos, 1000)) be.produce(1000);
    }
}

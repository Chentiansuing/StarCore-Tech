package com.owner.techdemo.fluid220b.entity;

import com.owner.techdemo.fluid220b.Fluid220b;
import com.owner.techdemo.fluid220b.Fluid220bBlockEntities;
import com.owner.techdemo.fluid220b.FluidGrid;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 冷凝器：2A / ≥100V，背面进蒸汽 1000 mB → 正面产出 1000 mB 水（闭环回收）。 */
public class CondenserBlockEntity extends ConverterBlockEntity {
    public CondenserBlockEntity(BlockPos pos, BlockState state) {
        super(Fluid220bBlockEntities.CONDENSER, pos, state);
    }

    @Override public String inputFluid() { return Fluid220b.STEAM; }
    @Override public String outputFluid() { return Fluid220b.WATER; }
    @Override public double ratedAmps() { return 2.0; }
    @Override public double minVoltage() { return 100.0; }
    @Override public double pressureBoost() { return 100.0; }

    public static void tick(World world, BlockPos pos, BlockState state, CondenserBlockEntity be) {
        if (world.isClient || world.getTime() % 100 != 0) return;
        if (!be.refreshPower(world, pos)) return;
        be.lastPressure = FluidGrid.at(world, pos.offset(be.inputSide(world, pos))).peakPressure;
        if (be.intake(world, pos, 1000)) be.produce(1000);
    }
}

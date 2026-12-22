package com.owner.techdemo.fluid220b.entity;

import com.owner.techdemo.fluid220b.Fluid220b;
import com.owner.techdemo.fluid220b.Fluid220bBlockEntities;
import com.owner.techdemo.fluid220b.FluidGrid;
import net.minecraft.block.BlockState;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 冷却塔：4A / ≥150V，背面进水 + 相邻容器冰块 1 个 → 正面产出 1000 mB 冷却液。 */
public class CoolerBlockEntity extends ConverterBlockEntity {
    public CoolerBlockEntity(BlockPos pos, BlockState state) {
        super(Fluid220bBlockEntities.COOLER, pos, state);
    }

    @Override public String inputFluid() { return Fluid220b.WATER; }
    @Override public String outputFluid() { return Fluid220b.COOLANT; }
    @Override public double ratedAmps() { return 6.0; }
    @Override public double minVoltage() { return 150.0; }
    @Override public double pressureBoost() { return 100.0; }

    public static void tick(World world, BlockPos pos, BlockState state, CoolerBlockEntity be) {
        if (world.isClient || world.getTime() % 100 != 0) return;
        if (!be.refreshPower(world, pos)) return;
        be.lastPressure = FluidGrid.at(world, pos.offset(be.inputSide(world, pos))).peakPressure;
        if (!hasAdjacentItem(world, pos, Items.ICE)) return;
        if (be.intake(world, pos, 1000) && consumeAdjacentItem(world, pos, Items.ICE)) be.produce(1000);
    }
}

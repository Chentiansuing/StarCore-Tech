package com.owner.techdemo.thermal301a.entity;

import com.owner.techdemo.thermal301a.Thermal301a;
import com.owner.techdemo.thermal301a.Thermal301aBlockEntities;
import com.owner.techdemo.thermal301a.ThermalGrid;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 蓄热器：20 kJ/°C（约 31,600 kJ 可用热容），岩浆桶右键注入 9000 kJ，六向导热。 */
public class HeatReservoirBlockEntity extends ThermalMachineBlockEntity {
    public static final double CAPACITY_KJ_PER_C = 20.0;

    public HeatReservoirBlockEntity(BlockPos pos, BlockState state) {
        super(Thermal301aBlockEntities.HEAT_RESERVOIR, pos, state, 0);
        heatCap = CAPACITY_KJ_PER_C;
    }

    @Override public double ratedAmps() { return 0.0; }
    @Override public double minVoltage() { return 0.0; }
    @Override public double sideTemperature(World world, BlockPos pos, Direction toward) { return temp; }

    public double storedKj() { return Math.max(0.0, temp - Thermal301a.AMBIENT) * heatCap; }

    public static void tick(World world, BlockPos pos, BlockState state, HeatReservoirBlockEntity be) {
        if (world.isClient || world.getTime() % 20 != 0) return;
        be.lastGridTemp = ThermalGrid.at(world, pos).temperatureAt(pos);
    }
}

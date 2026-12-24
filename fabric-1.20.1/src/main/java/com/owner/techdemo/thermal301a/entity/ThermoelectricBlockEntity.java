package com.owner.techdemo.thermal301a.entity;

import com.owner.techdemo.thermal301a.Thermal301aBlockEntities;
import com.owner.techdemo.thermal301a.ThermalGrid;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 热电发电机：热网 ≥350°C 时每 20 tick 抽 100 kJ，向市电输出 220 V · 6 A（塞贝克效应）。 */
public class ThermoelectricBlockEntity extends ThermalMachineBlockEntity {
    public ThermoelectricBlockEntity(BlockPos pos, BlockState state) {
        super(Thermal301aBlockEntities.THERMOELECTRIC, pos, state, 0);
    }

    @Override public double ratedAmps() { return 0.0; }
    @Override public double minVoltage() { return 0.0; }
    @Override public int outputSlot() { return -1; }

    @Override public double mainsSourceEmf(World world, BlockPos pos) { return active ? 220.0 : 0.0; }
    @Override public double mainsSourceAmps(World world, BlockPos pos) { return active ? 6.0 : 0.0; }

    public static void tick(World world, BlockPos pos, BlockState state, ThermoelectricBlockEntity be) {
        if (world.isClient || world.getTime() % 20 != 0) return;
        ThermalGrid.Grid g = ThermalGrid.at(world, pos);
        be.lastGridTemp = g.temperatureAt(pos);
        boolean on = be.enabled && be.lastGridTemp >= 350.0 && g.extract(world, 100.0) >= 99.0;
        if (on != be.active) { be.active = on; be.markDirty(); }
        if (on) be.countWork();
    }
}

package com.owner.techdemo.thermal301a.entity;

import com.owner.techdemo.thermal301a.Thermal301a;
import com.owner.techdemo.thermal301a.Thermal301aBlockEntities;
import com.owner.techdemo.thermal301a.ThermalGrid;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 高温计：实时读取热网温度，每 100°C 输出 1 级红石信号（0-15）。 */
public class PyrometerBlockEntity extends ThermalMachineBlockEntity {
    private int signal = 0;

    public PyrometerBlockEntity(BlockPos pos, BlockState state) {
        super(Thermal301aBlockEntities.PYROMETER, pos, state, 0);
    }

    public int getSignal() { return signal; }

    @Override public double ratedAmps() { return 0.0; }
    @Override public double minVoltage() { return 0.0; }

    public static void tick(World world, BlockPos pos, BlockState state, PyrometerBlockEntity be) {
        if (world.isClient || world.getTime() % 10 != 0) return;
        double t = ThermalGrid.at(world, pos).temperatureAt(pos);
        be.lastGridTemp = t;
        int s = (int) Math.round((t - Thermal301a.AMBIENT) / 100.0);
        s = Math.max(0, Math.min(15, s));
        if (s != be.signal) { be.signal = s; be.markDirty(); }
    }
}

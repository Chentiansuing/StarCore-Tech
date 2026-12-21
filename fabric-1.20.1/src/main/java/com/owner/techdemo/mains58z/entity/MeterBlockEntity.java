package com.owner.techdemo.mains58z.entity;

import com.owner.techdemo.mains58z.MainsBlockEntities;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.3 build58z — 电表：串联计量所在回路，累计电量（Wh，按 1 tick = 3.6s 时间压缩）、
 * 运行时长与实时电压/电流/功率。潜行右键清零。
 */
public class MeterBlockEntity extends BlockEntity {
    private static final int SAMPLE_TICKS = 5;
    private double energyWh = 0.0;
    private long runtime = 0;
    private double lastVoltage = 0.0;
    private double lastCurrent = 0.0;
    private double lastPower = 0.0;

    public MeterBlockEntity(BlockPos pos, BlockState state) {
        super(MainsBlockEntities.METER, pos, state);
    }

    public double getEnergyWh() { return energyWh; }
    public long getRuntime() { return runtime; }
    public double getLastVoltage() { return lastVoltage; }
    public double getLastCurrent() { return lastCurrent; }
    public double getLastPower() { return lastPower; }

    public void reset() {
        energyWh = 0.0;
        runtime = 0;
        markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, MeterBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % SAMPLE_TICKS != 0) return;
        MainsGrid.Grid g = MainsGrid.at(world, pos);
        double v = g.voltageAt(pos);
        double i = g.current;
        double p = v > 1.0 ? g.powerW : 0.0;
        if (v > 1.0 && i > 0.001) {
            be.energyWh += p * MainsGrid.HOURS_PER_TICK * SAMPLE_TICKS;
            be.runtime += SAMPLE_TICKS;
        }
        if (Math.abs(v - be.lastVoltage) > 0.05 || Math.abs(i - be.lastCurrent) > 0.01) {
            be.lastVoltage = v;
            be.lastCurrent = i;
            be.lastPower = p;
            be.markDirty();
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("energyWh", energyWh);
        nbt.putLong("runtime", runtime);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        energyWh = nbt.getDouble("energyWh");
        runtime = nbt.getLong("runtime");
    }
}

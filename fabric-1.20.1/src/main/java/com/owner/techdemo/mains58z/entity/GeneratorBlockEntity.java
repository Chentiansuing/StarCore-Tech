package com.owner.techdemo.mains58z.entity;

import com.owner.techdemo.mains58z.MainsBlockEntities;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.3 build58z — 交流发电机（市电电源）：烧燃料（煤/木炭/煤炭块）输出 220V / 16A。
 * 每次 / 固定 1600 tick（煤炭块 16000 tick），运行中每 10 tick 刷新负载统计。
 */
public class GeneratorBlockEntity extends BlockEntity {
    private int fuelTicks = 0;
    private boolean running = false;
    private double lastVoltage = 0.0;
    private double lastCurrent = 0.0;

    public GeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(MainsBlockEntities.GENERATOR, pos, state);
    }

    public boolean isRunning() { return running; }
    public int getFuelTicks() { return fuelTicks; }
    public double getLastVoltage() { return lastVoltage; }
    public double getLastCurrent() { return lastCurrent; }

    public void addFuel(int ticks) {
        fuelTicks = Math.min(200000, fuelTicks + ticks);
        markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, GeneratorBlockEntity be) {
        if (world.isClient) return;
        boolean was = be.running;
        if (be.fuelTicks > 0) {
            be.fuelTicks--;
            be.running = true;
        } else {
            be.running = false;
        }
        if (was != be.running) be.markDirty();
        if (be.running && world.getTime() % 10 == 0) {
            MainsGrid.Grid g = MainsGrid.at(world, pos);
            double v = g.voltageAt(pos);
            if (Math.abs(v - be.lastVoltage) > 0.01 || Math.abs(g.current - be.lastCurrent) > 0.01) {
                be.lastVoltage = v;
                be.lastCurrent = g.current;
                be.markDirty();
            }
        } else if (!be.running && be.lastCurrent != 0.0) {
            be.lastVoltage = 0.0;
            be.lastCurrent = 0.0;
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("fuelTicks", fuelTicks);
        nbt.putBoolean("running", running);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        fuelTicks = nbt.getInt("fuelTicks");
        running = nbt.getBoolean("running");
    }
}

package com.owner.techdemo.mains58z.entity;

import com.owner.techdemo.mains58z.MainsBlockEntities;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.3 build58z — 配电箱：统计所在回路（回路插座数、峰值电流、累计输出电量、负载率）。
 * 潜行右键清零统计。
 */
public class DistBoxBlockEntity extends BlockEntity {
    private double peakA = 0.0;
    private double deliveredWh = 0.0;
    private int circuits = 0;
    private double lastLoadRatio = 0.0;

    public DistBoxBlockEntity(BlockPos pos, BlockState state) {
        super(MainsBlockEntities.DISTBOX, pos, state);
    }

    public double getPeakA() { return peakA; }
    public double getDeliveredWh() { return deliveredWh; }
    public int getCircuits() { return circuits; }
    public double getLastLoadRatio() { return lastLoadRatio; }

    public void reset() {
        peakA = 0.0;
        deliveredWh = 0.0;
        markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, DistBoxBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        MainsGrid.Grid g = MainsGrid.at(world, pos);
        boolean changed = false;
        if (g.current > be.peakA + 0.01) { be.peakA = g.current; changed = true; }
        if (g.current > 0.001) { be.deliveredWh += g.powerW * MainsGrid.HOURS_PER_TICK * 20; changed = true; }
        if (g.socketCount != be.circuits) { be.circuits = g.socketCount; changed = true; }
        double ratio = g.supplyA > 0 ? Math.min(1.0, g.current / g.supplyA) : 0.0;
        if (Math.abs(ratio - be.lastLoadRatio) > 0.005) { be.lastLoadRatio = ratio; changed = true; }
        if (changed) be.markDirty();
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("peakA", peakA);
        nbt.putDouble("deliveredWh", deliveredWh);
        nbt.putInt("circuits", circuits);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        peakA = nbt.getDouble("peakA");
        deliveredWh = nbt.getDouble("deliveredWh");
        circuits = nbt.getInt("circuits");
    }
}

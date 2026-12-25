package com.owner.techdemo.a4space.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a4space.A4BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** 1.3 Alpha 4 — 卫星追踪屏：扫描在轨卫星并输出轨道读数与红石信号。 */
public final class SatelliteTrackerBlockEntity extends A4MachineBlockEntity {

    public static final double RATED_KW = 0.5;

    public int visibleCount = 0;
    public double bestAltKm = 0.0;
    public double bestSignal = 0.0;

    public SatelliteTrackerBlockEntity(BlockPos pos, BlockState state) {
        super(A4BlockEntities.SATELLITE_TRACKER, pos, state, 0);
    }

    @Override protected double ratedKw() { return RATED_KW; }

    public static void tick(World world, BlockPos pos, BlockState state, SatelliteTrackerBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        boolean power = be.gridReady();
        be.lastPowerKw = power ? RATED_KW : 0.0;
        if (!power || be.workTicks % 20 != 0) return;
        int count = 0;
        double alt = 0.0, best = 0.0;
        for (SatelliteEntity sat : sw.getEntitiesByClass(SatelliteEntity.class,
                new Box(pos).expand(96.0, 256.0, 96.0), s -> true)) {
            double dist = Math.hypot(sat.getX() - pos.getX(), sat.getZ() - pos.getZ());
            double sig = Units.clamp(1.0 - dist / 96.0, 0.0, 1.0);
            if (sig > 0.05) {
                count++;
                if (sig > best) { best = sig; alt = sat.orbitAltKm; }
            }
        }
        be.visibleCount = count;
        be.bestAltKm = alt;
        be.bestSignal = best;
    }

    public int signal() {
        return (int) Units.clamp(Math.round(visibleCount * 4 + bestSignal * 4), 0, 15);
    }

    @Override
    public String statusLine() { return report()[0]; }

    public String[] report() {
        return new String[] {
                "§b[卫星追踪屏] §7可见 §f" + visibleCount + " 颗 §7| 最近轨道 §f" + Units.fmt(bestAltKm, 1) + " km"
                        + " §7| 信号 §f" + Units.fmt(bestSignal * 100, 0) + "%",
                "§7提示：用 §f/starcoremain space satellites §7查看完整轨道要素与链路状态"
        };
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        visibleCount = nbt.getInt("visibleCount");
        bestAltKm = nbt.getDouble("bestAltKm");
        bestSignal = nbt.getDouble("bestSignal");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("visibleCount", visibleCount);
        nbt.putDouble("bestAltKm", bestAltKm);
        nbt.putDouble("bestSignal", bestSignal);
    }
}

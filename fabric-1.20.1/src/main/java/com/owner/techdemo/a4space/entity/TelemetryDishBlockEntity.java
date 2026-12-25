package com.owner.techdemo.a4space.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a4space.A4BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** 1.3 Alpha 4 — 地面测控天线：市电 4 kW，按距离与仰角建立卫星遥测链路。 */
public final class TelemetryDishBlockEntity extends A4MachineBlockEntity {

    public static final double RATED_KW = 4.0;
    public static final double RANGE_BLOCKS = 96.0;

    public int linkedCount = 0;
    public double bestSignal = 0.0;
    public int bandwidthKbps = 0;

    public TelemetryDishBlockEntity(BlockPos pos, BlockState state) {
        super(A4BlockEntities.TELEMETRY_DISH, pos, state, 0);
    }

    @Override protected double ratedKw() { return RATED_KW; }

    public static void tick(World world, BlockPos pos, BlockState state, TelemetryDishBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        boolean power = be.gridReady();
        be.lastPowerKw = power ? RATED_KW : 0.0;
        if (!power || be.workTicks % 20 != 0) return;
        int count = 0;
        double best = 0.0;
        for (SatelliteEntity sat : sw.getEntitiesByClass(SatelliteEntity.class,
                new Box(pos).expand(RANGE_BLOCKS, 256.0, RANGE_BLOCKS), s -> true)) {
            double dx = sat.getX() - pos.getX();
            double dz = sat.getZ() - pos.getZ();
            double dist = Math.hypot(dx, dz);
            double quality = Units.clamp(1.0 - dist / RANGE_BLOCKS, 0.0, 1.0);
            quality *= Units.clamp(1.0 - Math.abs(sat.getY() - pos.getY()) / 320.0, 0.2, 1.0);
            if (quality >= 0.12) {
                sat.linked = true;
                sat.linkTimer = 40;
                count++;
                best = Math.max(best, quality);
            }
        }
        be.linkedCount = count;
        be.bestSignal = best;
        be.bandwidthKbps = (int) Math.round(count * 64.0 * best);
    }

    public int signal() {
        return (int) Units.clamp(Math.round(linkedCount * 3 + bestSignal * 3), 0, 15);
    }

    public String statusLine() {
        return "§b[地面测控天线] §7电耗 §f" + Units.power(lastPowerKw)
                + " §7| 链路卫星 §f" + linkedCount
                + " §7| 信号质量 §f" + Units.fmt(bestSignal * 100, 0) + "%"
                + " §7| 带宽 §f" + bandwidthKbps + " kbps";
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        linkedCount = nbt.getInt("linkedCount");
        bestSignal = nbt.getDouble("bestSignal");
        bandwidthKbps = nbt.getInt("bandwidthKbps");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("linkedCount", linkedCount);
        nbt.putDouble("bestSignal", bestSignal);
        nbt.putInt("bandwidthKbps", bandwidthKbps);
    }
}

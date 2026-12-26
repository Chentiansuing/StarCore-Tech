package com.owner.techdemo.a6semiconductor.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a6semiconductor.A6BlockEntities;
import com.owner.techdemo.a6semiconductor.A6Semiconductor;
import com.owner.techdemo.a6semiconductor.SemiconductorMechanics;
import com.owner.techdemo.fluid220b.FluidNode;
import com.owner.techdemo.thermal301a.Thermal301a;
import com.owner.techdemo.thermal301a.ThermalNode;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 6 — 液冷分配歧管（接入 220b 冷却液网 + 301a 热网）。
 *
 * <p>逐 tick 真实消耗冷却液（1 L/min = 60 mB/tick，1 tick = 3.6 s），按
 * Q = ṁ·c_p·ΔT 从邻接热网抽出热量（Q_max = ṁ·c_p·15 K·3.6 s），
 * 为邻接超算机柜提供有效流量；冷却液耗尽或市电掉闸时流量归零，机柜自动热降频。
 */
public final class CoolingManifoldBlockEntity extends A6MachineBlockEntity implements FluidNode, ThermalNode {

    public static final double RATED_KW = 0.8;
    public static final double[] FLOWS_LPM = { 1.0, 2.0, 4.0, 6.0 };
    public static final double MAX_DELTA_T = 15.0;
    public static final int CAPACITY_MB = 2048;

    public int flowIdx = 2; // 默认 4 L/min
    public int coolantMb = 0;
    public double liveFlowLpm = 0.0;
    public double lastDeltaT = 0.0;
    public double heatRejectedKj = 0.0;

    public CoolingManifoldBlockEntity(BlockPos pos, BlockState state) {
        super(A6BlockEntities.COOLING, pos, state, 0);
    }

    public double targetFlowLpm() { return FLOWS_LPM[(int) Units.clamp(flowIdx, 0, FLOWS_LPM.length - 1)]; }
    public void cycleFlow() { flowIdx = (flowIdx + 1) % FLOWS_LPM.length; markDirty(); }

    @Override protected double ratedKw() { return enabled ? RATED_KW : 0.0; }

    @Override public String sideFluid(World world, BlockPos pos, Direction toward) { return A6Semiconductor.FLUID_COOLANT; }
    @Override public int sideAmount(World world, BlockPos pos, Direction toward) { return coolantMb; }
    @Override public double sidePressure(World world, BlockPos pos, Direction toward) {
        return 40.0 + 140.0 * coolantMb / CAPACITY_MB;
    }
    @Override public int drainSide(World world, BlockPos pos, Direction toward, String id, int mb) {
        if (!A6Semiconductor.FLUID_COOLANT.equals(id)) return 0;
        int got = Math.min(mb, coolantMb);
        coolantMb -= got;
        if (got > 0) markDirty();
        return got;
    }
    @Override public int fillSide(World world, BlockPos pos, Direction toward, String id, int mb) {
        if (!A6Semiconductor.FLUID_COOLANT.equals(id)) return 0;
        int got = Math.min(mb, CAPACITY_MB - coolantMb);
        coolantMb += got;
        if (got > 0) markDirty();
        return got;
    }

    @Override public boolean thermalConducts(World world, BlockPos pos, Direction toward) { return true; }
    @Override public double sideTemperature(World world, BlockPos pos, Direction toward) { return Thermal301a.AMBIENT; }
    @Override public double thermalTemp() { return Thermal301a.AMBIENT + lastDeltaT; }
    @Override public double thermalCapacity() { return 0.0; }

    public static void tick(World world, BlockPos pos, BlockState state, CoolingManifoldBlockEntity be) {
        if (world.isClient || !(world instanceof net.minecraft.server.world.ServerWorld sw)) return;
        if (!be.gridReady()) {
            be.liveFlowLpm = 0.0;
            be.lastPowerKw = 0.0;
            be.lastDeltaT = 0.0;
            return;
        }
        double flow = be.targetFlowLpm();
        int needMb = Math.max(1, (int) Math.round(flow * 60.0)); // 1 L/min = 60 mB/tick
        int got = consumeFluid(sw, pos, A6Semiconductor.FLUID_COOLANT, needMb);
        if (got < needMb) {
            be.liveFlowLpm = flow * got / needMb;
            be.lastPowerKw = RATED_KW * got / needMb;
        } else {
            be.liveFlowLpm = flow;
            be.lastPowerKw = RATED_KW;
        }
        if (be.liveFlowLpm <= 0.001) {
            be.lastDeltaT = 0.0;
            return;
        }
        // Q_max (kJ/tick) = (L/min ÷ 60) × c_p × ΔT_max × 3.6 s / 1000
        double maxKj = (be.liveFlowLpm / 60.0) * SemiconductorMechanics.WATER_CP * MAX_DELTA_T * 3.6 / 1000.0;
        double drawn = drawHeat(sw, pos, maxKj);
        be.heatRejectedKj += drawn;
        double heatKw = drawn / 3.6;
        be.lastDeltaT = SemiconductorMechanics.liquidDeltaT(be.liveFlowLpm, heatKw);
        be.workTicks++;
        if (be.workTicks % 40 == 0) be.markDirty();
    }

    public String statusLine() {
        return "§b[液冷分配歧管] §7设定流量 §f" + Units.fmt(targetFlowLpm(), 1) + " L/min"
                + " §7| 实际 §f" + Units.fmt(liveFlowLpm, 2) + " L/min"
                + " §7| 冷却液 §f" + Units.volume(coolantMb)
                + " §7| 温升 §f" + Units.fmt(lastDeltaT, 2) + " K"
                + " §7| 排热 §f" + Units.energy(heatRejectedKj)
                + " §7| 功率 §f" + Units.power(lastPowerKw)
                + " §7| 右键切换流量";
    }

    @Override public int signal() {
        return (int) Units.clamp(Math.round(15.0 * liveFlowLpm / Math.max(0.1, targetFlowLpm())), 0, 15);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        flowIdx = (int) Units.clamp(nbt.getInt("flowIdx"), 0, FLOWS_LPM.length - 1);
        coolantMb = (int) Units.clamp(nbt.getInt("coolantMb"), 0, CAPACITY_MB);
        heatRejectedKj = nbt.getDouble("heatRejectedKj");
    }

    @Override public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("flowIdx", flowIdx);
        nbt.putInt("coolantMb", coolantMb);
        nbt.putDouble("heatRejectedKj", heatRejectedKj);
    }
}

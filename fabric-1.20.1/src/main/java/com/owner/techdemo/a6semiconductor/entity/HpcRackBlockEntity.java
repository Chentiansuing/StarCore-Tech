package com.owner.techdemo.a6semiconductor.entity;

import com.owner.techdemo.a3industry.A3Tech;
import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a6semiconductor.A6BlockEntities;
import com.owner.techdemo.a6semiconductor.A6Items;
import com.owner.techdemo.a6semiconductor.A6Semiconductor;
import com.owner.techdemo.a6semiconductor.SemiconductorMechanics;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 6 — 液冷超算机柜。
 *
 * <p>插入最多 4 颗带节点 NBT 的逻辑芯片，按 α·C·V²·f + I_leak·V 逐 tick 核算真实 IT 功耗；
 * 算力按晶体管数 × 2 FLOP/cycle × 频率计算；邻接液冷分配歧管提供的流量决定 ΔT = Q/(ṁ·c_p)，
 * 温升超 15 K 自动热降频，并向 301a 热网注入真实排热，无法靠空转凭空出算力。
 */
public final class HpcRackBlockEntity extends A6MachineBlockEntity {

    public static final double BASE_SYSTEM_KW = 0.18;
    public static final double[] FREQS_GHZ = { 1.5, 2.0, 2.5, 3.0 };
    public static final int TECH_IDX = 19; // a6s_hpc

    public int freqIdx = 2; // 2.5 GHz
    public double lastTflops = 0.0;
    public double lastDeltaT = 0.0;
    public double lastThrottle = 1.0;
    public double computeTflopsHours = 0.0;

    public HpcRackBlockEntity(BlockPos pos, BlockState state) {
        super(A6BlockEntities.HPC_RACK, pos, state, 4);
    }

    public double freqGhz() { return FREQS_GHZ[(int) Units.clamp(freqIdx, 0, FREQS_GHZ.length - 1)]; }

    public void cycleFreq() { freqIdx = (freqIdx + 1) % FREQS_GHZ.length; markDirty(); }

    @Override protected double ratedKw() { return enabled ? A6Semiconductor.RACK_MAX_IT_KW : 0.0; }

    /** 邻接液冷分配歧管提供的总流量 (L/min)。 */
    public double manifoldFlowLpm(World world) {
        if (world == null) return 0.0;
        double flow = 0.0;
        for (Direction d : Direction.values()) {
            if (world.getBlockEntity(pos.offset(d)) instanceof CoolingManifoldBlockEntity m
                    && m.enabled && m.gridReady()) flow += m.liveFlowLpm;
        }
        return flow;
    }

    /** 统计已插入芯片的真实功耗、算力与节点。 */
    public double[] chipTotals() {
        double powerW = 0.0;
        double tflops = 0.0;
        for (int i = 0; i < size(); i++) {
            ItemStack s = getStack(i);
            int node = A6Semiconductor.nodeOf(s);
            if (s.isOf(A6Items.LOGIC_CHIP) && node > 0) {
                powerW += SemiconductorMechanics.chipPowerW(node, A6Semiconductor.DIE_AREA_CM2, freqGhz(), 0.15);
                tflops += SemiconductorMechanics.chipPeakTflops(node, A6Semiconductor.DIE_AREA_CM2, freqGhz());
            }
        }
        return new double[] { powerW / 1000.0 + BASE_SYSTEM_KW, tflops };
    }

    public static void tick(World world, BlockPos pos, BlockState state, HpcRackBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        A3Tech tech = A3Tech.get(sw);
        if (!tech.has(TECH_IDX) || !be.gridReady()) {
            be.lastPowerKw = 0.0;
            be.lastTflops = 0.0;
            be.lastThrottle = 0.0;
            return;
        }
        double[] totals = be.chipTotals();
        boolean hasChip = false;
        for (int i = 0; i < be.size(); i++) if (be.getStack(i).isOf(A6Items.LOGIC_CHIP)) { hasChip = true; break; }
        if (!hasChip) {
            be.lastPowerKw = 0.0;
            be.lastTflops = 0.0;
            be.lastThrottle = 1.0;
            be.lastDeltaT = 0.0;
            return;
        }
        double itKw = Math.min(A6Semiconductor.RACK_MAX_IT_KW, totals[0]);
        double flow = be.manifoldFlowLpm(sw);
        double heatKw = itKw * 0.95;
        double dt = flow > 0.001 ? SemiconductorMechanics.liquidDeltaT(flow, heatKw) : 999.0;
        // ΔT ≤ 15 K 满载；超出按 15/ΔT 线性热降频；无液冷仅允许 20% 风冷负荷
        double throttle = flow > 0.001 ? Units.clamp(15.0 / Math.max(15.0, dt), 0.15, 1.0) : 0.20;
        double actualKw = itKw * throttle;
        double actualHeatKw = actualKw * 0.95;
        double heatKj = actualHeatKw * Units.HOURS_PER_TICK * Units.J_PER_KWH / 1000.0;
        double injected = dumpHeat(sw, pos, heatKj);
        // 热网吃不下的排热导致进一步热降频，杜绝凭空散热
        double heatOk = heatKj > 1e-9 ? Units.clamp(injected / heatKj, 0.0, 1.0) : 0.0;
        double finalThrottle = throttle * heatOk;
        be.lastPowerKw = itKw * finalThrottle;
        be.lastTflops = totals[1] * finalThrottle;
        be.lastDeltaT = dt;
        be.lastThrottle = finalThrottle;
        be.computeTflopsHours += be.lastTflops * Units.HOURS_PER_TICK;
        be.workTicks++;
        if (be.workTicks % 40 == 0) be.markDirty();
    }

    public String statusLine() {
        A3Tech tech = world instanceof ServerWorld sw ? A3Tech.get(sw) : null;
        double flow = manifoldFlowLpm(world);
        return "§b[液冷超算机柜] §7频率 §f" + Units.fmt(freqGhz(), 2) + " GHz"
                + " §7| IT 负载 §f" + Units.power(lastPowerKw)
                + " §7| 有效算力 §f" + Units.fmt(lastTflops, 2) + " TFLOPS"
                + " §7| 液冷 §f" + Units.fmt(flow, 2) + " L/min §7| ΔT §f"
                + (flow > 0.001 ? Units.fmt(lastDeltaT, 1) + " K" : "无冷却")
                + " §7| 降频系数 §f" + Units.fmt(lastThrottle * 100.0, 0) + " %"
                + " §7| 累计 §f" + Units.fmt(computeTflopsHours, 2) + " TFLOPS·h"
                + " §7| 科技 §f" + A3Tech.NAMES[TECH_IDX]
                + (tech == null || tech.has(TECH_IDX) ? " §a✔" : " §c✖")
                + " §7| 右键切换频率";
    }

    @Override public int signal() {
        return (int) Units.clamp(Math.round(lastThrottle * 15), 0, 15);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        freqIdx = (int) Units.clamp(nbt.getInt("freqIdx"), 0, FREQS_GHZ.length - 1);
        computeTflopsHours = nbt.getDouble("computeTflopsHours");
    }

    @Override public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("freqIdx", freqIdx);
        nbt.putDouble("computeTflopsHours", computeTflopsHours);
    }
}

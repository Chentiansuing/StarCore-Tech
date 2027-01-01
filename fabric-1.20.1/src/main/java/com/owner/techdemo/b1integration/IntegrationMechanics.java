package com.owner.techdemo.b1integration;

import com.owner.techdemo.a3industry.Units;

/**
 * 1.3 Beta 1 — 全域工业闭环工程物理（全部 SI 量纲，零玄学）。
 *
 * 覆盖：OEE 设备综合效率、约束理论瓶颈节拍、Little's Law 在制品、
 * M/M/c 排队与 Erlang C、PUE / FLOPS-per-W、卡诺余热回收、AGV 物流节拍与物料守恒。
 */
public final class IntegrationMechanics {

    /** 可用率 A = MTBF / (MTBF + MTTR)。 */
    public static double availability(double mtbfH, double mttrH) {
        if (mtbfH <= 0 || mttrH < 0) return 0;
        return mtbfH / (mtbfH + mttrH);
    }

    /** 性能比 P = 理想节拍 / 实际节拍。 */
    public static double performance(double idealCycleS, double actualCycleS) {
        if (idealCycleS <= 0 || actualCycleS <= 0) return 0;
        return Math.min(1.0, idealCycleS / actualCycleS);
    }

    /** OEE = A × P × Q。 */
    public static double oee(double mtbfH, double mttrH, double idealCycleS, double actualCycleS, double quality) {
        return availability(mtbfH, mttrH) * performance(idealCycleS, actualCycleS)
                * Units.clamp(quality, 0.0, 1.0);
    }

    /** 产线瓶颈节拍 T_b = max(T_i)（约束理论）。 */
    public static double bottleneckCycle(double[] cycleS) {
        double max = 0;
        for (double t : cycleS) if (t > max) max = t;
        return max;
    }

    /** 产线最大吞吐 λ_max = 60 / T_b (件/min)，乘 OEE 得有效吞吐。 */
    public static double lineThroughput(double[] cycleS, double efficiency) {
        double tb = bottleneckCycle(cycleS);
        return tb <= 0 ? 0 : (60.0 / tb) * Units.clamp(efficiency, 0.0, 1.0);
    }

    /** Little's Law：在制品 WIP L = λ × W（λ 件/s，W s）。 */
    public static double wip(double lambdaPerSec, double cycleS) {
        return Math.max(0, lambdaPerSec) * Math.max(0, cycleS);
    }

    /** Erlang C：M/M/c 系统中到达需排队等待的概率。 */
    public static double erlangC(double lambda, double mu, int c) {
        if (c <= 0 || mu <= 0 || lambda <= 0) return 0;
        double a = lambda / mu; // 话务量 (Erlang)
        if (a >= c) return 1.0; // 不稳定，队列无限增长
        double sum = 0;
        double term = 1;
        for (int n = 0; n < c; n++) {
            if (n > 0) term *= a / n;
            sum += term;
        }
        double last = term * a / c; // a^c / c!
        double p0inv = sum + last / (1.0 - a / c);
        return (last / (1.0 - a / c)) / p0inv;
    }

    /** M/M/c 平均排队等待时间 W_q = C·(c·μ) / (c·μ − λ)² /(c·μ) 标准 Erlang C 形式 (s)。 */
    public static double queueWaitS(double lambda, double mu, int c) {
        if (c <= 0 || mu <= 0 || lambda <= 0 || lambda >= c * mu) return Double.POSITIVE_INFINITY;
        double pc = erlangC(lambda, mu, c);
        return pc / (c * mu - lambda);
    }

    /** 算力能效 (TFLOPS/kW)。 */
    public static double flopsPerKw(double tflops, double kw) {
        return kw <= 0 ? 0 : tflops / kw;
    }

    /** 数据中心 PUE = 总输入功率 / IT 负载功率。 */
    public static double pue(double itKw, double totalKw) {
        return itKw <= 0 ? Double.POSITIVE_INFINITY : totalKw / itKw;
    }

    /** 卡诺余热发电：Q_in (kJ)，T_hot / T_cold (K)，η_actual = 0.28 × (1 − T_cold/T_hot)。 */
    public static double heatRecoveryKwh(double qInKj, double tHotK, double tColdK) {
        if (qInKj <= 0 || tHotK <= tColdK || tColdK <= 0) return 0;
        double eta = B1Integration.HRE_CARNOT_FRACTION * (1.0 - tColdK / tHotK);
        return qInKj * eta / 3600.0;
    }

    /** AGV 往返物流周期 T = 2d/v + t_load + t_unload (s)。 */
    public static double agvCycleS(double distanceM, double speedMps, double loadS, double unloadS) {
        if (speedMps <= 0) return Double.POSITIVE_INFINITY;
        return 2.0 * distanceM / speedMps + loadS + unloadS;
    }

    /** 液冷换热 Q = ṁ·c_p·ΔT (kW)，ṁ 单位 kg/s。 */
    public static double coolantHeatKw(double flowLpm, double deltaT) {
        double massFlow = flowLpm / 60.0 * B1Integration.COOLANT_RHO;
        return massFlow * B1Integration.COOLANT_CP * deltaT;
    }

    /** 物料守恒残差：输入 − (输出 + 在制品增量 + 报废)。 */
    public static double massBalance(double input, double output, double wipDelta, double scrap) {
        return input - output - wipDelta - scrap;
    }

    public static String[] constants() {
        return new String[] {
                "§b=== Beta 1 全域工业闭环 · SI 工程常数 ===",
                "§7OEE §f= A×P×Q §7| A=MTBF/(MTBF+MTTR) §7| P=理想节拍/实际节拍 §7| Q=良率",
                "§7约束理论 §fT_b=max(T_i) §7| λ_max=60/T_b 件/min §7| Little's Law §fL=λ·W",
                "§7M/M/c 排队 §fErlang C §7| 稳定条件 §fλ<c·μ",
                "§7能效 §fPUE=P_total/P_IT §7| FLOPS/W=N_MAC·2f/P",
                "§7余热回收 §fη=0.28·(1−T_c/T_h) §7| 液冷 §fQ=ṁ·c_p·ΔT (c_p=3.9 kJ/(kg·K))",
                "§7AGV §fv=" + Units.fmt(B1Integration.AGV_SPEED) + " m/s §7| 电芯 §f"
                        + Units.kwh(B1Integration.AGV_BATTERY_KWH) + " §7| OHT §f"
                        + Units.fmt(B1Integration.OHT_SPEED) + " m/s"
        };
    }

    public static String[] oeeReport(double mtbfH, double mttrH, double idealS, double actualS, double quality) {
        double a = availability(mtbfH, mttrH);
        double p = performance(idealS, actualS);
        double o = oee(mtbfH, mttrH, idealS, actualS, quality);
        return new String[] {
                "§b=== OEE 设备综合效率 ===",
                "§7可用率 A §f" + pct(a) + " §7(MTBF " + Units.fmt(mtbfH) + " h / MTTR " + Units.fmt(mttrH) + " h)",
                "§7性能比 P §f" + pct(p) + " §7(理想 " + Units.fmt(idealS) + " s / 实际 " + Units.fmt(actualS) + " s)",
                "§7良率 Q §f" + pct(quality) + " §7→ §aOEE §f" + pct(o)
        };
    }

    public static String[] lineReport(double[] cycles, double efficiency, double lambdaPerSec) {
        double tb = bottleneckCycle(cycles);
        double maxRate = lineThroughput(cycles, efficiency);
        double wip = wip(lambdaPerSec, tb);
        return new String[] {
                "§b=== 产线瓶颈与在制品（约束理论）===",
                "§7瓶颈节拍 T_b §f" + Units.fmt(tb) + " s/件 §7| 理论上限 §f" + Units.fmt(60.0 / tb) + " 件/min",
                "§7OEE 修正吞吐 §f" + Units.fmt(maxRate) + " 件/min",
                "§7Little's Law §fL=λ·W §7| λ=" + Units.fmt(lambdaPerSec) + " 件/s, W=" + Units.fmt(tb)
                        + " s → WIP §f" + Units.fmt(wip) + " 件"
        };
    }

    public static String[] queueReport(double lambda, double mu, int c) {
        double pc = erlangC(lambda, mu, c);
        double wait = queueWaitS(lambda, mu, c);
        boolean stable = lambda < c * mu;
        return new String[] {
                "§b=== 超算集群 M/M/c 排队 ===",
                "§7到达率 λ §f" + Units.fmt(lambda) + " job/s §7| 单节点服务率 μ §f" + Units.fmt(mu) + " job/s §7| 节点 §f" + c,
                "§7话务强度 ρ §f" + Units.fmt(lambda / Math.max(1e-9, c * mu)) + " §7| 系统 §f" + (stable ? "§a稳定" : "§c过载(队列发散)"),
                "§7Erlang C 等待概率 §f" + pct(pc) + " §7| 平均排队 §f"
                        + (Double.isFinite(wait) ? Units.fmt(wait) + " s" : "∞")
        };
    }

    public static String[] energyReport(double itKw, double totalKw, double tflops, double qRecoveryKj, double tHotC) {
        double pue = pue(itKw, totalKw);
        double eta = flopsPerKw(tflops, totalKw);
        double kwh = heatRecoveryKwh(qRecoveryKj, tHotC + 273.15, B1Integration.AMBIENT_K);
        return new String[] {
                "§b=== 全域能效与余热回收 ===",
                "§7IT 负载 §f" + Units.power(itKw) + " §7| 总输入 §f" + Units.power(totalKw) + " §7| §aPUE §f" + Units.fmt(pue),
                "§7算力能效 §f" + Units.fmt(eta) + " TFLOPS/kW",
                "§7余热 §f" + Units.fmt(qRecoveryKj) + " kJ @ " + Units.fmt(tHotC) + " °C §7→ 发电 §f" + Units.kwh(kwh)
        };
    }

    /** 比率转百分比显示。 */
    public static String pct(double ratio) { return Units.fmt(ratio * 100.0) + "%"; }

    private IntegrationMechanics() {}
}

package com.owner.techdemo.pr5utility;

import java.util.Locale;

/**
 * 1.3 Prerelease 5 — 化工单元、仓储物流与输配电真实 SI 工程物理。
 * 全部公式采用 SI 单位，零魔法、零奇幻、零玄学。
 *
 * 标记规则：
 *   - 温度 K，压力 Pa，流量 m³/s 或 kg/s，功率 W，电压 V，电流 A
 *   - 化工：Arrhenius / CSTR 停留时间 / LMTD / 泵 affinity / 多变压缩 / Fenske
 *   - 仓储：堆垛机循环 / AGV 往返节拍 / 分拣能力 / 存储密度
 *   - 电气：变压器损耗 / 无功补偿 / 功率因数 / 短路电流 / 柴油热效率
 */
public final class Pr5Mechanics {

    public static final double R_GAS = 8.314462618;          // J/(mol·K)
    public static final double G = 9.80665;                  // m/s²
    public static final double RHO_WATER = 1000.0;           // kg/m³
    public static final double CP_WATER = 4186.0;            // J/(kg·K)
    public static final double H_FG_WATER = 2_257_000.0;     // J/kg (100 °C)
    public static final double LHV_DIESEL = 42_700_000.0;    // J/kg
    public static final double LHV_NATGAS = 50_000_000.0;    // J/kg
    public static final double NOMINAL_V = 380.0;            // V 三相线电压
    public static final double SQRT3 = Math.sqrt(3.0);

    // 化工设计基准
    public static final double REACTOR_VOL_M3 = 2.5;
    public static final double REACTOR_FLOW_M3S = 0.0025;
    public static final double REACTOR_EA = 68_000.0;        // J/mol
    public static final double REACTOR_A = 4.2e6;            // 1/s
    public static final double REACTOR_T_K = 353.15;         // 80 °C
    public static final double UA_WK = 1850.0;               // W/K 管壳换热器
    public static final double PUMP_HEAD_M = 24.0;
    public static final double PUMP_FLOW_M3S = 0.012;
    public static final double PUMP_EFF = 0.76;
    public static final double COMP_EFF = 0.82;
    public static final double COMP_POLY_N = 1.32;
    public static final double COMP_IN_T_K = 298.15;
    public static final double COMP_P1_KPA = 101.325;
    public static final double COMP_P2_KPA = 810.6;          // 8 bar abs

    // 仓储设计基准
    public static final double ASRS_VX = 2.4;                // m/s 水平
    public static final double ASRS_VZ = 0.9;                // m/s 垂直
    public static final double ASRS_HANDLING_S = 6.5;        // s 取放
    public static final double AGV_SPEED = 1.4;              // m/s
    public static final double AGV_DIST_M = 26.0;
    public static final double AGV_LOAD_S = 8.0;
    public static final double AGV_UNLOAD_S = 7.0;
    public static final double SORTER_V = 1.8;              // m/s
    public static final double SORTER_PITCH = 0.65;          // m

    // 输配电设计基准
    public static final double DIESEL_KW = 160.0;
    public static final double DIESEL_BSFCKG_KWH = 0.212;    // kg/kWh
    public static final double XFMR_RATED_KVA = 630.0;
    public static final double XFMR_CU_LossW = 5800.0;       // 额定铜损
    public static final double XFMR_FE_LossW = 960.0;        // 铁损
    public static final double PF_TARGET = 0.95;
    public static final double GRID_Z_OHM = 0.042;           // 短路阻抗

    /** Arrhenius 反应速率常数 k = A·exp(−Ea/(R·T))，1/s。 */
    public static double arrhenius(double preExp, double eaJmol, double tempK) {
        return tempK <= 1e-6 ? 0.0 : preExp * Math.exp(-eaJmol / (R_GAS * tempK));
    }

    /** CSTR 停留时间 τ = V/q̇，s。 */
    public static double residenceTime(double volumeM3, double flowM3s) {
        return flowM3s <= 1e-9 ? 0.0 : volumeM3 / flowM3s;
    }

    /** 一级反应 CSTR 稳态转化率 X = kτ/(1+kτ)。 */
    public static double conversion(double kPerS, double tauS) {
        double kt = kPerS * tauS;
        return kt <= 0 ? 0.0 : kt / (1.0 + kt);
    }

    /** 对数平均温差 LMTD，K。 */
    public static double lmtd(double dt1K, double dt2K) {
        if (dt1K <= 1e-9 || dt2K <= 1e-9) return 0.0;
        if (Math.abs(dt1K - dt2K) < 1e-6) return dt1K;
        return (dt1K - dt2K) / Math.log(dt1K / dt2K);
    }

    /** 换热器热负荷 Q = U·A·ΔT_lm，W。 */
    public static double exchangerW(double uWm2K, double areaM2, double dt1K, double dt2K) {
        return uWm2K * areaM2 * lmtd(dt1K, dt2K);
    }

    /** 泵扬程 H = Δp/(ρg) + Δv²/(2g) + Δz，m。 */
    public static double pumpHeadM(double deltaPKpa, double rhoKgM3, double dvMs, double dzM) {
        return deltaPKpa * 1000.0 / (rhoKgM3 * G) + dvMs * dvMs / (2.0 * G) + dzM;
    }

    /** 泵轴功率 P = ρ·g·q̇·H / η，W。 */
    public static double pumpShaftW(double rhoKgM3, double flowM3s, double headM, double eff) {
        return eff <= 1e-6 ? 0.0 : rhoKgM3 * G * flowM3s * headM / eff;
    }

    /** 离心泵相似定律：转速比 → 流量/扬程/功率比。 */
    public static double affinityFlow(double baseFlow, double nRatio) { return baseFlow * nRatio; }
    public static double affinityHead(double baseHead, double nRatio) { return baseHead * nRatio * nRatio; }
    public static double affinityPower(double basePower, double nRatio) { return basePower * nRatio * nRatio * nRatio; }

    /** 气体多变压缩比功 w = n/(n−1)·R·T₁·[(p₂/p₁)^((n−1)/n) − 1]，J/kg。 */
    public static double compressorWorkJkg(double polyN, double rSpecific, double t1K, double ratio) {
        if (polyN <= 1.0001 || ratio <= 1.0) return 0.0;
        return polyN / (polyN - 1.0) * rSpecific * t1K
                * (Math.pow(ratio, (polyN - 1.0) / polyN) - 1.0);
    }

    /** 压缩机轴功率 P = ṁ·w/η_m，W。 */
    public static double compressorShaftW(double massFlowKgS, double workJkg, double eff) {
        return eff <= 1e-6 ? 0.0 : massFlowKgS * workJkg / eff;
    }

    /** Fenske 最少理论板数 N_min = ln[(x_D/(1−x_D))·((1−x_B)/x_B)] / ln α。 */
    public static double fenskeStages(double xd, double xb, double alpha) {
        if (xd <= 0 || xd >= 1 || xb <= 0 || xb >= 1 || alpha <= 1.0001) return 0.0;
        return Math.log((xd / (1.0 - xd)) * ((1.0 - xb) / xb)) / Math.log(alpha);
    }

    /** 冷却塔蒸发量 ṁ_e = Q/h_fg，kg/s。 */
    public static double evaporationKgS(double heatW, double hfgJkg) {
        return hfgJkg <= 1e-6 ? 0.0 : heatW / hfgJkg;
    }

    /** 储罐充装时间 t = V/q̇，s。 */
    public static double fillTimeS(double volumeM3, double flowM3s) {
        return flowM3s <= 1e-9 ? 0.0 : volumeM3 / flowM3s;
    }

    /** 堆垛机单循环时间 t_c = 2·max(H/v_z, L/v_x) + t_h，s。 */
    public static double stackerCycleS(double heightM, double lengthM, double vx, double vz, double handlingS) {
        double t = 2.0 * Math.max(vz <= 1e-6 ? 0 : heightM / vz, vx <= 1e-6 ? 0 : lengthM / vx) + handlingS;
        return Math.max(handlingS, t);
    }

    /** AGV 往返节拍 t = 2d/v + t_load + t_unload，s。 */
    public static double agvCycleS(double distM, double speedMs, double loadS, double unloadS) {
        return speedMs <= 1e-6 ? 0.0 : 2.0 * distM / speedMs + loadS + unloadS;
    }

    /** 分拣机能力 Q = 3600·v/p·η，件/h。 */
    public static double sorterThroughput(double speedMs, double pitchM, double eff) {
        return pitchM <= 1e-6 ? 0.0 : 3600.0 * speedMs / pitchM * eff;
    }

    /** 立体货架库容 = 层数 × 列数 × 排数 × 每格托盘数。 */
    public static double asrsCapacity(int levels, int bays, int rows, int perCell) {
        return (double) levels * bays * rows * perCell;
    }

    /** 变压器变比 V₂/V₁ = N₂/N₁。 */
    public static double transformerRatio(int turnsPrimary, int turnsSecondary) {
        return turnsPrimary <= 0 ? 0.0 : (double) turnsSecondary / turnsPrimary;
    }

    /** 变压器负载铜损 P_cu = P_cu,rated·(S/S_rated)²，W。 */
    public static double copperLossW(double ratedCopperW, double loadKva, double ratedKva) {
        double r = ratedKva <= 1e-6 ? 0 : loadKva / ratedKva;
        return ratedCopperW * r * r;
    }

    /** 功率因数 cosφ = P/√(P²+Q²)。 */
    public static double powerFactor(double kw, double kvar) {
        double d = Math.hypot(kw, kvar);
        return d <= 1e-9 ? 1.0 : kw / d;
    }

    /** 无功补偿容量 Q_c = P·(tanφ₁ − tanφ₂)，kvar。 */
    public static double reactiveCompKvar(double kw, double pfBefore, double pfAfter) {
        double t1 = Math.tan(Math.acos(Math.max(0.01, Math.min(0.9999, pfBefore))));
        double t2 = Math.tan(Math.acos(Math.max(0.01, Math.min(0.9999, pfAfter))));
        return Math.max(0.0, kw * (t1 - t2));
    }

    /** 三相有功功率 P = √3·V·I·cosφ，W。 */
    public static double threePhaseW(double lineV, double lineA, double pf) {
        return SQRT3 * lineV * lineA * pf;
    }

    /** 三相短路电流 I_k = V / (√3·Z_k)，A。 */
    public static double shortCircuitA(double lineV, double impedanceOhm) {
        return impedanceOhm <= 1e-9 ? 0.0 : lineV / (SQRT3 * impedanceOhm);
    }

    /** 线路压降 ΔV = √3·I·L·(R·cosφ + X·sinφ)，V。 */
    public static double voltageDropV(double lineA, double lengthM, double rOhmM, double xOhmM, double pf) {
        double phi = Math.acos(Math.max(0.0, Math.min(1.0, pf)));
        return SQRT3 * lineA * lengthM * (rOhmM * Math.cos(phi) + xOhmM * Math.sin(phi));
    }

    /** 柴油机组有效热效率 η = P_e/(ṁ_f·LHV)。 */
    public static double dieselEfficiency(double powerKw, double fuelKgH) {
        double fuelKgS = fuelKgH / 3600.0;
        return fuelKgS <= 1e-9 ? 0.0 : powerKw * 1000.0 / (fuelKgS * LHV_DIESEL);
    }

    /** 柴油机组燃油消耗率 BSFC = ṁ_f/P_e，g/kWh。 */
    public static double bsfcGkwh(double powerKw, double fuelKgH) {
        return powerKw <= 1e-9 ? 0.0 : fuelKgH * 1000.0 / powerKw;
    }

    /** 余热锅炉可回收热功率 Q = ṁ_g·c_p·(T_in−T_out)，kW。 */
    public static double wasteHeatKw(double gasFlowKgS, double cpKjKgK, double dtK) {
        return gasFlowKgS * cpKjKgK * dtK;
    }

    /** 根据设备编号给出额定功率 kW。 */
    public static double ratedKw(int kind) {
        if (kind < 20) return switch (kind % 10) {
            case 0 -> 22.0; case 1 -> 18.5; case 2 -> 30.0; case 3 -> 27.5;
            case 4 -> 15.0; case 5 -> 11.0; case 6 -> 9.2; case 7 -> 7.5;
            case 8 -> 5.5; default -> 3.0;
        };
        if (kind < 40) return switch (kind % 10) {
            case 0 -> 8.5; case 1 -> 12.0; case 2 -> 4.5; case 3 -> 4.5;
            case 4 -> 6.0; case 5 -> 1.5; case 6 -> 7.5; case 7 -> 7.5;
            case 8 -> 0.4; default -> 2.2;
        };
        return switch (kind % 10) {
            case 0 -> 0.0; case 1 -> 0.0; case 2 -> 5.0; case 3 -> 2.0;
            case 4 -> 0.8; case 5 -> 1.2; case 6 -> 160.0; case 7 -> 240.0;
            case 8 -> 0.0; default -> 1.6;
        };
    }

    public static String[] physicsReport() {
        double k = arrhenius(REACTOR_A, REACTOR_EA, REACTOR_T_K);
        double tau = residenceTime(REACTOR_VOL_M3, REACTOR_FLOW_M3S);
        double lmtd = lmtd(120.0, 65.0);
        double q = exchangerW(UA_WK, 12.0, 120.0, 65.0);
        double head = pumpHeadM(235.4, RHO_WATER, 0.0, 0.0);
        double pp = pumpShaftW(RHO_WATER, PUMP_FLOW_M3S, head, PUMP_EFF);
        double w = compressorWorkJkg(COMP_POLY_N, 287.05, COMP_IN_T_K, COMP_P2_KPA / COMP_P1_KPA);
        double compW = compressorShaftW(0.25, w, COMP_EFF);
        double sc = shortCircuitA(NOMINAL_V, GRID_Z_OHM);
        double qc = reactiveCompKvar(420.0, 0.78, PF_TARGET);
        return new String[]{
                "§b=== Prerelease 5 · 化工 / 仓储 / 输配电 SI 工程物理 ===",
                "§f[反应] k(80°C) = " + String.format(Locale.ROOT, "%.4f s⁻¹", k)
                        + " | τ = V/q̇ = " + String.format(Locale.ROOT, "%.0f s", tau)
                        + " | X = " + String.format(Locale.ROOT, "%.1f%%", 100 * conversion(k, tau)),
                "§f[换热] LMTD = " + String.format(Locale.ROOT, "%.2f K", lmtd)
                        + " | Q = U·A·ΔT_lm = " + String.format(Locale.ROOT, "%.2f kW", q / 1000.0),
                "§f[泵] H = Δp/(ρg) = " + String.format(Locale.ROOT, "%.2f m", head)
                        + " | P = ρgq̇H/η = " + String.format(Locale.ROOT, "%.2f kW", pp / 1000.0),
                "§f[压缩] w = " + String.format(Locale.ROOT, "%.1f kJ/kg", w / 1000.0)
                        + " | P(0.25 kg/s) = " + String.format(Locale.ROOT, "%.2f kW", compW / 1000.0),
                "§f[精馏] Fenske N_min(α=2.4, xD=.95, xB=.05) = "
                        + String.format(Locale.ROOT, "%.2f 板", fenskeStages(0.95, 0.05, 2.4)),
                "§f[仓储] 堆垛机循环 = " + String.format(Locale.ROOT, "%.2f s",
                        stackerCycleS(12.0, 28.0, ASRS_VX, ASRS_VZ, ASRS_HANDLING_S))
                        + " | AGV 节拍 = " + String.format(Locale.ROOT, "%.2f s",
                        agvCycleS(AGV_DIST_M, AGV_SPEED, AGV_LOAD_S, AGV_UNLOAD_S))
                        + " | 分拣 = " + String.format(Locale.ROOT, "%.0f 件/h",
                        sorterThroughput(SORTER_V, SORTER_PITCH, 0.97)),
                "§f[电气] I_k = V/(√3·Z) = " + String.format(Locale.ROOT, "%.0f A", sc)
                        + " | 补偿 Q_c(420kW, .78→.95) = " + String.format(Locale.ROOT, "%.1f kvar", qc)
                        + " | 柴油机 η = " + String.format(Locale.ROOT, "%.1f%%",
                        100 * dieselEfficiency(DIESEL_KW, DIESEL_KW * DIESEL_BSFCKG_KWH))
        };
    }

    private Pr5Mechanics() {}
}

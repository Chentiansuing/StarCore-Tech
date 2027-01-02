package com.owner.techdemo.tf4field;

import java.util.Locale;

/**
 * 2.0 原型 4 — StarCore Comprehensive 场物理与工程结构核心（全 SI：kg, m, s, N, T, A, W, Pa）。
 * 重力场 / 磁场 / 固定绳与螺栓预紧 / 抗震隔震 / 线缆电气，全部真实工程公式。
 */
public final class Tf4FieldMechanics {

    public static final double G0 = 9.80665;             // 标准重力 m/s²
    public static final double MU0 = 4.0 * Math.PI * 1e-7; // 真空磁导率 H/m
    public static final double G_NEWTON = 6.67430e-11;   // 万有引力常数 m³/(kg·s²)
    public static final double EARTH_MASS = 5.9722e24;
    public static final double EARTH_RADIUS = 6.371e6;

    // ===== 重力场 =====
    /** 自由落体 h = ½·g·t²（m）。 */
    public static double freeFallM(double g, double tS) { return 0.5 * g * tS * tS; }

    /** 落体时间 t = √(2h/g)（s）。 */
    public static double fallTimeS(double h, double g) { return Math.sqrt(2.0 * h / Math.max(0.01, g)); }

    /** 单摆周期 T = 2π√(L/g)（s）。 */
    public static double pendulumPeriodS(double L, double g) {
        return 2.0 * Math.PI * Math.sqrt(L / Math.max(0.01, g));
    }

    /** 重力势能 E_p = m·g·h（J）。 */
    public static double potentialEnergyJ(double m, double g, double h) { return m * g * h; }

    /** 牛顿万有引力 g = G·M/r²（m/s²）。 */
    public static double gravFieldMs2(double massKg, double radiusM) {
        return G_NEWTON * massKg / Math.max(0.01, radiusM * radiusM);
    }

    /** 地球表面重力 g = G·M_E/R_E²。 */
    public static double earthGravity() { return gravFieldMs2(EARTH_MASS, EARTH_RADIUS); }

    // ===== 磁场 =====
    /** 长螺线管磁感应强度 B = μ₀·N·I/l（T）。 */
    public static double solenoidB(double muR, double N, double I, double l) {
        return muR * MU0 * N * I / Math.max(0.001, l);
    }

    /** 磁偶极子轴线上 B = μ₀/(4π)·2m/r³（T）。 */
    public static double dipoleAxisB(double magneticMomentAm2, double rM) {
        return MU0 / (4.0 * Math.PI) * 2.0 * magneticMomentAm2 / Math.pow(Math.max(0.01, rM), 3);
    }

    /** 磁极面吸力 F = B²·A/(2μ₀)（N）。 */
    public static double magnetPullN(double B, double areaM2) {
        return B * B * areaM2 / (2.0 * MU0);
    }

    /** 洛伦兹力 F = q·v·B（垂直分量，N）。 */
    public static double lorentzForceN(double chargeC, double speedMs, double B) {
        return chargeC * speedMs * B;
    }

    /** 霍尔电压 V_H = R_H·I·B / t（V）。 */
    public static double hallVoltageV(double RH, double I, double B, double thicknessM) {
        return RH * I * B / Math.max(1e-6, thicknessM);
    }

    /** 螺线管电感 L = μ₀·μ_r·N²·A / l（H）。 */
    public static double coilInductanceH(double muR, double N, double areaM2, double l) {
        return muR * MU0 * N * N * areaM2 / Math.max(0.001, l);
    }

    /** 磁场能量 W = B²·V/(2μ₀)（J）。 */
    public static double magneticEnergyJ(double B, double volumeM3) {
        return B * B * volumeM3 / (2.0 * MU0);
    }

    /** 涡流损耗 P_e ≈ π²·B²·f²·t²·V/(6·ρ)（W）。 */
    public static double eddyLossW(double B, double f, double sheetT, double volumeM3, double resistivityOhmM) {
        return Math.PI * Math.PI * B * B * f * f * sheetT * sheetT * volumeM3
                / (6.0 * Math.max(1e-9, resistivityOhmM));
    }

    // ===== 固定绳 / 螺栓 / 预紧 =====
    /** 对称双绳拉索张力 T = m·g / (2·sinθ)（N）。 */
    public static double guylineTensionN(double massKg, double angleRad, double g) {
        return massKg * g / (2.0 * Math.max(0.05, Math.sin(angleRad)));
    }

    /** 锚栓抗拔力（混凝土锥体破坏近似）F = π·h·(D+h)·τ（N）。 */
    public static double anchorPulloutN(double diameterM, double embedM, double tauPa) {
        return Math.PI * embedM * (diameterM + embedM) * tauPa;
    }

    /** 扭矩-预紧力 F = T / (K·d)（N），K≈0.20 螺母系数。 */
    public static double boltPreloadN(double torqueNm, double K, double diameterM) {
        return torqueNm / (Math.max(0.01, K) * Math.max(0.001, diameterM));
    }

    /** 由预紧力反算扭矩 T = K·F·d（N·m）。 */
    public static double boltTorqueNm(double preloadN, double K, double diameterM) {
        return K * preloadN * diameterM;
    }

    /** 螺栓抗剪承载力 V = τ·A（N）。 */
    public static double boltShearN(double shearStrengthPa, double diameterM) {
        return shearStrengthPa * Math.PI * diameterM * diameterM / 4.0;
    }

    // ===== 抗震结构 =====
    /** 隔震基本周期 T = 2π·√(m/k)（s）。 */
    public static double isolationPeriodS(double massKg, double stiffnessNm) {
        return 2.0 * Math.PI * Math.sqrt(massKg / Math.max(1.0, stiffnessNm));
    }

    /** 非线性黏滞阻尼力 F = c·v^α（N）。 */
    public static double dampingForceN(double cNsM, double vMs, double alpha) {
        return cNsM * Math.pow(Math.abs(vMs), alpha) * (vMs >= 0 ? 1 : -1);
    }

    /** 调谐质量阻尼器最优频率 f_d = f_s / (1+μ)。 */
    public static double tmdFreqHz(double structureHz, double massRatio) {
        return structureHz / (1.0 + massRatio);
    }

    /** 抗震设计加速度反应谱平台值 α(T)（简化双线性谱，g）。 */
    public static double seismicAlphaG(double T, double Tg, double alphaMaxG) {
        if (T <= 0.1) return alphaMaxG * (0.45 + 5.5 * T);
        if (T <= Tg) return alphaMaxG;
        return alphaMaxG * Math.pow(Tg / Math.max(0.01, T), 0.9);
    }

    /** 底部剪力 F_Ek = α·G（N）。 */
    public static double baseShearN(double totalWeightN, double alphaG) {
        return totalWeightN * alphaG;
    }

    /** 层间位移角 θ = Δ/h（限值 1/250）。 */
    public static double driftRatio(double deltaM, double storyHeightM) {
        return deltaM / Math.max(0.01, storyHeightM);
    }

    // ===== 线缆电气 =====
    /** 三相线路压降 ΔU = √3·I·L·(R·cosφ + X·sinφ)（V）。 */
    public static double voltageDrop3PhaseV(double currentA, double lengthM,
                                            double R_OhmPerM, double X_OhmPerM, double cosPhi) {
        double sinPhi = Math.sqrt(Math.max(0.0, 1.0 - cosPhi * cosPhi));
        return Math.sqrt(3.0) * currentA * lengthM * (R_OhmPerM * cosPhi + X_OhmPerM * sinPhi);
    }

    /** 铜芯电缆最小截面积 A = I / J（mm²），J≈5 A/mm²。 */
    public static double cableAreaMm2(double currentA, double currentDensityAMm2) {
        return currentA / Math.max(0.1, currentDensityAMm2);
    }

    /** 光纤传输衰减 A_dB = α·L（dB）。 */
    public static double fiberLossDb(double alphaDbKm, double lengthKm) {
        return alphaDbKm * lengthKm;
    }

    public static String[] report() {
        double pull = magnetPullN(1.45, 0.01); // N52 钕铁硼 10 cm²
        double emB = solenoidB(1.0, 800, 12.0, 0.30);
        double preload = boltPreloadN(210.0, 0.20, 0.020);
        double iso = isolationPeriodS(80_000.0, 2.0e6);
        return new String[]{
                "§b=== StarCore Comprehensive · 场物理与工程结构 SI 核心 ===",
                "§f[重力] 地球表面 g=" + String.format(Locale.ROOT, "%.5f m/s²", earthGravity())
                        + " | 0.2g 下 2m 落体 t=" + String.format(Locale.ROOT, "%.2f s", fallTimeS(2.0, 0.2 * G0))
                        + " | 单摆 1m T=" + String.format(Locale.ROOT, "%.2f s", pendulumPeriodS(1.0, G0)),
                "§f[磁体] N52 Br=1.45 T @10 cm² 吸力=" + String.format(Locale.ROOT, "%.1f kN", pull / 1000.0)
                        + " | 电磁铁 800 匝/12A/0.3m B=" + String.format(Locale.ROOT, "%.3f T", emB)
                        + " | 磁能=" + String.format(Locale.ROOT, "%.1f kJ", magneticEnergyJ(emB, 0.001) / 1000.0),
                "§f[紧固] M20 @210 N·m 预紧力=" + String.format(Locale.ROOT, "%.1f kN", preload / 1000.0)
                        + " | 45° 双拉索吊 5 t 张力=" + String.format(Locale.ROOT, "%.1f kN",
                        guylineTensionN(5000.0, Math.toRadians(45), G0) / 1000.0),
                "§f[抗震] 80t/k=2 MN/m 隔震周期=" + String.format(Locale.ROOT, "%.2f s", iso)
                        + " | α(0.35s,Tg=0.35)= " + String.format(Locale.ROOT, "%.2f g", seismicAlphaG(0.35, 0.35, 0.30))
                        + " | TMD μ=0.05 频率比=" + String.format(Locale.ROOT, "%.3f", tmdFreqHz(1.0, 0.05)),
                "§f[线缆] 63A/30m 铜缆 ΔU=" + String.format(Locale.ROOT, "%.2f V",
                        voltageDrop3PhaseV(63.0, 30.0, 0.00075, 0.00012, 0.85))
                        + " | 光纤 0.35 dB/km @2km=" + String.format(Locale.ROOT, "%.2f dB", fiberLossDb(0.35, 2.0))
        };
    }

    private Tf4FieldMechanics() {}
}

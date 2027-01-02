package com.owner.techdemo.p20b;

import java.util.Locale;

/**
 * 2.0 原型 2 — 实体化重载铁路 / 车钩动力学 / 轨道几何 / 多方块结构力学。
 * 全部采用真实 SI 单位：kg, m, m/s, N, Pa, J, W, rad/s。
 */
public final class P20bMechanics {

    public static final double G = 9.80665;
    public static final double AIR_RHO = 1.225;
    public static final double STEEL_ROLL_COEFF = 0.0015; // 钢轨滚动阻力系数
    public static final double MU_DRY = 0.30;             // 干轨轮轨粘着系数
    public static final double MU_WET = 0.18;             // 湿轨粘着系数
    public static final double DRAG_COEFF = 1.8;          // 机车车体风阻系数
    public static final double FRONTAL_AREA_M2 = 10.5;    // 机车迎风面积
    public static final double GAUGE_M = 1.435;           // 标准轨距
    public static final double COUPLER_STIFFNESS = 4.0e6; // 车钩缓冲器刚度 N/m
    public static final double COUPLER_DAMPING = 1.2e5;   // 车钩阻尼 N·s/m
    public static final double MAX_COUPLER_FORCE_N = 1.35e6; // 13 号车钩极限拉伸 1350 kN
    public static final double BRAKE_RESPONSE_S = 1.5;    // 空气制动充排风响应
    public static final double SERVICE_BRAKE_MS2 = 0.85;  // 常用制动减速度
    public static final double EMERGENCY_BRAKE_MS2 = 1.35;// 紧急制动减速度
    public static final double NADAL_LIMIT = 0.85;        // 脱轨系数 Y/Q 限值
    public static final double WHEEL_RADIUS_M = 0.525;    // 1050 mm 动轮直径
    public static final double AXLES = 6.0;               // Co'Co' 六轴
    public static final double LOCO_MASS_KG = 132_000.0;
    public static final double DIESEL_POWER_KW = 2940.0;
    public static final double ELECTRIC_POWER_KW = 4800.0;
    public static final double BSFC_G_KWH = 212.0;        // 柴油机燃油消耗率
    public static final double DIESEL_LHV_KJ_KG = 42_700.0;
    public static final double MAX_SPEED_MS = 39.0;       // 140 km/h
    public static final double WAGON_TARE_KG = 24_000.0;
    public static final double WAGON_PAYLOAD_KG = 70_000.0;

    /** 轮轨粘着极限 F = μ·m·g。 */
    public static double adhesionN(double mu, double massKg) { return mu * massKg * G; }

    /** 坡道阻力 F_g = m·g·sin(arctan(grade))。 */
    public static double gradeForceN(double massKg, double grade) {
        return massKg * G * grade / Math.sqrt(1.0 + grade * grade);
    }

    /** 滚动阻力 F_r = c_r·m·g·cosθ。 */
    public static double rollingForceN(double massKg, double grade) {
        return STEEL_ROLL_COEFF * massKg * G / Math.sqrt(1.0 + grade * grade);
    }

    /** 空气阻力 F_a = ½·ρ·C_d·A·v²。 */
    public static double aeroForceN(double speedMs) {
        return 0.5 * AIR_RHO * DRAG_COEFF * FRONTAL_AREA_M2 * speedMs * speedMs;
    }

    public static double totalResistanceN(double massKg, double grade, double speedMs) {
        return gradeForceN(massKg, grade) + rollingForceN(massKg, grade) + aeroForceN(speedMs);
    }

    /** 牵引功率 P = F·v 折算为轮周功率（kW）。 */
    public static double wheelPowerKw(double forceN, double speedMs) { return forceN * speedMs / 1000.0; }

    /** 均衡速度：牵引力与总阻力相等时的稳态速度（二分法求解）。 */
    public static double equilibriumSpeedMs(double powerKw, double massKg, double grade, double mu, double maxMs) {
        double fMax = Math.min(adhesionN(mu, massKg), powerKw * 1000.0 / Math.max(1.0, 2.0));
        double lo = 0.0, hi = maxMs;
        for (int i = 0; i < 40; i++) {
            double mid = (lo + hi) * 0.5;
            double traction = Math.min(fMax, powerKw * 1000.0 / Math.max(1.0, mid));
            if (traction > totalResistanceN(massKg, grade, mid)) lo = mid; else hi = mid;
        }
        return (lo + hi) * 0.5;
    }

    /** 轴重 P_axle = m·g / n_axles（kN）。 */
    public static double axleLoadKn(double massKg, double axles) { return massKg * G / axles / 1000.0; }

    /** 车钩牵引力：挂接车厢加速 + 坡道 + 滚阻。 */
    public static double couplerForceN(double wagonMassKg, double accelMs2, double grade) {
        return wagonMassKg * (accelMs2 + grade * G + STEEL_ROLL_COEFF * G);
    }

    /** 车钩缓冲器弹簧阻尼力 F = k·Δx + c·Δv。 */
    public static double couplerBufferN(double stretchM, double stretchRateMs) {
        return COUPLER_STIFFNESS * stretchM + COUPLER_DAMPING * stretchRateMs;
    }

    /** 制动距离 d = v²/(2a) + v·t_resp。 */
    public static double brakingDistanceM(double speedMs, double decelMs2, double responseS) {
        return speedMs * speedMs / (2.0 * decelMs2) + speedMs * responseS;
    }

    /** 列车动能 E = ½·m·v²（kJ）。 */
    public static double kineticEnergyKj(double massKg, double speedMs) {
        return 0.5 * massKg * speedMs * speedMs / 1000.0;
    }

    /** 曲线离心力 F_c = m·v²/R（kN）。 */
    public static double centrifugalKn(double massKg, double speedMs, double radiusM) {
        return massKg * speedMs * speedMs / radiusM / 1000.0;
    }

    /** 曲线超高平衡值 h = (v²/R)·(g_a/g)（mm），轨距 1435 mm。 */
    public static double cantMm(double speedMs, double radiusM) {
        return GAUGE_M * (speedMs * speedMs / radiusM) / G * 1000.0;
    }

    /** Nadal 脱轨系数 Y/Q：未平衡横向加速度与静轴重之比。 */
    public static double nadalRatio(double speedMs, double radiusM, double cantMm, double axleLoadKn) {
        double unbalanceMs2 = speedMs * speedMs / radiusM - (cantMm / 1000.0 / GAUGE_M) * G;
        double lateralKn = axleLoadKn * Math.max(0.0, unbalanceMs2) / G;
        return lateralKn / Math.max(1.0, axleLoadKn);
    }

    /** 柴油机油耗 L/h = P_kw · BSFC / (LHV · ρ_diesel)。 */
    public static double dieselFuelLph(double powerKw) {
        return powerKw * BSFC_G_KWH / (DIESEL_LHV_KJ_KG * 0.835) * 3.6;
    }

    /** 轮对转速 ω = v / r（rad/s）。 */
    public static double wheelOmega(double speedMs) { return speedMs / WHEEL_RADIUS_M; }

    /** 电机/柴油机转速 RPM = ω·60/2π。 */
    public static double wheelRpm(double speedMs) { return wheelOmega(speedMs) * 30.0 / Math.PI; }

    /** 多方块结构钢架屈服载荷校核：σ = F/A ≤ σ_allow。 */
    public static double frameStressMpa(double loadN, double areaM2) { return loadN / areaM2 / 1.0e6; }

    /** 轨道衡承载安全系数 SF = σ_y / σ。 */
    public static double safetyFactor(double stressMpa) { return 355.0 / Math.max(0.001, stressMpa); }

    public static String[] report() {
        double mass = LOCO_MASS_KG + 4 * (WAGON_TARE_KG + WAGON_PAYLOAD_KG);
        double grade = 0.012;
        double axle = axleLoadKn(LOCO_MASS_KG, AXLES);
        return new String[]{
                "§b=== 2.0 原型 2 · 实体化重载铁路 SI 物理 ===",
                "§f轮轨粘着 F=μmg = " + String.format(Locale.ROOT, "%.0f kN", adhesionN(MU_DRY, LOCO_MASS_KG) / 1000.0)
                        + "（湿轨 " + String.format(Locale.ROOT, "%.0f kN", adhesionN(MU_WET, LOCO_MASS_KG) / 1000.0) + "）",
                "§f6 轴轴重 = " + String.format(Locale.ROOT, "%.1f kN", axle)
                        + " | 轮对转速 @80 km/h = " + String.format(Locale.ROOT, "%.0f RPM", wheelRpm(80 / 3.6)),
                "§f5 节编组总质量 = " + String.format(Locale.ROOT, "%.0f t", mass / 1000.0)
                        + " | 1.2% 坡道总阻力 @20 m/s = "
                        + String.format(Locale.ROOT, "%.0f kN", totalResistanceN(mass, grade, 20.0) / 1000.0),
                "§f均衡速度 = " + String.format(Locale.ROOT, "%.1f km/h",
                        equilibriumSpeedMs(DIESEL_POWER_KW, mass, grade, MU_DRY, MAX_SPEED_MS) * 3.6)
                        + " | 车钩牵引力 = " + String.format(Locale.ROOT, "%.0f kN",
                        couplerForceN(WAGON_TARE_KG + WAGON_PAYLOAD_KG, 0.35, grade) / 1000.0),
                "§f100 km/h 紧急制动距离 = " + String.format(Locale.ROOT, "%.0f m",
                        brakingDistanceM(MAX_SPEED_MS, EMERGENCY_BRAKE_MS2, BRAKE_RESPONSE_S))
                        + " | 动能 = " + String.format(Locale.ROOT, "%.1f MJ", kineticEnergyKj(LOCO_MASS_KG, MAX_SPEED_MS) / 1000.0),
                "§fR=600m @80km/h 离心力 = " + String.format(Locale.ROOT, "%.0f kN",
                        centrifugalKn(LOCO_MASS_KG, 80 / 3.6, 600.0))
                        + " | 平衡超高 = " + String.format(Locale.ROOT, "%.0f mm", cantMm(80 / 3.6, 600.0))
                        + " | Nadal Y/Q = " + String.format(Locale.ROOT, "%.3f",
                        nadalRatio(80 / 3.6, 600.0, cantMm(80 / 3.6, 600.0), axle)),
                "§f柴油机满功率油耗 = " + String.format(Locale.ROOT, "%.0f L/h", dieselFuelLph(DIESEL_POWER_KW))
                        + " | 13 号车钩极限 " + String.format(Locale.ROOT, "%.0f kN", MAX_COUPLER_FORCE_N / 1000.0)
        };
    }

    private P20bMechanics() {}
}

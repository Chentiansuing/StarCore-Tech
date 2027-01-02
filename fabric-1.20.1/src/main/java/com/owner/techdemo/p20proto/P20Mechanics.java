package com.owner.techdemo.p20proto;

import java.util.Locale;

/**
 * 2.0 原型 1 — 重载运输与动力机械真实 SI 工程物理。
 * 全部公式基于经典力学与铁路牵引计算，零魔法、零奇幻、零玄学。
 *
 * 覆盖：粘着牵引力、坡道阻力、滚动阻力、空气阻力、牵引功率、
 * 制动距离、动能、轴重、弯道超高、车钩牵引力与集装箱载荷。
 */
public final class P20Mechanics {

    public static final double G = 9.80665;                 // m/s²
    public static final double MU_DRY = 0.28;               // 钢轮钢轨干轨粘着系数
    public static final double MU_WET = 0.16;               // 湿轨粘着系数
    public static final double C_ROLL = 0.0035;             // 钢轮滚动阻力系数
    public static final double RHO_AIR = 1.225;             // kg/m³
    public static final double CD_LOCO = 0.72;              // 机车风阻系数
    public static final double AREA_M2 = 9.5;               // 迎风面积
    public static final double BRAKE_DECEL = 0.85;          // m/s² 常用制动减速度

    public static final double LOCO_MASS_KG = 132_000.0;    // 6 轴柴油机车整备质量
    public static final double LOCO_POWER_KW = 2_940.0;     // 4000 PS 柴油机装车功率
    public static final double AXLES = 6.0;
    public static final double TRUCK_MASS_KG = 65_000.0;    // 矿用自卸车空载
    public static final double TRUCK_PAYLOAD_KG = 220_000.0;
    public static final double MAX_SPEED_MS = 27.8;         // 100 km/h
    public static final double GRADE_PCT = 1.2;             // 设计坡度 1.2%

    /** 粘着牵引力 F_adh = μ·m·g，N。 */
    public static double adhesionForceN(double mu, double massKg) {
        return mu * massKg * G;
    }

    /** 坡道阻力 F_g = m·g·sinθ ≈ m·g·i，N（i 为坡度小数）。 */
    public static double gradeForceN(double massKg, double gradeRatio) {
        return massKg * G * gradeRatio / Math.sqrt(1.0 + gradeRatio * gradeRatio);
    }

    /** 滚动阻力 F_r = C_rr·m·g·cosθ，N。 */
    public static double rollingForceN(double cRoll, double massKg, double gradeRatio) {
        return cRoll * massKg * G / Math.sqrt(1.0 + gradeRatio * gradeRatio);
    }

    /** 空气阻力 F_a = ½·ρ·C_d·A·v²，N。 */
    public static double dragForceN(double speedMs, double rho, double cd, double areaM2) {
        return 0.5 * rho * cd * areaM2 * speedMs * speedMs;
    }

    /** 总运行阻力 F_res = F_g + F_r + F_a，N。 */
    public static double totalResistanceN(double massKg, double gradeRatio, double speedMs) {
        return gradeForceN(massKg, gradeRatio)
                + rollingForceN(C_ROLL, massKg, gradeRatio)
                + dragForceN(speedMs, RHO_AIR, CD_LOCO, AREA_M2);
    }

    /** 牵引功率 P = F·v，kW。 */
    public static double tractionPowerKw(double forceN, double speedMs) {
        return forceN * speedMs / 1000.0;
    }

    /** 牵引力 F = P/v，N。 */
    public static double tractionForceN(double powerKw, double speedMs) {
        return speedMs <= 1e-6 ? 0.0 : powerKw * 1000.0 / speedMs;
    }

    /** 均衡速度：在给定功率与坡度下求解 F_avail = F_res 的稳态速度（二分法），m/s。 */
    public static double equilibriumSpeedMs(double powerKw, double massKg, double gradeRatio) {
        double lo = 0.0, hi = 45.0;
        for (int i = 0; i < 48; i++) {
            double mid = (lo + hi) / 2.0;
            double avail = Math.min(tractionForceN(powerKw, Math.max(0.1, mid)),
                    adhesionForceN(MU_DRY, massKg));
            if (mid < 0.1 || avail > totalResistanceN(massKg, gradeRatio, mid)) lo = mid;
            else hi = mid;
        }
        return (lo + hi) / 2.0;
    }

    /** 制动距离 d = v²/(2a) + v·t_react，m。 */
    public static double brakingDistanceM(double speedMs, double decelMs2, double reactionS) {
        return decelMs2 <= 1e-6 ? 0.0 : speedMs * speedMs / (2.0 * decelMs2) + speedMs * reactionS;
    }

    /** 动能 E = ½·m·v²，kJ。 */
    public static double kineticEnergyKj(double massKg, double speedMs) {
        return 0.5 * massKg * speedMs * speedMs / 1000.0;
    }

    /** 轴重 P_axle = m·g / n_axles，kN。 */
    public static double axleLoadKn(double massKg, double axles) {
        return axles <= 1e-6 ? 0.0 : massKg * G / axles / 1000.0;
    }

    /** 弯道超高 h = v²·G_gauge/(g·R)，mm（标准轨距 1435 mm）。 */
    public static double cantMm(double speedMs, double radiusM) {
        return radiusM <= 1e-6 ? 0.0 : speedMs * speedMs * 1.435 / (G * radiusM) * 1000.0;
    }

    /** 车钩允许牵引力（16 级车钩 650 kN 与粘着最小值），kN。 */
    public static double couplerLimitKn(double adhesionN, double couplerKn) {
        return Math.min(adhesionN / 1000.0, couplerKn);
    }

    /** 完整机车牵引校核报告。 */
    public static String[] report() {
        double totalMass = LOCO_MASS_KG + 4 * 80_000.0; // 机车 + 4 节满载货车
        double adh = adhesionForceN(MU_DRY, LOCO_MASS_KG);
        double res = totalResistanceN(totalMass, GRADE_PCT / 100.0, 15.0);
        double vEq = equilibriumSpeedMs(LOCO_POWER_KW, totalMass, GRADE_PCT / 100.0);
        double brake = brakingDistanceM(MAX_SPEED_MS, BRAKE_DECEL, 1.5);
        return new String[]{
                "§b=== 2.0 原型 1 · 重载运输 SI 牵引校核 ===",
                "§f[粘着] F_adh = μmg = " + String.format(Locale.ROOT, "%.0f kN", adh / 1000.0)
                        + " (干轨 μ=" + MU_DRY + " / 湿轨 μ=" + MU_WET + ")"
                        + " | 轴重 " + String.format(Locale.ROOT, "%.1f kN", axleLoadKn(LOCO_MASS_KG, AXLES)),
                "§f[阻力] 1.2% 坡道 @15 m/s：F_g=" + String.format(Locale.ROOT, "%.0f kN",
                        gradeForceN(totalMass, 0.012) / 1000.0)
                        + " + F_r=" + String.format(Locale.ROOT, "%.0f kN", rollingForceN(C_ROLL, totalMass, 0.012) / 1000.0)
                        + " + F_a=" + String.format(Locale.ROOT, "%.0f kN", dragForceN(15, RHO_AIR, CD_LOCO, AREA_M2) / 1000.0)
                        + " = " + String.format(Locale.ROOT, "%.0f kN", res / 1000.0),
                "§f[功率] P = F·v = " + String.format(Locale.ROOT, "%.0f kW", tractionPowerKw(res, 15.0))
                        + " | 均衡速度 " + String.format(Locale.ROOT, "%.1f km/h", vEq * 3.6)
                        + " | 车钩限值 " + String.format(Locale.ROOT, "%.0f kN", couplerLimitKn(adh, 650.0)),
                "§f[制动] 100 km/h → 0：d = " + String.format(Locale.ROOT, "%.0f m", brake)
                        + " | 动能 " + String.format(Locale.ROOT, "%.0f MJ", kineticEnergyKj(LOCO_MASS_KG, MAX_SPEED_MS) / 1000.0),
                "§f[弯道] R=600 m @80 km/h 超高 h = " + String.format(Locale.ROOT, "%.0f mm",
                        cantMm(80 / 3.6, 600.0))
                        + " | 矿车满载总质量 " + (int) ((TRUCK_MASS_KG + TRUCK_PAYLOAD_KG) / 1000) + " t"
        };
    }

    private P20Mechanics() {}
}

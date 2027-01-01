package com.owner.techdemo.pr3kinetics;

/**
 * 1.3 Prerelease 3 — Create 风格实用机械的真实 SI 工程物理。
 *
 * <p>滑轮机械利益、滑索重力加速度、粉碎轮摩擦破碎、液压压制、电梯曳引、
 * 声压级与绞盘扭矩全部使用真实物理公式与 SI 单位。
 */
public final class Pr3Mechanics {

    public static final double G = 9.80665;             // m/s² 标准重力
    public static final double P0 = 0.00002;            // Pa 听阈基准声压 20 μPa
    public static final double STEEL_MU = 0.16;         // 钢-矿滑动摩擦系数
    public static final double ROPE_MU = 0.12;          // 绳索-滑轮摩擦系数
    public static final double ZIPLINE_MU = 0.035;      // 滑索滚轮滚阻
    public static final double PRESS_PRESSURE = 18.0;   // MPa 液压压制系统压力
    public static final double PRESS_AREA = 0.035;      // m² 压制活塞面积
    public static final double CRUSH_FORCE = 12000.0;   // N 粉碎轮法向压紧力
    public static final double ELEVATOR_RATED_KG = 1000.0; // kg 电梯额定载重
    public static final double ELEVATOR_CW_KG = 500.0;  // kg 对重（平衡系数 0.5）
    public static final double ELEVATOR_SPEED = 1.6;    // m/s 曳引速度
    public static final double ELEVATOR_EFF = 0.82;     // 曳引机总效率
    public static final double WINCH_DRUM_R = 0.11;     // m 绞盘卷筒半径
    public static final double ROPE_TENSION_MAX = 8000.0; // N 系绳破断拉力

    /** 滑轮组机械利益 n = N_fixed? 动滑轮数 N_m 提供 2·N_m 股承重绳。 */
    public static int pulleyAdvantage(int movablePulleys) {
        return Math.max(1, movablePulleys * 2);
    }

    /** 提升所需拉力 F = m·g / (n·η)，η = 1 − n·μ（下限 0.35）。 */
    public static double pulleyPullN(double massKg, int advantage, double mu) {
        double eff = Math.max(0.35, 1.0 - advantage * mu);
        return massKg * G / (advantage * eff);
    }

    /** 拉绳速度与载荷速度关系 v_load = v_rope / n（m/s）。 */
    public static double pulleyLoadSpeed(double ropeSpeedMs, int advantage) {
        return ropeSpeedMs / Math.max(1, advantage);
    }

    /** 滑索沿绳加速度 a = g·(sinθ − μ·cosθ)（m/s²）。 */
    public static double ziplineAccel(double angleDeg, double mu) {
        double r = Math.toRadians(angleDeg);
        return G * (Math.sin(r) - mu * Math.cos(r));
    }

    /** 滑索末端速度 v = √(2·a·L)（m/s），L 为滑行距离 m。 */
    public static double ziplineSpeed(double accelMs2, double lengthM) {
        return Math.sqrt(Math.max(0.0, 2.0 * accelMs2 * lengthM));
    }

    /** 滑索抵达动能 E = ½·m·v²（kJ）。 */
    public static double ziplineEnergyKj(double massKg, double speedMs) {
        return 0.5 * massKg * speedMs * speedMs / 1000.0;
    }

    /** 粉碎轮破碎摩擦力 F = μ·N（N）。 */
    public static double crushingForceN(double mu, double normalN) {
        return mu * normalN;
    }

    /** 粉碎轮破碎功 W = F·s（kJ），s 为接触弧长 m。 */
    public static double crushingWorkKj(double forceN, double arcM) {
        return forceN * arcM / 1000.0;
    }

    /** 液压压制力 F = p·A（kN），p MPa、A m²。 */
    public static double pressForceKn(double pressureMPa, double areaM2) {
        return pressureMPa * areaM2 * 1000.0;
    }

    /** 压制功率 P = F·v（kW），F kN、v m/s。 */
    public static double pressPowerKw(double forceKn, double speedMs) {
        return forceKn * speedMs;
    }

    /** 电梯曳引功率 P = (m − m_cw)·g·v / η（kW）。 */
    public static double elevatorPowerKw(double loadKg, double counterweightKg, double speedMs, double eff) {
        return Math.abs(loadKg - counterweightKg) * G * speedMs / eff / 1000.0;
    }

    /** 电梯平衡系数 k = m_cw / m_rated。 */
    public static double balanceRatio(double counterweightKg, double ratedKg) {
        return ratedKg <= 1e-9 ? 0.0 : counterweightKg / ratedKg;
    }

    /** 声压级 L_p = 20·log10(p/p0)（dB SPL）。 */
    public static double soundLevelDb(double pressurePa) {
        return pressurePa <= 1e-9 ? 0.0 : 20.0 * Math.log10(pressurePa / P0);
    }

    /** 点声源距离衰减 ΔL = 20·log10(r2/r1)（dB）。 */
    public static double distanceAttenuationDb(double r1, double r2) {
        return r1 <= 1e-9 || r2 <= r1 ? 0.0 : 20.0 * Math.log10(r2 / r1);
    }

    /** 绞盘卷筒扭矩 T = F·r（N·m）。 */
    public static double winchTorqueNm(double tensionN, double drumRadiusM) {
        return tensionN * drumRadiusM;
    }

    /** 绞盘驱动功率 P = T·ω（kW），ω = 2π·RPM/60。 */
    public static double winchPowerKw(double torqueNm, double rpm) {
        return torqueNm * (2.0 * Math.PI * rpm / 60.0) / 1000.0;
    }

    /** 重力输送加速度 a = g·(sinθ − μ·cosθ)（m/s²）。 */
    public static double gravityChuteAccel(double angleDeg, double mu) {
        return ziplineAccel(angleDeg, mu);
    }

    public static String[] pulleyReport(double massKg, int movable, double ropeSpeedMs) {
        int n = pulleyAdvantage(movable);
        double f = pulleyPullN(massKg, n, ROPE_MU);
        double vl = pulleyLoadSpeed(ropeSpeedMs, n);
        double eff = Math.max(0.35, 1.0 - n * ROPE_MU);
        return new String[]{
                "§b=== 滑轮组计算（SI）===",
                "§7动滑轮 §f" + movable + " 个 §7| 承重绳股 n = §a" + n
                        + " §7| 机械效率 η = §a" + String.format("%.1f%%", eff * 100),
                "§7提升 §f" + massKg + " kg §7| 所需拉力 §a" + String.format("%.1f N", f)
                        + " §7| 省力比 §a" + String.format("%.2fx", massKg * G / f),
                "§7拉绳速度 §f" + ropeSpeedMs + " m/s §7→ 载荷速度 §a" + String.format("%.3f m/s", vl)
        };
    }

    public static String[] ziplineReport(double angleDeg, double lengthM, double massKg) {
        double a = ziplineAccel(angleDeg, ZIPLINE_MU);
        double v = ziplineSpeed(a, lengthM);
        return new String[]{
                "§b=== 滑索力学计算（SI）===",
                "§7倾角 §f" + angleDeg + "° §7| 跨度 §f" + lengthM + " m"
                        + " §7| 滚阻 μ = " + ZIPLINE_MU,
                "§7沿绳加速度 §a" + String.format("%.2f m/s²", a)
                        + " §7| 末端速度 §a" + String.format("%.2f m/s", v),
                "§7" + massKg + " kg 载荷抵达动能 §a" + String.format("%.2f kJ", ziplineEnergyKj(massKg, v))
        };
    }

    public static String[] elevatorReport(double loadKg, double speedMs) {
        double p = elevatorPowerKw(loadKg, ELEVATOR_CW_KG, speedMs, ELEVATOR_EFF);
        double k = balanceRatio(ELEVATOR_CW_KG, ELEVATOR_RATED_KG);
        return new String[]{
                "§b=== 电梯曳引计算（SI）===",
                "§7额定载重 §f" + ELEVATOR_RATED_KG + " kg §7| 对重 " + ELEVATOR_CW_KG + " kg"
                        + " §7| 平衡系数 k = §a" + String.format("%.2f", k),
                "§7当前载荷 §f" + loadKg + " kg §7| 速度 " + speedMs + " m/s",
                "§7曳引功率 §a" + String.format("%.2f kW", p)
        };
    }

    public static String[] pressReport(double pressureMPa, double areaM2, double speedMs) {
        double f = pressForceKn(pressureMPa, areaM2);
        return new String[]{
                "§b=== 液压压制计算（SI）===",
                "§7系统压力 §f" + pressureMPa + " MPa §7| 活塞面积 " + areaM2 + " m²",
                "§7压制力 §a" + String.format("%.1f kN", f)
                        + " §7| 压制功率 §a" + String.format("%.2f kW", pressPowerKw(f, speedMs))
        };
    }

    public static String[] soundReport(double pressurePa, double r1, double r2) {
        return new String[]{
                "§b=== 声压级计算（SI）===",
                "§7基准声压 p₀ = 20 μPa §7| 实测声压 §f" + String.format("%.4f Pa", pressurePa),
                "§7声压级 §a" + String.format("%.1f dB SPL", soundLevelDb(pressurePa)),
                "§7距离 §f" + r1 + " m → " + r2 + " m §7| 衰减 §a"
                        + String.format("%.1f dB", distanceAttenuationDb(r1, r2))
        };
    }

    private Pr3Mechanics() {}
}

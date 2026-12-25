package com.owner.techdemo.a4space;

import com.owner.techdemo.a3industry.Units;

/**
 * 1.3 Alpha 4 — 航天轨道力学（全部 SI 单位，纯函数无副作用）。
 *
 * <p>核心公式：
 * <ul>
 *   <li>圆轨道速度 v = sqrt(μ / (R + h))</li>
 *   <li>逃逸速度 v_esc = sqrt(2μ / (R + h))</li>
 *   <li>轨道周期 T = 2π sqrt((R + h)³ / μ)</li>
 *   <li>重力加速度 g(h) = μ / (R + h)²</li>
 *   <li>齐奥尔科夫斯基 Δv = Isp · g0 · ln(m0 / mf)</li>
 *   <li>推力 F = ṁ · Isp · g0，质量流 ṁ = F / (Isp · g0)</li>
 *   <li>大气密度 ρ(h) = ρ0 · exp(-h / H)，气动阻力 D = 0.5 ρ v² Cd A</li>
 * </ul>
 * 时间压缩：1 tick = 0.25 s 模拟时间，故 20 tick/s 的游戏 1 秒对应 5 秒飞行时间。
 */
public final class OrbitalMechanics {

    /** 标准重力加速度 (m/s²) */
    public static final double G0 = 9.80665;
    /** 地球标准引力参数 μ = GM (m³/s²) */
    public static final double MU = 3.986004418e14;
    /** 地球平均半径 (m) */
    public static final double PLANET_RADIUS = 6_371_000.0;
    /** 海平面大气密度 (kg/m³) */
    public static final double RHO0 = 1.225;
    /** 大气标高 (m) */
    public static final double SCALE_HEIGHT = 8500.0;
    /** 每 tick 对应的模拟飞行时间 (s) */
    public static final double SIM_SECONDS_PER_TICK = 0.25;
    /** 典型重力损失 + 气动损失预算 (m/s) */
    public static final double ASCENT_LOSS_MS = 1560.0;
    /** 入轨最低高度 (m) */
    public static final double ORBIT_MIN_ALT_M = 160_000.0;

    /** 推进剂配方：比冲 (s) 与 1 mB 压缩推进剂折算质量 (kg/mB)。 */
    public enum Propellant {
        RP1_LOX("RP-1 / LOX 煤油液氧", 311.0, 0.80, "a4s_rp1", "a4s_lox"),
        LH2_LOX("LH2 / LOX 液氢液氧", 452.0, 0.24, "a4s_lh2", "a4s_lox");

        public final String label;
        public final double ispSea;
        public final double kgPerMb;
        public final String fuelId;
        public final String oxidizerId;

        Propellant(String label, double ispSea, double kgPerMb, String fuelId, String oxidizerId) {
            this.label = label;
            this.ispSea = ispSea;
            this.kgPerMb = kgPerMb;
            this.fuelId = fuelId;
            this.oxidizerId = oxidizerId;
        }

        /** 真空比冲：喷管膨胀增益约 +10%。 */
        public double isp(double altM) {
            return ispSea * (1.0 + 0.10 * Units.clamp(altM / ORBIT_MIN_ALT_M, 0.0, 1.0));
        }
    }

    private OrbitalMechanics() {}

    /** 海拔 h (m) 处重力加速度 (m/s²)。 */
    public static double gravity(double altM) {
        double r = PLANET_RADIUS + Math.max(0.0, altM);
        return MU / (r * r);
    }

    /** 海拔 h (m) 处大气密度 (kg/m³)。 */
    public static double airDensity(double altM) {
        return RHO0 * Math.exp(-Math.max(0.0, altM) / SCALE_HEIGHT);
    }

    /** 圆轨道速度 (m/s)。 */
    public static double orbitalSpeed(double altM) {
        return Math.sqrt(MU / (PLANET_RADIUS + Math.max(0.0, altM)));
    }

    /** 逃逸速度 (m/s)。 */
    public static double escapeSpeed(double altM) {
        return Math.sqrt(2.0 * MU / (PLANET_RADIUS + Math.max(0.0, altM)));
    }

    /** 圆轨道周期 (s)。 */
    public static double orbitalPeriod(double altM) {
        double r = PLANET_RADIUS + Math.max(0.0, altM);
        return 2.0 * Math.PI * Math.sqrt(r * r * r / MU);
    }

    /** 从地面到海拔 altM 圆轨道的理想 Δv 预算 (m/s)。 */
    public static double deltaVBudget(double altM) {
        return orbitalSpeed(altM) + ASCENT_LOSS_MS;
    }

    /** 齐奥尔科夫斯基：由初始总质量 m0、结束质量 mf、比冲 isp 计算 Δv (m/s)。 */
    public static double tsiolkovsky(double m0, double mf, double isp) {
        if (m0 <= mf || mf <= 0 || isp <= 0) return 0.0;
        return isp * G0 * Math.log(m0 / mf);
    }

    /** 为达到给定 Δv，所需推进剂质量 (kg)；m0 为起飞总质量。 */
    public static double propellantFor(double m0, double deltaV, double isp) {
        if (m0 <= 0 || deltaV <= 0 || isp <= 0) return 0.0;
        double fraction = 1.0 - Math.exp(-deltaV / (isp * G0));
        return m0 * Units.clamp(fraction, 0.0, 0.98);
    }

    /** 气动阻力 (N)。 */
    public static double drag(double altM, double speedMs, double cd, double areaM2) {
        return 0.5 * airDensity(altM) * speedMs * speedMs * cd * areaM2;
    }

    /** 质量流 (kg/s 模拟时间) = 推力 / (Isp · g0)。 */
    public static double massFlow(double thrustN, double isp) {
        return Math.max(0.0, thrustN) / Math.max(1.0, isp * G0);
    }

    /** 推力 (N) = 质量流 × Isp × g0。 */
    public static double thrust(double massFlowKgS, double isp) {
        return Math.max(0.0, massFlowKgS) * Math.max(1.0, isp * G0);
    }

    /** SI 速查表（供 /space physics 输出）。 */
    public static String[] constants() {
        return new String[] {
                "§b=== 航天轨道力学常数 (SI) ===",
                "§7标准重力 g0 §f" + Units.fmt(G0, 5) + " m/s²",
                "§7地球引力参数 μ §f" + String.format("%.4e", MU) + " m³/s²",
                "§7地球半径 R §f" + Units.fmt(PLANET_RADIUS / 1000.0, 1) + " km",
                "§7海平面大气密度 ρ0 §f" + Units.fmt(RHO0, 3) + " kg/m³ §7| 标高 §f" + Units.fmt(SCALE_HEIGHT / 1000.0, 1) + " km",
                "§7时间压缩 §f1 tick = " + Units.fmt(SIM_SECONDS_PER_TICK, 2) + " s 飞行时间",
                "§7公式 §fv = √(μ/r) · T = 2π√(r³/μ) · Δv = Isp·g0·ln(m0/mf) · F = ṁ·Isp·g0"
        };
    }

    /** 指定目标轨道高度 (km) 的发射预算（以 RP-1/LOX 与 42 t 起飞质量为例）。 */
    public static String[] budget(double targetKm, double dryKg, double propKg) {
        double altM = Math.max(10.0, targetKm) * 1000.0;
        double m0 = dryKg + propKg;
        double dv = deltaVBudget(altM);
        double v = orbitalSpeed(altM);
        double period = orbitalPeriod(altM);
        double g = gravity(altM);
        String[] out = new String[7];
        out[0] = "§b=== 轨道预算 §7| 目标高度 §f" + Units.fmt(targetKm, 1) + " km ===";
        out[1] = "§7圆轨道速度 §f" + Units.speed(v) + " §7| 逃逸速度 §f" + Units.speed(escapeSpeed(altM));
        out[2] = "§7轨道周期 §f" + Units.fmt(period / 60.0, 2) + " min §7| 轨道重力 §f" + Units.fmt(g, 3) + " m/s²";
        out[3] = "§7入轨 Δv 预算 §f" + Units.fmt(dv, 0) + " m/s §7(含 " + Units.fmt(ASCENT_LOSS_MS, 0) + " m/s 重力与气动损失)";
        out[4] = "§7示例起飞质量 §f" + Units.mass(m0) + " §7(干重 " + Units.mass(dryKg)
                + " + 推进剂 " + Units.mass(propKg) + ")";
        for (int i = 0; i < Propellant.values().length; i++) {
            Propellant p = Propellant.values()[i];
            double need = propellantFor(m0, dv, p.ispSea * 1.05);
            double achieved = tsiolkovsky(m0, m0 - Math.min(propKg, need), p.ispSea * 1.05);
            out[5 + i] = "§7" + p.label + " §fIsp " + Units.fmt(p.ispSea, 0) + " s"
                    + " §7| 需推进剂 §f" + Units.mass(need) + " (" + Units.volume(need / p.kgPerMb) + ")"
                    + " §7| 实装 Δv §f" + Units.fmt(achieved, 0) + " m/s"
                    + (propKg >= need ? " §a✔" : " §c✖");
        }
        return out;
    }
}

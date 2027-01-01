package com.owner.techdemo.pr2industry;

/**
 * 1.3 Prerelease 2 — 矿山采选 / 冶金轧制 / 厂房基建全 SI 工程物理。
 *
 * <p>纯科技：所有公式、单位与常数均来自真实采矿工程、冶金热力学、轧制力学与结构工程；
 * 零魔法、零奇幻、零玄学。
 */
public final class Pr2Mechanics {

    // ---- 采掘与破碎常数（SI）----
    public static final double ROCK_DENSITY = 2650.0;      // kg/m³ 铁矿石/围岩堆积密度
    public static final double COAL_DENSITY = 1350.0;      // kg/m³ 块煤
    public static final double DRILL_TORQUE = 480.0;       // N·m 凿岩回转扭矩
    public static final double DRILL_RPM = 180.0;          // rad/min? -> 180 RPM = 3 r/s
    public static final double DRILL_THRUST = 18000.0;     // N 推进轴压力
    public static final double DRILL_BIT_AREA = 0.0045;    // m² φ76 mm 钻头截面积
    public static final double EXCAVATOR_BUCKET_M3 = 2.4;  // m³ 斗容
    public static final double EXCAVATOR_CYCLE_S = 14.0;   // s 单斗循环
    public static final double EXCAVATOR_FILL = 0.86;      // 充满系数
    public static final double BOND_WI = 12.7;             // kWh/t 铁矿石邦德功指数
    public static final double BELT_WIDTH = 0.8;           // m 皮带宽度
    public static final double BELT_LOAD_HEIGHT = 0.12;    // m 料层等效高度
    public static final double BELT_SPEED = 1.6;           // m/s 带速
    public static final double BELT_ROLL_RES = 0.025;      // 托辊阻力系数
    public static final double BELT_EFF = 0.88;            // 传动效率

    // ---- 冶金与轧制常数（SI）----
    public static final double BLAST_TEMP_C = 1450.0;      // °C 铁水出炉温度
    public static final double HOT_BLAST_C = 950.0;        // °C 热风预热温度
    public static final double COKE_RATE = 0.52;           // kg 焦炭 / kg 铁水（焦比）
    public static final double IRON_CP = 0.82;             // kJ/(kg·K) 钢液/钢坯比热
    public static final double STEEL_DENSITY = 7850.0;     // kg/m³
    public static final double REHEAT_C = 1250.0;          // °C 板坯加热温度
    public static final double ROLL_RADIUS = 0.32;         // m 工作辊半径
    public static final double ROLL_WIDTH = 1.20;          // m 辊身宽度
    public static final double ROLL_H0 = 0.220;            // m 入口板坯厚
    public static final double ROLL_H1 = 0.040;            // m 出口热轧板厚
    public static final double FLOW_STRESS_MPA = 145.0;    // MPa 1250°C 低碳钢流动应力
    public static final double QP_FACTOR = 1.25;           // 轧制力修正系数
    public static final double QUENCH_HTC = 1200.0;        // W/(m²·K) 水冷淬火换热系数
    public static final double QUENCH_BATH_C = 35.0;       // °C 淬火介质温度
    public static final double HV_TO_HRC_A = 0.071;        // HV→HRC 经验换算斜率
    public static final double HV_TO_HRC_B = 12.7;         // HV→HRC 截距（HV>250）

    // ---- 厂房与物流常数（SI）----
    public static final double WATER_CEMENT_RATIO = 0.45;  // 水灰比 w/c
    public static final double ABRAMS_A = 105.0;           // MPa Abrams 系数 A
    public static final double ABRAMS_B = 3.15;            // Abrams 系数 B
    public static final double CRANE_LOAD_N = 24500.0;     // N 2.5 t 额定起重
    public static final double CRANE_RADIUS = 4.2;         // m 幅度
    public static final double STABILITY_FACTOR = 1.65;    // 倾覆稳定系数 K ≥ 1.5
    public static final double PALLET_KG = 850.0;          // kg 标准钢托盘载重
    public static final double SECONDS_PER_TICK = 3.6;     // 20 tick/s -> 秒/工位周期

    /** Teale 比能：E_s = F/A + 2π·RPM·T/A（MJ/m³）。 */
    public static double specificEnergy(double thrustN, double rpm, double torqueNm, double areaM2) {
        if (areaM2 <= 1e-9) return 0.0;
        return (thrustN + 2.0 * Math.PI * (rpm / 60.0) * torqueNm) / areaM2 / 1_000_000.0;
    }

    /** 钻进穿透率 ROP = P / (E_s · A)（m/h），P 为轴功率 kW。 */
    public static double penetrationRate(double shaftKw, double specificEnergyMjM3, double areaM2) {
        double denom = specificEnergyMjM3 * 1_000_000.0 * areaM2; // W
        return denom <= 1e-9 ? 0.0 : shaftKw * 1000.0 / denom * 3600.0;
    }

    /** 挖掘机理论产能 Q = V·ρ·η / T_cycle（t/h）。 */
    public static double excavatorTph(double bucketM3, double densityKgM3, double fill, double cycleS) {
        if (cycleS <= 1e-9) return 0.0;
        return bucketM3 * densityKgM3 * fill / cycleS * 3.6;
    }

    /** 邦德破碎功耗 W = 10·Wi·(1/√P80 − 1/√F80)（kWh/t），粒度 μm。 */
    public static double bondWorkKwhT(double wi, double feedUm, double productUm) {
        if (feedUm <= 0 || productUm <= 0) return 0.0;
        return 10.0 * wi * (1.0 / Math.sqrt(productUm) - 1.0 / Math.sqrt(feedUm));
    }

    /** 破碎比 i = F80 / P80。 */
    public static double reductionRatio(double feedUm, double productUm) {
        return productUm <= 1e-9 ? 0.0 : feedUm / productUm;
    }

    /** 振动筛筛分效率 E = (C − U)/(F − U)（无量纲，0..1）。 */
    public static double screenEfficiency(double feedFines, double overflowFines, double underflowFines) {
        double d = feedFines - overflowFines;
        return Math.abs(d) < 1e-9 ? 0.0 : clamp((feedFines - underflowFines) / d, 0.0, 1.0);
    }

    /** 磁选/浮选回收率 R = m_c·β / (m_f·α)。 */
    public static double recovery(double concMassKg, double concGrade, double feedMassKg, double feedGrade) {
        double d = feedMassKg * feedGrade;
        return d <= 1e-9 ? 0.0 : clamp(concMassKg * concGrade / d, 0.0, 1.0);
    }

    /** 带式输送机截面积 A = b·h（m²）。 */
    public static double beltArea(double widthM, double loadHeightM) {
        return widthM * loadHeightM;
    }

    /** 带式输送机运力 Q = 3600·A·v·ρ（t/h）。 */
    public static double beltTph(double areaM2, double speedMs, double densityKgM3) {
        return 3600.0 * areaM2 * speedMs * densityKgM3 / 1000.0;
    }

    /** 带式输送机有效张力 F_e = f·L·g·(m_R + m_G) + m_G·g·sinθ（N）。 */
    public static double beltEffectiveForce(double rollRes, double lengthM, double massPerM, double angleDeg) {
        double g = 9.80665;
        return rollRes * lengthM * g * massPerM + massPerM * lengthM * g * Math.sin(Math.toRadians(angleDeg));
    }

    /** 带式输送机轴功率 P = F_e·v / η（kW）。 */
    public static double beltPowerKw(double forceN, double speedMs, double eff) {
        return eff <= 1e-9 ? 0.0 : forceN * speedMs / eff / 1000.0;
    }

    /** 高炉热风显热 Q = ṁ·c_p·ΔT（kW），ṁ kg/s、c_p kJ/(kg·K)。 */
    public static double blastHeatKw(double massFlowKgS, double cpKjKgK, double deltaTK) {
        return massFlowKgS * cpKjKgK * deltaTK;
    }

    /** 钢坯加热/冷却显热 Q = m·c_p·ΔT（kJ）。 */
    public static double sensibleHeatKj(double massKg, double cpKjKgK, double deltaTK) {
        return massKg * cpKjKgK * deltaTK;
    }

    /** Chvorinov 凝固时间 t_s = C_m·(V/A)^n（s），模数 V/A 单位 m。 */
    public static double chvorinovSeconds(double modulusM, double cm, double n) {
        return cm * Math.pow(Math.max(0.0, modulusM), n);
    }

    /** 连铸拉坯速度 v_c = 凝固厚度 / t_s（m/min）。 */
    public static double castingSpeedMPerMin(double thicknessM, double solidificationS) {
        return solidificationS <= 1e-9 ? 0.0 : thicknessM / solidificationS * 60.0;
    }

    /** 轧制压下量 Δh = h₀ − h₁（mm）。 */
    public static double draftMm(double h0M, double h1M) {
        return (h0M - h1M) * 1000.0;
    }

    /** 延伸系数 λ = h₀ / h₁。 */
    public static double elongation(double h0M, double h1M) {
        return h1M <= 1e-9 ? 0.0 : h0M / h1M;
    }

    /** 接触弧长 L = √(R·Δh)（m）。 */
    public static double contactLengthM(double rollRadiusM, double draftM) {
        return Math.sqrt(Math.max(0.0, rollRadiusM * draftM));
    }

    /** 轧制力 F = w·L·σ·Q_p（N），σ 为 MPa（×10⁶ Pa）。 */
    public static double rollingForceN(double widthM, double contactLengthM, double flowStressMPa, double qp) {
        return widthM * contactLengthM * flowStressMPa * 1_000_000.0 * qp;
    }

    /** 轧制功率 P = F·v_roll（kW）。 */
    public static double rollingPowerKw(double forceN, double rollSpeedMs) {
        return forceN * rollSpeedMs / 1000.0;
    }

    /** 淬火瞬态冷却速率 dT/dt = h·A·(T−T_∞)/(ρ·V·c_p)（K/s）。 */
    public static double coolingRateKs(double htcWm2K, double areaM2, double tempC, double bathC,
                                       double densityKgM3, double volumeM3, double cpJkgK) {
        double denom = densityKgM3 * volumeM3 * cpJkgK;
        return denom <= 1e-9 ? 0.0 : htcWm2K * areaM2 * Math.max(0.0, tempC - bathC) / denom;
    }

    /** HV → HRC 经验换算（HV > 250 适用）。 */
    public static double hrcFromHv(double hv) {
        return hv <= 250 ? 0.0 : clamp(hv * HV_TO_HRC_A - HV_TO_HRC_B, 0.0, 70.0);
    }

    /** Abrams 混凝土抗压强度 f_c = A / B^(w/c)（MPa）。 */
    public static double concreteStrengthMpa(double wc) {
        return wc <= 0.05 ? 0.0 : ABRAMS_A / Math.pow(ABRAMS_B, wc);
    }

    /** 起重机力矩 M = F·r（kN·m）。 */
    public static double craneMomentKnm(double forceN, double radiusM) {
        return forceN * radiusM / 1000.0;
    }

    /** 倾覆稳定系数 K = M_stab / M_overturn。 */
    public static double overturnStability(double stabilizingKnm, double overturningKnm) {
        return overturningKnm <= 1e-9 ? 99.0 : stabilizingKnm / overturningKnm;
    }

    public static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    public static String tph(double v) { return String.format("%.2f t/h", v); }
    public static String kw(double v) { return String.format("%.2f kW", v); }
    public static String mpa(double v) { return String.format("%.1f MPa", v); }
    public static String knm(double v) { return String.format("%.1f kN·m", v); }
    public static String pct(double v) { return String.format("%.1f%%", v * 100.0); }

    public static String[] constants() {
        double es = specificEnergy(DRILL_THRUST, DRILL_RPM, DRILL_TORQUE, DRILL_BIT_AREA);
        double exTph = excavatorTph(EXCAVATOR_BUCKET_M3, ROCK_DENSITY, EXCAVATOR_FILL, EXCAVATOR_CYCLE_S);
        double bond = bondWorkKwhT(BOND_WI, 250_000.0, 12_000.0);
        double drop = draftMm(ROLL_H0, ROLL_H1);
        double lc = contactLengthM(ROLL_RADIUS, drop / 1000.0);
        double rf = rollingForceN(ROLL_WIDTH, lc, FLOW_STRESS_MPA, QP_FACTOR);
        return new String[]{
                "§b=== Prerelease 2 工程常数（SI）===",
                "§7[采掘] §fTeale 比能 E_s = " + String.format("%.1f MJ/m³", es)
                        + " §7| 斗轮产能 Q = " + tph(exTph),
                "§7[破碎] §f邦德功指数 W_i = " + BOND_WI + " kWh/t"
                        + " §7| 250mm→12mm 功耗 " + String.format("%.2f kWh/t", bond),
                "§7[输送] §f带速 " + BELT_SPEED + " m/s §7| 运力 "
                        + tph(beltTph(beltArea(BELT_WIDTH, BELT_LOAD_HEIGHT), BELT_SPEED, ROCK_DENSITY)),
                "§7[高炉] §f铁水 " + BLAST_TEMP_C + " °C §7| 热风 " + HOT_BLAST_C + " °C"
                        + " §7| 焦比 " + COKE_RATE + " kg/kg",
                "§7[轧制] §f压下量 " + String.format("%.0f mm", drop)
                        + " §7| 接触弧 " + String.format("%.3f m", lc)
                        + " §7| 轧制力 " + String.format("%.2f MN", rf / 1_000_000.0),
                "§7[混凝土] §fw/c = " + WATER_CEMENT_RATIO
                        + " §7| f_c = " + mpa(concreteStrengthMpa(WATER_CEMENT_RATIO)),
                "§7[起重] §f额定力矩 " + knm(craneMomentKnm(CRANE_LOAD_N, CRANE_RADIUS))
                        + " §7| 稳定系数 K ≥ 1.5"
        };
    }

    public static String[] miningReport(double bucketM3, double cycleS, double beltM, double beltAngleDeg) {
        double q = excavatorTph(bucketM3, ROCK_DENSITY, EXCAVATOR_FILL, cycleS);
        double area = beltArea(BELT_WIDTH, BELT_LOAD_HEIGHT);
        double beltQ = beltTph(area, BELT_SPEED, ROCK_DENSITY);
        double massPerM = area * ROCK_DENSITY;
        double fe = beltEffectiveForce(BELT_ROLL_RES, beltM, massPerM, beltAngleDeg);
        double bp = beltPowerKw(fe, BELT_SPEED, BELT_EFF);
        return new String[]{
                "§b=== 采掘与带式输送计算（SI）===",
                "§7斗容 §f" + bucketM3 + " m³ §7| 循环 §f" + cycleS + " s"
                        + " §7| 产能 §a" + tph(q),
                "§7皮带 §f" + BELT_WIDTH + "×" + BELT_LOAD_HEIGHT + " m"
                        + " §7| 带速 " + BELT_SPEED + " m/s §7| 运力 §a" + tph(beltQ),
                "§7机长 §f" + beltM + " m §7| 倾角 " + beltAngleDeg + "°"
                        + " §7| 有效张力 " + String.format("%.2f kN", fe / 1000.0)
                        + " §7| 轴功率 " + kw(bp)
        };
    }

    public static String[] rollingReport(double h0Mm, double h1Mm, double tempC, double speedMs) {
        double drop = draftMm(h0Mm / 1000.0, h1Mm / 1000.0);
        double lam = elongation(h0Mm / 1000.0, h1Mm / 1000.0);
        double lc = contactLengthM(ROLL_RADIUS, drop / 1000.0);
        double sigma = FLOW_STRESS_MPA * Math.exp(-0.0012 * Math.max(0.0, tempC - REHEAT_C));
        double f = rollingForceN(ROLL_WIDTH, lc, sigma, QP_FACTOR);
        double p = rollingPowerKw(f, speedMs);
        return new String[]{
                "§b=== 轧制力与功率计算（SI）===",
                "§7入口 §f" + h0Mm + " mm §7→ 出口 " + h1Mm + " mm"
                        + " §7| 压下量 " + String.format("%.0f mm", drop)
                        + " §7| 延伸 λ = " + String.format("%.2f", lam),
                "§7温度 §f" + tempC + " °C §7| 流动应力 " + mpa(sigma)
                        + " §7| 接触弧 " + String.format("%.3f m", lc),
                "§7轧制力 §a" + String.format("%.2f MN", f / 1_000_000.0)
                        + " §7| 轧制功率 §a" + kw(p)
        };
    }

    public static String[] metallurgyReport(double billetKg, double startC, double endC, double solidS) {
        double q = sensibleHeatKj(billetKg, IRON_CP, startC - endC);
        double vc = castingSpeedMPerMin(0.22, solidS);
        double rate = coolingRateKs(QUENCH_HTC, 0.16, 850.0, QUENCH_BATH_C,
                STEEL_DENSITY, 0.004, 680.0);
        return new String[]{
                "§b=== 冶金热工与连铸（SI）===",
                "§7钢坯 §f" + billetKg + " kg §7| " + startC + "→" + endC + " °C"
                        + " §7| 显热 " + String.format("%.0f kJ", q),
                "§7Chvorinov 凝固 §f" + String.format("%.1f s", solidS)
                        + " §7| 拉坯速度 §a" + String.format("%.2f m/min", vc),
                "§7水冷淬火初始冷速 §a" + String.format("%.1f K/s", rate)
                        + " §7| HV 620 → " + String.format("%.1f HRC", hrcFromHv(620))
        };
    }

    private Pr2Mechanics() {}
}

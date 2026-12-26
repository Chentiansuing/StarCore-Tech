package com.owner.techdemo.a5deepspace;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a4space.OrbitalMechanics;

/**
 * 1.3 Alpha 5 — 深空工程力学（全部 SI 单位，纯函数无副作用）。
 *
 * <p>核心公式：
 * <ul>
 *   <li>霍曼转移：Δv₁ = √(μ/r₁)·(√(2r₂/(r₁+r₂)) − 1)，Δv₂ = √(μ/r₂)·(1 − √(2r₁/(r₁+r₂)))，
 *       转移时间 t = π√(a³/μ)，a = (r₁+r₂)/2</li>
 *   <li>地球同步轨道：r = (μT²/4π²)^(1/3)，T = 86164.0905 s（恒星日）</li>
 *   <li>太空电梯单位质量缆绳比强度需求：σ/ρ ≥ ∫g(h)dh = μ(1/R − 1/(R+h)) ≈ 47.4 MJ/kg</li>
 *   <li>D-T 聚变：²H + ³H → ⁴He + n + 17.6 MeV；每 mol 反应对释放 17.6 MeV·N_A ≈ 4.717×10⁵ kWh (471.7 MWh)</li>
 *   <li>深空通信单向光行时：t = d / c，c = 299792458 m/s</li>
 *   <li>闭环生命维持：人均 O₂ 0.84 kg/d、CO₂ 1.00 kg/d、水 3.0 kg/d、基础热负荷 100 W</li>
 * </ul>
 */
public final class DeepSpaceMechanics {

    /** 真空光速 (m/s) */
    public static final double C = 299_792_458.0;
    /** 天文单位 (m) */
    public static final double AU = 1.495978707e11;
    /** 阿伏伽德罗常数 (1/mol) */
    public static final double AVOGADRO = 6.02214076e23;
    /** 恒星日 (s) */
    public static final double SIDEREAL_DAY = 86164.0905;
    /** D-T 单反应释放能量 (MeV) */
    public static final double DT_MEV = 17.6;
    /** 1 eV 的焦耳数 */
    public static final double J_PER_EV = 1.602176634e-19;
    /** 每人每天氧气消耗 (kg/d) */
    public static final double O2_KG_PER_PERSON_DAY = 0.84;
    /** 每人每天二氧化碳呼出 (kg/d) */
    public static final double CO2_KG_PER_PERSON_DAY = 1.00;
    /** 每人每天水循环补损 (kg/d) */
    public static final double WATER_KG_PER_PERSON_DAY = 3.0;
    /** 每人基础代谢热负荷 (W) */
    public static final double BODY_HEAT_W = 100.0;
    /** 离子推进器典型比冲 (s)，氙工质霍尔/栅极离子推力器 */
    public static final double ION_ISP = 3000.0;
    /** 离子推进器额定推力 (N) */
    public static final double ION_THRUST_N = 0.24;

    private DeepSpaceMechanics() {}

    /** 地球同步轨道高度 (m)。 */
    public static double geoAltM() {
        double mu = OrbitalMechanics.MU;
        double r = Math.cbrt(mu * SIDEREAL_DAY * SIDEREAL_DAY / (4.0 * Math.PI * Math.PI));
        return r - OrbitalMechanics.PLANET_RADIUS;
    }

    /** 霍曼转移两次点火总 Δv (m/s)；r1M/r2M 为轨道半径 (m)。 */
    public static double hohmannDeltaV(double r1M, double r2M) {
        if (r1M <= 0 || r2M <= 0) return 0.0;
        double mu = OrbitalMechanics.MU;
        double half = 2.0 * r2M / (r1M + r2M);
        double dv1 = Math.sqrt(mu / r1M) * Math.abs(Math.sqrt(half) - 1.0);
        double dv2 = Math.sqrt(mu / r2M) * Math.abs(1.0 - Math.sqrt(2.0 * r1M / (r1M + r2M)));
        return dv1 + dv2;
    }

    /** 霍曼转移半长轴 (m)。 */
    public static double hohmannSemiMajor(double r1M, double r2M) {
        return 0.5 * (r1M + r2M);
    }

    /** 霍曼转移飞行时间 (s) = 半个椭圆轨道周期。 */
    public static double hohmannTime(double r1M, double r2M) {
        double a = hohmannSemiMajor(r1M, r2M);
        return Math.PI * Math.sqrt(a * a * a / OrbitalMechanics.MU);
    }

    /** 太空电梯从地面到高度 altM 的单位质量缆绳所需比强度 σ/ρ (m²/s² = J/kg)。 */
    public static double elevatorSpecificStrength(double altM) {
        double r = OrbitalMechanics.PLANET_RADIUS;
        double top = r + Math.max(0.0, altM);
        return OrbitalMechanics.MU * (1.0 / r - 1.0 / top);
    }

    /** 缆绳线密度 λ (kg/m) 下，地面锚点承受的静态张力 (N)。 */
    public static double elevatorTension(double altM, double lambdaKgM) {
        return elevatorSpecificStrength(altM) * Math.max(0.0, lambdaKgM);
    }

    /** 每 mol D-T 燃料对释放能量 (J)。 */
    public static double dtJoulePerMol() {
        return DT_MEV * 1e6 * J_PER_EV * AVOGADRO;
    }

    /** 每 mol D-T 燃料对释放能量 (kWh)。 */
    public static double dtKwhPerMol() {
        return dtJoulePerMol() / Units.J_PER_KWH;
    }

    /** D-T 燃料质量 5 g/mol 对应的比能 (J/kg)。 */
    public static double dtSpecificEnergy() {
        return dtJoulePerMol() / 0.005;
    }

    /** 燃烧 molMol 摩尔 D-T 在热效率 eff 下可发电功率 (kW)，持续 seconds 秒。 */
    public static double fusionPowerKw(double molMol, double seconds, double eff) {
        if (seconds <= 0) return 0.0;
        return dtJoulePerMol() * Math.max(0.0, molMol) * Units.clamp(eff, 0.0, 1.0)
                / seconds / 1000.0;
    }

    /** 单向光行时 (s)，distanceM 为距离 (m)。 */
    public static double lightDelay(double distanceM) {
        return Math.max(0.0, distanceM) / C;
    }

    /** 深空物理常数速查表。 */
    public static String[] constants() {
        return new String[] {
                "§b=== 深空工程力学常数 (SI) ===",
                "§7真空光速 c §f" + String.format("%.0f", C) + " m/s §7| 天文单位 §f" + Units.distance(AU),
                "§7地球同步轨道高度 §f" + Units.distance(geoAltM()) + " §7(恒星日 §f" + Units.fmt(SIDEREAL_DAY, 1) + " s)",
                "§7电梯缆绳比强度需求 §f" + Units.fmt(elevatorSpecificStrength(geoAltM()) / 1e6, 2) + " MJ/kg",
                "§7D-T 聚变 §f17.6 MeV/反应 §7| §f" + Units.fmt(dtKwhPerMol(), 1) + " kWh/mol §7(5 g 燃料对)",
                "§7离子推进 §fIsp " + Units.fmt(ION_ISP, 0) + " s §7| 推力 §f" + Units.fmt(ION_THRUST_N, 2) + " N",
                "§7生命维持 §fO₂ " + Units.fmt(O2_KG_PER_PERSON_DAY, 2) + " kg/d · CO₂ "
                        + Units.fmt(CO2_KG_PER_PERSON_DAY, 2) + " kg/d · 水 " + Units.fmt(WATER_KG_PER_PERSON_DAY, 1) + " kg/d",
                "§7公式 §fΔv_H = √(μ/r₁)(√(2r₂/(r₁+r₂))−1) + √(μ/r₂)(1−√(2r₁/(r₁+r₂))) · t = d/c · E = mc²"
        };
    }

    /** 霍曼转移报告（输入为轨道高度 km）。 */
    public static String[] hohmann(double alt1Km, double alt2Km) {
        double r1 = OrbitalMechanics.PLANET_RADIUS + Math.max(100.0, alt1Km) * 1000.0;
        double r2 = OrbitalMechanics.PLANET_RADIUS + Math.max(100.0, alt2Km) * 1000.0;
        double dv = hohmannDeltaV(r1, r2);
        double t = hohmannTime(r1, r2);
        double v1 = OrbitalMechanics.orbitalSpeed(r1 - OrbitalMechanics.PLANET_RADIUS);
        double v2 = OrbitalMechanics.orbitalSpeed(r2 - OrbitalMechanics.PLANET_RADIUS);
        double ionPropKg = 0.0;
        if (dv > 0 && ION_ISP > 0) {
            // 以 1200 kg 探测器估算离子推进剂消耗
            ionPropKg = OrbitalMechanics.propellantFor(1200.0, dv, ION_ISP);
        }
        return new String[] {
                "§b=== 霍曼转移预算 §7| §f" + Units.fmt(alt1Km, 0) + " km → " + Units.fmt(alt2Km, 0) + " km ===",
                "§7初始/目标圆轨道速度 §f" + Units.speed(v1) + " §7→ §f" + Units.speed(v2),
                "§7两次点火总 Δv §f" + Units.fmt(dv, 1) + " m/s §7| 转移时间 §f" + Units.fmt(t / 3600.0, 2) + " h",
                "§7半长轴 §f" + Units.distance(hohmannSemiMajor(r1, r2) - OrbitalMechanics.PLANET_RADIUS),
                "§7离子推进估算 (Isp " + Units.fmt(ION_ISP, 0) + " s, 1.2 t) §f氙工质 " + Units.mass(ionPropKg)
        };
    }

    /** D-T 聚变能量报告。 */
    public static String[] fusion(double molMol) {
        double mol = Math.max(0.0, molMol);
        double joule = dtJoulePerMol() * mol;
        double kwh = joule / Units.J_PER_KWH;
        double kg = mol * 0.005;
        double mEq = joule / (299792458.0 * 299792458.0);
        return new String[] {
                "§b=== D-T 聚变能量核算 §7| ²H + ³H → ⁴He + n + 17.6 MeV ===",
                "§7燃料 §f" + Units.fmt(mol, 3) + " mol 反应对 §7| 质量 §f" + Units.fmt(kg, 4) + " kg",
                "§7释放能量 §f" + Units.fmt(joule / 1e9, 3) + " GJ §7= §f" + Units.fmt(kwh, 1) + " kWh",
                "§7质量亏损 §f" + String.format("%.6e", mEq) + " kg §7| 比能 §f"
                        + Units.fmt(dtSpecificEnergy() / 1e12, 2) + " TJ/kg",
                "§7热电转换 42% §f" + Units.fmt(kwh * 0.42, 1) + " kWh §7| 冷却排热 58% §f"
                        + Units.fmt(kwh * 0.58, 1) + " kWh"
        };
    }

    /** 光速通信延迟报告（输入距离 AU）。 */
    public static String[] delay(double au) {
        double dist = Math.max(0.0, au) * AU;
        double oneWay = lightDelay(dist);
        return new String[] {
                "§b=== 深空通信光行时 §7| 距离 §f" + Units.fmt(au, 3) + " AU (" + Units.distance(dist) + ") ===",
                "§7单向延迟 §f" + Units.fmt(oneWay, 2) + " s §7| 往返握手 §f" + Units.fmt(oneWay * 2.0, 2) + " s",
                "§7地月单向 §f" + Units.fmt(lightDelay(3.844e8), 2) + " s"
                        + " §7| 地火最近 §f" + Units.fmt(lightDelay(5.46e10) / 60.0, 2) + " min"
                        + " §7| 地火最远 §f" + Units.fmt(lightDelay(4.01e11) / 60.0, 2) + " min"
        };
    }
}

package com.owner.techdemo.pr6chem;

import java.util.Locale;

/**
 * 1.3 Prerelease 6 — 完整化学工程与矿物加工 SI 物理。
 * 覆盖：摩尔与化学计量、浓度与稀释、 pH / pOH / Henderson-Hasselbalch、
 * 理想气体、Raoult 定律、沸点升高/凝固点降低、结晶物料衡算、筛分效率、
 * 传动粉碎轮功率与粉碎比、法拉第电解与能斯特方程。
 */
public final class ChemMechanics {

    public static final double R_GAS = 8.314462618;          // J/(mol·K)
    public static final double FARADAY = 96485.33212;        // C/mol
    public static final double RHO_BRINE = 1200.0;           // kg/m³ 饱和盐水
    public static final double RHO_SALT = 2160.0;            // kg/m³ 固体 NaCl
    public static final double CP_BRINE = 3350.0;            // J/(kg·K)
    public static final double H_VAP_WATER = 2_257_000.0;    // J/kg
    public static final double SOLUBILITY_NACL_20C = 35.9;   // g NaCl / 100 g H2O
    public static final double SOLUBILITY_NACL_100C = 39.1;  // g NaCl / 100 g H2O
    public static final double KB_WATER = 1.86;              // K·kg/mol 凝固点降低常数
    public static final double KB_BOIL_WATER = 0.512;        // K·kg/mol 沸点升高常数
    public static final double KSP_NACL = 37.8;              // (mol/L)² 近似 25°C

    // 矿石筛网基准（标准泰勒筛系列）
    public static final double SCREEN_MESH = 20.0;           // 目/inch
    public static final double SCREEN_APERTURE_MM = 0.841;   // 20 目孔径
    public static final double SCREEN_AREA_M2 = 2.4;
    public static final double SCREEN_AMP_MM = 3.5;
    public static final double SCREEN_HZ = 16.0;

    // 传动粉碎轮基准（对接 Beta 4 轴系）
    public static final double CRUSH_WHEEL_R_M = 0.24;
    public static final double CRUSH_TORQUE_NM = 420.0;
    public static final double CRUSH_RPM = 90.0;
    public static final double CRUSH_MU = 0.42;
    public static final double CRUSH_NORMAL_N = 18_000.0;

    /** 物质的量 n = m / M，mol。 */
    public static double moles(double massG, double molarMassGmol) {
        return molarMassGmol <= 1e-9 ? 0.0 : massG / molarMassGmol;
    }

    /** 质量 m = n·M，g。 */
    public static double massG(double moles, double molarMassGmol) { return moles * molarMassGmol; }

    /** 物质的量浓度 c = n/V，mol/L。 */
    public static double molarity(double moles, double volumeL) {
        return volumeL <= 1e-9 ? 0.0 : moles / volumeL;
    }

    /** 稀释定律 c₁V₁ = c₂V₂。 */
    public static double diluteVolumeL(double c1, double v1L, double c2) {
        return c2 <= 1e-9 ? 0.0 : c1 * v1L / c2;
    }

    /** pH = −log₁₀([H⁺])。 */
    public static double ph(double hMolL) {
        return hMolL <= 1e-14 ? 14.0 : -Math.log10(hMolL);
    }

    /** [H⁺] = 10^(−pH)，mol/L。 */
    public static double hFromPh(double ph) { return Math.pow(10.0, -ph); }

    /** 强酸/强碱中和后 pH（等体积混合）。 */
    public static double neutralizePh(double acidMolL, double baseMolL, double acidVolL, double baseVolL) {
        double na = acidMolL * acidVolL, nb = baseMolL * baseVolL;
        double vt = acidVolL + baseVolL;
        if (vt <= 1e-9) return 7.0;
        double excess = na - nb;
        if (Math.abs(excess) < 1e-9) return 7.0;
        return excess > 0 ? ph(excess / vt) : 14.0 + Math.log10(Math.abs(excess) / vt);
    }

    /** Henderson-Hasselbalch：pH = pKa + log₁₀([A⁻]/[HA])。 */
    public static double bufferPh(double pka, double baseMolL, double acidMolL) {
        return acidMolL <= 1e-9 ? 14.0 : pka + Math.log10(Math.max(1e-9, baseMolL) / acidMolL);
    }

    /** 理想气体状态方程 PV = nRT，V = nRT/P，m³。 */
    public static double gasVolumeM3(double moles, double tempK, double pressureKpa) {
        return pressureKpa <= 1e-9 ? 0.0 : moles * R_GAS * tempK / (pressureKpa * 1000.0);
    }

    /** 理想气体压强 P = nRT/V，kPa。 */
    public static double gasPressureKpa(double moles, double tempK, double volumeM3) {
        return volumeM3 <= 1e-9 ? 0.0 : moles * R_GAS * tempK / volumeM3 / 1000.0;
    }

    /** Raoult 定律：溶液蒸气压 p = x_solvent·p°。 */
    public static double raoultPressureKpa(double xSolvent, double pureKpa) { return xSolvent * pureKpa; }

    /** 沸点升高 ΔT_b = i·K_b·m。 */
    public static double boilingElevationK(double vanthoff, double molality, double kb) {
        return vanthoff * molality * kb;
    }

    /** 凝固点降低 ΔT_f = i·K_f·m。 */
    public static double freezingDepressionK(double vanthoff, double molality, double kf) {
        return vanthoff * molality * kf;
    }

    /** 饱和食盐水溶解度上限（g NaCl / 100 g 水），20~100°C 线性插值。 */
    public static double naclSolubility(double tempC) {
        double t = Math.max(20.0, Math.min(100.0, tempC));
        return SOLUBILITY_NACL_20C + (SOLUBILITY_NACL_100C - SOLUBILITY_NACL_20C) * (t - 20.0) / 80.0;
    }

    /** 蒸发结晶所需热量 Q = ṁ·h_fg，kW。 */
    public static double evaporationKw(double waterKgS) { return waterKgS * H_VAP_WATER / 1000.0; }

    /** 结晶产率（质量守恒）：粗盐 m_feed 含水率 w_wet、纯度 p_feed，细盐回收率 η。 */
    public static double refinedSaltKg(double feedKg, double purity, double recovery) {
        return feedKg * purity * recovery;
    }

    /** 筛分效率 E = (筛下物中细粒质量 / 入料中细粒质量) × 100%，%。 */
    public static double screeningEfficiencyPct(double feedFineKg, double undersizeFineKg) {
        return feedFineKg <= 1e-9 ? 0.0 : 100.0 * undersizeFineKg / feedFineKg;
    }

    /** 振动筛处理量 Q = 3600·A·v·ρ·η，t/h（近似的体积通量 × 堆积密度）。 */
    public static double screenThroughputTh(double areaM2, double speedMs, double bulkDensityKgM3, double eff) {
        return 3.6 * areaM2 * speedMs * bulkDensityKgM3 * eff / 1000.0;
    }

    /** 泰勒筛目数 → 孔径 mm：d ≈ 25.4 / mesh（近似线径忽略）。 */
    public static double meshToMm(double mesh) { return mesh <= 1e-6 ? 0.0 : 25.4 / mesh; }

    /** 传动粉碎轮线速度 v = ω·r，m/s。 */
    public static double wheelSpeedMs(double rpm, double radiusM) {
        return rpm * Math.PI / 30.0 * radiusM;
    }

    /** 传动粉碎轮轴功率 P = τ·ω，kW。 */
    public static double wheelPowerKw(double torqueNm, double rpm) {
        return torqueNm * rpm * Math.PI / 30.0 / 1000.0;
    }

    /** 对撞粉碎轮摩擦破碎力 F = μ·N，N。 */
    public static double crushForceN(double mu, double normalN) { return mu * normalN; }

    /** 粉碎比 R = d_feed / d_product。 */
    public static double reductionRatio(double feedMm, double productMm) {
        return productMm <= 1e-9 ? 0.0 : feedMm / productMm;
    }

    /** 邦德功耗 W = 10·Wi·(1/√P80 − 1/√F80)，kWh/t（µm）。 */
    public static double bondKwhT(double workIndex, double p80Um, double f80Um) {
        if (p80Um <= 1e-6 || f80Um <= 1e-6) return 0.0;
        return 10.0 * workIndex * (1.0 / Math.sqrt(p80Um) - 1.0 / Math.sqrt(f80Um));
    }

    /** 法拉第电解：m = (I·t·M)/(z·F)，g。 */
    public static double electrolysisMassG(double currentA, double seconds, double molarMass, int electrons) {
        return electrons <= 0 ? 0.0 : currentA * seconds * molarMass / (electrons * FARADAY);
    }

    /** 能斯特方程 E = E° − (RT/nF)·ln(Q)，V。 */
    public static double nernstV(double e0V, int electrons, double tempK, double q) {
        if (electrons <= 0 || q <= 1e-12) return e0V;
        return e0V - (R_GAS * tempK / (electrons * FARADAY)) * Math.log(q);
    }

    /** 反应过量判定与理论产率：按化学计量摩尔比求限制反应物。 */
    public static double limitingYieldMol(double molA, double coeffA, double molB, double coeffB, double coeffProduct) {
        if (coeffA <= 0 || coeffB <= 0) return 0.0;
        return Math.min(molA / coeffA, molB / coeffB) * coeffProduct;
    }

    public static String[] report() {
        double mNacl = ChemElements.molarMass("NaCl");
        double n = moles(584.4, mNacl);
        double sol20 = naclSolubility(20.0);
        double screenQ = screenThroughputTh(SCREEN_AREA_M2, 0.45, 1650.0, 0.88);
        double v = wheelSpeedMs(CRUSH_RPM, CRUSH_WHEEL_R_M);
        return new String[]{
                "§b=== Prerelease 6 · 完整化学 / 矿物加工 SI 校核 ===",
                "§f[元素] IUPAC 118 元素 | M(NaCl) = " + String.format(Locale.ROOT, "%.4f g/mol", mNacl)
                        + " | M(H2SO4) = " + String.format(Locale.ROOT, "%.4f g/mol", ChemElements.molarMass("H2SO4")),
                "§f[摩尔] 584.4 g NaCl = " + String.format(Locale.ROOT, "%.3f mol", n)
                        + " | 20°C 溶解度 " + String.format(Locale.ROOT, "%.1f g/100g H2O", sol20)
                        + " | 100°C " + String.format(Locale.ROOT, "%.1f g/100g H2O", naclSolubility(100.0)),
                "§f[酸碱] 0.1 mol/L HCl + 同体积 0.08 mol/L NaOH → pH = "
                        + String.format(Locale.ROOT, "%.2f", neutralizePh(0.1, 0.08, 1, 1))
                        + " | 缓冲 pH = " + String.format(Locale.ROOT, "%.2f", bufferPh(4.76, 0.1, 0.1)),
                "§f[气体] 1 mol @ 298.15 K, 101.325 kPa → V = "
                        + String.format(Locale.ROOT, "%.3f m³", gasVolumeM3(1, 298.15, 101.325)),
                "§f[筛分] 20 目泰勒标准孔径 " + String.format(Locale.ROOT, "%.3f mm", SCREEN_APERTURE_MM)
                        + " | 处理量 " + String.format(Locale.ROOT, "%.2f t/h", screenQ)
                        + " | 效率 " + String.format(Locale.ROOT, "%.1f%%", screeningEfficiencyPct(1000, 912)),
                "§f[粉碎轮] v = ωr = " + String.format(Locale.ROOT, "%.2f m/s", v)
                        + " | P = τω = " + String.format(Locale.ROOT, "%.2f kW", wheelPowerKw(CRUSH_TORQUE_NM, CRUSH_RPM))
                        + " | F = μN = " + String.format(Locale.ROOT, "%.1f kN", crushForceN(CRUSH_MU, CRUSH_NORMAL_N) / 1000.0)
                        + " | 邦德 " + String.format(Locale.ROOT, "%.2f kWh/t", bondKwhT(12.7, 1800, 25000)),
                "§f[电化学] Cu 电解 1000 A·1h → "
                        + String.format(Locale.ROOT, "%.1f g", electrolysisMassG(1000, 3600, 63.546, 2))
                        + " | 能斯特 E = " + String.format(Locale.ROOT, "%.4f V", nernstV(0.34, 2, 298.15, 0.01))
        };
    }

    private ChemMechanics() {}
}

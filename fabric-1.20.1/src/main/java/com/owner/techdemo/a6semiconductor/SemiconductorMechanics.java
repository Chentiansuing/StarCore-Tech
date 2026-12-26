package com.owner.techdemo.a6semiconductor;

import com.owner.techdemo.a3industry.Units;

/**
 * 1.3 Alpha 6 — 半导体与超算工程物理（全部 SI 单位，纯函数无副作用）。
 *
 * <p>核心公式：
 * <ul>
 *   <li>瑞利光刻分辨率：R = k₁·λ / NA；焦深 DOF = k₂·λ / NA²（EUV 13.5 nm / NA 0.33 / k₁ 0.35 ≈ 14.3 nm）</li>
 *   <li>曝光剂量：D = P·t / A（mJ/cm²），EUV 典型剂量窗口 25–55 mJ/cm²</li>
 *   <li>ISO 14644-1 洁净度：≥0.5 µm 粒子最大浓度 Cₙ = 10ᴺ·(0.1/0.5)^2.08 ≈ 0.0352·10ᴺ 粒子/m³</li>
 *   <li>泊松良率：Y = exp(−D₀·A_die)；Murphy 良率：Y = ((1−e^(−D₀A))/(D₀A))²</li>
 *   <li>芯片动态功耗：P_dyn = α·C_eff·V²·f；漏电功耗：P_leak = I_leak·V</li>
 *   <li>液冷换热：Q = ṁ·c_p·ΔT（水 c_p = 4186 J/(kg·K)，1 L/min = 1/60 kg/s）</li>
 *   <li>数据中心能效：PUE = P_total / P_IT；Amdahl 并行加速 S = 1/((1−p) + p/N)</li>
 * </ul>
 */
public final class SemiconductorMechanics {

    /** EUV 光源波长 (nm) */
    public static final double EUV_LAMBDA_NM = 13.5;
    /** 193 nm 浸没式 DUV 波长 (nm) */
    public static final double DUV_LAMBDA_NM = 193.0;
    /** EUV 投影物镜数值孔径 NA */
    public static final double EUV_NA = 0.33;
    /** DUV 浸没物镜数值孔径 NA */
    public static final double DUV_NA = 1.35;
    /** 工艺因子 k₁（单次曝光） */
    public static final double K1 = 0.35;
    /** 焦深工艺因子 k₂ */
    public static final double K2 = 0.50;
    /** 水的定压比热容 (J/(kg·K)) */
    public static final double WATER_CP = 4186.0;
    /** 真空介电常数 (F/m) */
    public static final double EPSILON_0 = 8.8541878128e-12;
    /** EUV 曝光剂量窗口下限 / 上限 (mJ/cm²) */
    public static final double DOSE_MIN = 25.0;
    public static final double DOSE_MAX = 55.0;
    /** 标称 EUV 剂量 (mJ/cm²) */
    public static final double DOSE_NOMINAL = 35.0;

    /** 制程节点 (nm) → 晶体管密度 (MTr/mm²)，真实产业量级分段拟合。 */
    private static final double[] NODE_NM = { 28.0, 14.0, 7.0, 5.0, 3.0 };
    private static final double[] DENSITY_MTR_MM2 = { 45.0, 90.0, 170.0, 280.0, 450.0 };

    private SemiconductorMechanics() {}

    /** 瑞利光刻最小可分辨半节距 (nm)。 */
    public static double rayleighNm(double lambdaNm, double na, double k1) {
        if (na <= 0 || lambdaNm <= 0) return 0.0;
        return k1 * lambdaNm / na;
    }

    /** EUV 单次曝光分辨极限 (nm)。 */
    public static double euvResolutionNm() {
        return rayleighNm(EUV_LAMBDA_NM, EUV_NA, K1);
    }

    /** 焦深 DOF (nm)。 */
    public static double depthOfFocusNm(double lambdaNm, double na, double k2) {
        if (na <= 0) return 0.0;
        return k2 * lambdaNm / (na * na);
    }

    /** 曝光剂量 (mJ/cm²) = 光源功率 P(W) × 曝光时间 t(s) / 视场面积 A(cm²)。 */
    public static double doseMjCm2(double powerW, double exposureS, double fieldAreaCm2) {
        if (fieldAreaCm2 <= 0) return 0.0;
        return powerW * exposureS / fieldAreaCm2 * 1000.0;
    }

    /** ISO 14644-1 等级 N 下 ≥0.5 µm 悬浮粒子最大浓度 (个/m³)。 */
    public static double isoParticlesPerM3(int iso) {
        return 0.0352 * Math.pow(10.0, Units.clamp(iso, 1, 9));
    }

    /**
     * 晶圆表面致命缺陷密度 D₀ (defects/cm²)，洁净室等级与制程节点的工程模型。
     * 以 ISO 1 / 7 nm 为基准 0.18 def/cm²，ISO 每升 1 级粒子浓度 ×10、D₀ 约 ×1.78。
     */
    public static double defectDensity(int iso, double nodeNm) {
        double clean = Math.pow(isoParticlesPerM3(iso) / isoParticlesPerM3(1), 0.25);
        double scaling = Math.pow(7.0 / Math.max(1.0, nodeNm), 0.6);
        return 0.18 * clean * scaling;
    }

    /** 泊松良率 Y = exp(−D₀·A_die)，输入缺陷密度 (1/cm²) 与裸片面积 (cm²)。 */
    public static double poissonYield(double d0PerCm2, double dieAreaCm2) {
        return Math.exp(-Math.max(0.0, d0PerCm2) * Math.max(0.0, dieAreaCm2));
    }

    /** Murphy 良率 Y = ((1−e^(−x))/x)²，x = D₀·A_die。 */
    public static double murphyYield(double d0PerCm2, double dieAreaCm2) {
        double x = Math.max(0.0, d0PerCm2) * Math.max(0.0, dieAreaCm2);
        if (x < 1e-9) return 1.0;
        double f = (1.0 - Math.exp(-x)) / x;
        return f * f;
    }

    /** 制程节点对应的晶体管密度 (MTr/mm²)，分段线性插值。 */
    public static double transistorDensityMtrMm2(double nodeNm) {
        double n = Units.clamp(nodeNm, NODE_NM[NODE_NM.length - 1], NODE_NM[0]);
        for (int i = 0; i < NODE_NM.length - 1; i++) {
            if (n <= NODE_NM[i] && n >= NODE_NM[i + 1]) {
                double t = (NODE_NM[i] - n) / (NODE_NM[i] - NODE_NM[i + 1]);
                return DENSITY_MTR_MM2[i] + t * (DENSITY_MTR_MM2[i + 1] - DENSITY_MTR_MM2[i]);
            }
        }
        return DENSITY_MTR_MM2[DENSITY_MTR_MM2.length - 1];
    }

    /** 单裸片晶体管数量（按裸片面积 cm² 换算 → mm²）。 */
    public static double transistorCount(double nodeNm, double dieAreaCm2) {
        return transistorDensityMtrMm2(nodeNm) * 1e6 * dieAreaCm2 * 100.0;
    }

    /** 等效开关电容 (F)：与晶体管数量成正比，并随栅电容缩放。 */
    public static double effectiveCapacitanceF(double nodeNm, double dieAreaCm2) {
        double tr = transistorCount(nodeNm, dieAreaCm2);
        // 每晶体管有效开关电容 ≈ ε₀·κ/2 × 栅面积系数，按 7 nm 标定约 0.08 fF/tr
        double cPerTr = 8.0e-17 * Math.pow(7.0 / Math.max(1.0, nodeNm), 0.35);
        return tr * cPerTr;
    }

    /** 动态功耗 P_dyn = α·C_eff·V²·f (W)。 */
    public static double dynamicPowerW(double alpha, double capF, double voltV, double freqGhz) {
        return Math.max(0.0, alpha) * Math.max(0.0, capF) * voltV * voltV * Math.max(0.0, freqGhz) * 1e9;
    }

    /** 单裸片漏电电流 (A)：随密度与短沟道效应增长。 */
    public static double leakageAmp(double nodeNm, double dieAreaCm2) {
        double dens = transistorDensityMtrMm2(nodeNm) / 170.0;
        return 0.60 * dens * Math.pow(7.0 / Math.max(1.0, nodeNm), 1.5) * Math.max(0.1, dieAreaCm2 / 0.64);
    }

    /** 单芯片总功耗 (W) = 动态 + 漏电，供电电压按节点缩放。 */
    public static double chipPowerW(double nodeNm, double dieAreaCm2, double freqGhz, double activity) {
        double volt = supplyVoltageV(nodeNm);
        double dyn = dynamicPowerW(activity, effectiveCapacitanceF(nodeNm, dieAreaCm2), volt, freqGhz);
        double leak = leakageAmp(nodeNm, dieAreaCm2) * volt;
        return dyn + leak;
    }

    /** 节点供电电压 (V)：28 nm 0.95 V → 3 nm 0.68 V。 */
    public static double supplyVoltageV(double nodeNm) {
        return Units.clamp(0.68 + 0.27 * (nodeNm - 3.0) / 25.0, 0.68, 0.95);
    }

    /**
     * 7 nm 节点 MAC 阵列面积密度 (MAC/mm²) 的工程标定值。
     * 真实芯片仅少数面积用于算术逻辑，其余为 SRAM、控制与互连；
     * 以 7 nm / 2.5 GHz / 64 mm² ≈ 64 TFLOPS 标定，与 7 nm 高端 GPU/AI 加速器同量级。
     */
    public static final double MAC_PER_MM2_7NM = 200.0;

    /** 单芯片峰值算力 (TFLOPS) = 裸片面积(mm²) × MAC 密度 × 2 FLOP/cycle × 频率。 */
    public static double chipPeakTflops(double nodeNm, double dieAreaCm2, double freqGhz) {
        double dieMm2 = Math.max(0.0, dieAreaCm2) * 100.0;
        double mac = dieMm2 * MAC_PER_MM2_7NM * (transistorDensityMtrMm2(nodeNm) / 170.0);
        return mac * 2.0 * Math.max(0.0, freqGhz) * 1e9 / 1e12;
    }

    /** 液冷温升 ΔT (K) = Q / (ṁ·c_p)，flowLpm 为体积流量 (L/min)，heatKw 为热负荷 (kW)。 */
    public static double liquidDeltaT(double flowLpm, double heatKw) {
        double mdotKgS = Math.max(1e-6, flowLpm) / 60.0;
        return Math.max(0.0, heatKw) * 1000.0 / (mdotKgS * WATER_CP);
    }

    /** 液冷所需最小流量 (L/min) = Q / (c_p·ΔT_max)。 */
    public static double requiredFlowLpm(double heatKw, double maxDeltaT) {
        if (maxDeltaT <= 0) return 0.0;
        return heatKw * 1000.0 / (WATER_CP * maxDeltaT) * 60.0;
    }

    /** 数据中心 PUE = (IT + 制冷 + 配电损耗) / IT。 */
    public static double pue(double itKw, double coolingKw, double lossKw) {
        if (itKw <= 0) return 0.0;
        return (itKw + Math.max(0.0, coolingKw) + Math.max(0.0, lossKw)) / itKw;
    }

    /** Amdahl 并行加速比 S = 1/((1−p) + p/N)。 */
    public static double amdahl(double parallelFrac, int nodes) {
        double p = Units.clamp(parallelFrac, 0.0, 0.999);
        int n = Math.max(1, nodes);
        return 1.0 / ((1.0 - p) + p / n);
    }

    /** 集群有效算力 (TFLOPS) = 节点数 × 单节点 IT 功率 × 能效 × Amdahl 效率。 */
    public static double clusterTflops(int nodes, double itKwPerNode, double gflopsPerWatt, double parallelFrac) {
        int n = Math.max(1, nodes);
        double peak = n * itKwPerNode * 1000.0 * Math.max(0.0, gflopsPerWatt) / 1000.0;
        return peak / amdahl(parallelFrac, n);
    }

    /** 光刻与洁净室常数速查表。 */
    public static String[] constants() {
        return new String[] {
                "§b=== 半导体与超算工程常数 (SI) ===",
                "§7EUV 光刻 §fλ " + Units.fmt(EUV_LAMBDA_NM, 1) + " nm · NA " + Units.fmt(EUV_NA, 2)
                        + " · k₁ " + Units.fmt(K1, 2) + " → R §f" + Units.fmt(euvResolutionNm(), 2) + " nm",
                "§7DUV 浸没 §fλ " + Units.fmt(DUV_LAMBDA_NM, 0) + " nm · NA " + Units.fmt(DUV_NA, 2)
                        + " → R §f" + Units.fmt(rayleighNm(DUV_LAMBDA_NM, DUV_NA, K1), 1) + " nm",
                "§7焦深 DOF §f" + Units.fmt(depthOfFocusNm(EUV_LAMBDA_NM, EUV_NA, K2), 2)
                        + " nm §7| 剂量窗口 §f" + Units.fmt(DOSE_MIN, 0) + "–" + Units.fmt(DOSE_MAX, 0) + " mJ/cm²",
                "§7ISO 14644-1 §fISO 1 → " + Units.fmt(isoParticlesPerM3(1), 2)
                        + " 粒子/m³ §7| ISO 5 → " + Units.fmt(isoParticlesPerM3(5), 0) + " 粒子/m³",
                "§7芯片功耗 §fP = α·C·V²·f + I_leak·V §7| 液冷 §fQ = ṁ·c_p·ΔT (c_p = "
                        + Units.fmt(WATER_CP, 0) + " J/(kg·K))",
                "§7集群 §fPUE = P_total/P_IT · 加速 S = 1/((1−p)+p/N) · 3 nm 密度 §f"
                        + Units.fmt(transistorDensityMtrMm2(3.0), 0) + " MTr/mm²"
        };
    }

    /** 光刻分辨率与工艺窗口报告。 */
    public static String[] litho(double nodeNm, double na) {
        double naUse = na > 0 ? na : EUV_NA;
        double res = rayleighNm(EUV_LAMBDA_NM, naUse, K1);
        int mp = A6Semiconductor.multiPattern((int) nodeNm);
        double dose = doseMjCm2(A6Semiconductor.EUV_WAFER_POWER_W, A6Semiconductor.EXPOSURE_TIME_S,
                A6Semiconductor.FIELD_AREA_CM2);
        double dof = depthOfFocusNm(EUV_LAMBDA_NM, naUse, K2);
        return new String[] {
                "§b=== EUV 光刻工艺窗口 §7| 目标节点 §f" + Units.fmt(nodeNm, 0) + " nm ===",
                "§7瑞利极限 R §f" + Units.fmt(res, 2) + " nm §7| 焦深 DOF §f" + Units.fmt(dof, 2) + " nm",
                "§7多重曝光 §f" + mp + "× §7| 单次场曝光剂量 §f" + Units.fmt(dose, 1) + " mJ/cm²"
                        + (dose >= DOSE_MIN && dose <= DOSE_MAX ? " §a[剂量窗口内]" : " §c[超出工艺窗口]"),
                "§7可选节点 §f" + String.join(" / ", java.util.Arrays.stream(A6Semiconductor.NODES)
                        .mapToObj(n -> n + " nm").toArray(String[]::new))
                        + " §7| 指令 §f/starcoremain semiconductor yield <ISO> <die_mm2> <node_nm>"
        };
    }

    /** 洁净室与良率报告。 */
    public static String[] yieldReport(int iso, double dieMm2, double nodeNm) {
        double dieCm2 = Math.max(0.01, dieMm2) / 100.0;
        double d0 = defectDensity(iso, nodeNm);
        double yP = poissonYield(d0, dieCm2);
        double yM = murphyYield(d0, dieCm2);
        double tr = transistorCount(nodeNm, dieCm2);
        return new String[] {
                "§b=== 洁净室与晶圆良率 §7| ISO " + iso + " · " + Units.fmt(dieMm2, 1) + " mm² · "
                        + Units.fmt(nodeNm, 0) + " nm ===",
                "§7≥0.5 µm 粒子浓度 §f" + Units.fmt(isoParticlesPerM3(iso), 1) + " 个/m³"
                        + " §7| 致命缺陷密度 §f" + Units.fmt(d0, 4) + " /cm²",
                "§7泊松良率 §f" + Units.fmt(yP * 100.0, 2) + " % §7| Murphy 良率 §f" + Units.fmt(yM * 100.0, 2) + " %",
                "§7晶体管密度 §f" + Units.fmt(transistorDensityMtrMm2(nodeNm), 1) + " MTr/mm²"
                        + " §7| 单裸片 §f" + String.format("%.3e", tr) + " 晶体管"
        };
    }

    /** 芯片功耗与性能报告。 */
    public static String[] power(double nodeNm, double freqGhz, double dieMm2) {
        double dieCm2 = Math.max(0.01, dieMm2) / 100.0;
        double v = supplyVoltageV(nodeNm);
        double c = effectiveCapacitanceF(nodeNm, dieCm2);
        double dyn = dynamicPowerW(0.15, c, v, freqGhz);
        double leak = leakageAmp(nodeNm, dieCm2) * v;
        double total = dyn + leak;
        return new String[] {
                "§b=== 芯片功耗与峰值算力 §7| " + Units.fmt(nodeNm, 0) + " nm · "
                        + Units.fmt(freqGhz, 2) + " GHz · " + Units.fmt(dieMm2, 1) + " mm² ===",
                "§7供电 §f" + Units.fmt(v, 3) + " V §7| 等效开关电容 §f" + String.format("%.3e", c) + " F",
                "§7动态功耗 αCV²f §f" + Units.watt(dyn) + " §7| 漏电 §f" + Units.watt(leak)
                        + " §7| 总 TDP §f" + Units.watt(total),
                "§7理想峰值算力 §f" + Units.fmt(chipPeakTflops(nodeNm, dieCm2, freqGhz), 2) + " TFLOPS"
        };
    }

    /** 液冷温升报告。 */
    public static String[] cooling(double flowLpm, double heatKw) {
        double dt = liquidDeltaT(flowLpm, heatKw);
        double need = requiredFlowLpm(heatKw, 15.0);
        return new String[] {
                "§b=== 液冷换热核算 §7| 流量 §f" + Units.fmt(flowLpm, 2) + " L/min · 热负荷 §f"
                        + Units.power(heatKw) + " ===",
                "§7质量流量 ṁ §f" + Units.fmt(flowLpm / 60.0, 4) + " kg/s §7| 温升 ΔT §f"
                        + Units.fmt(dt, 2) + " K",
                "§7ΔT ≤ 15 K 所需最小流量 §f" + Units.fmt(need, 2) + " L/min"
                        + (flowLpm >= need ? " §a[散热达标]" : " §c[流量不足，需降频]")
        };
    }

    /** 超算集群 PUE 与 Amdahl 加速报告。 */
    public static String[] cluster(int nodes, double parallelFrac) {
        int n = Math.max(1, nodes);
        double p = Units.clamp(parallelFrac, 0.0, 0.999);
        double itKw = n * A6Semiconductor.RACK_MAX_IT_KW;
        double coolKw = itKw * 0.18;
        double lossKw = itKw * 0.04;
        return new String[] {
                "§b=== 液冷超算集群 §7| §f" + n + " 机柜 · 并行度 §f" + Units.fmt(p * 100.0, 1) + " % ===",
                "§7IT 负载 §f" + Units.power(itKw) + " §7| 制冷 §f" + Units.power(coolKw)
                        + " §7| 配电损耗 §f" + Units.power(lossKw),
                "§7PUE §f" + Units.fmt(pue(itKw, coolKw, lossKw), 3)
                        + " §7| Amdahl 加速 §f" + Units.fmt(amdahl(p, n), 2) + "×",
                "§7有效算力 §f" + Units.fmt(clusterTflops(n, A6Semiconductor.RACK_MAX_IT_KW, 40.0, p), 1)
                        + " TFLOPS"
        };
    }
}

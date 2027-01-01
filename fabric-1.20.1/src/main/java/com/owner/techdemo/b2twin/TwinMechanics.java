package com.owner.techdemo.b2twin;

import com.owner.techdemo.a3industry.Units;

/**
 * 1.3 Beta 2 — 预测性维护与工业数字孪生工程物理（全部 SI 量纲，零玄学）。
 *
 * 覆盖：威布尔可靠性 / 失效率 / MTTF、ISO 10816 振动烈度、奈奎斯特采样与轴承特征频率、
 * Stefan-Boltzmann 辐射换热、超声时差测厚、PID 闭环、卡尔曼滤波状态估计、
 * EOQ 经济订货批量与安全库存、六西格玛过程能力 C_p / C_pk。
 */
public final class TwinMechanics {

    /** 威布尔可靠度 R(t) = exp(−(t/η)^β)。 */
    public static double weibullReliability(double tH, double etaH, double beta) {
        if (tH < 0 || etaH <= 0 || beta <= 0) return 0;
        return Math.exp(-Math.pow(tH / etaH, beta));
    }

    /** 威布尔瞬时失效率 λ(t) = (β/η)·(t/η)^(β−1) (1/h)。 */
    public static double weibullHazard(double tH, double etaH, double beta) {
        if (tH < 0 || etaH <= 0 || beta <= 0) return 0;
        return (beta / etaH) * Math.pow(tH / etaH, beta - 1.0);
    }

    /** 威布尔平均寿命 MTTF = η·Γ(1 + 1/β) (h)。 */
    public static double weibullMttf(double etaH, double beta) {
        if (etaH <= 0 || beta <= 0) return 0;
        return etaH * gamma(1.0 + 1.0 / beta);
    }

    /** Lanczos 近似 Γ(z)，z > 0。 */
    public static double gamma(double z) {
        if (z <= 0) return Double.NaN;
        double[] g = {676.5203681218851, -1259.1392167224028, 771.32342877765313,
                -176.61502916214059, 12.507343278686905, -0.13857109526572012,
                9.9843695780195716e-6, 1.5056327351493116e-7};
        if (z < 0.5) return Math.PI / (Math.sin(Math.PI * z) * gamma(1.0 - z));
        z -= 1.0;
        double x = 0.99999999999980993;
        for (int i = 0; i < g.length; i++) x += g[i] / (z + i + 1.0);
        double t = z + g.length - 0.5;
        return Math.sqrt(2.0 * Math.PI) * Math.pow(t, z + 0.5) * Math.exp(-t) * x;
    }

    /** ISO 10816-3 振动烈度等级（mm/s RMS，≤2.8 优 / ≤4.5 良 / ≤7.1 可 / >7.1 报警）。 */
    public static int iso10816Grade(double rmsMms) {
        if (rmsMms <= 2.8) return 1;
        if (rmsMms <= 4.5) return 2;
        if (rmsMms <= 7.1) return 3;
        return 4;
    }

    /** 奈奎斯特采样定理：f_s ≥ 2·f_max (Hz)。 */
    public static double nyquistMinSampleHz(double fMaxHz) {
        return 2.0 * Math.max(0.0, fMaxHz);
    }

    /** 滚动轴承内圈 Through-Inner-Race 故障特征频率 BPFI (Hz)。 */
    public static double bearingBpfiHz(double rpm, int balls, double pitchMm, double ballMm, double contactDeg) {
        if (rpm <= 0 || balls <= 0 || pitchMm <= 0 || ballMm <= 0) return 0;
        double fr = rpm / 60.0;
        return 0.5 * balls * fr * (1.0 + (ballMm / pitchMm) * Math.cos(Math.toRadians(contactDeg)));
    }

    /** 滚动轴承外圈 BPFO 故障特征频率 (Hz)。 */
    public static double bearingBpfoHz(double rpm, int balls, double pitchMm, double ballMm, double contactDeg) {
        if (rpm <= 0 || balls <= 0 || pitchMm <= 0 || ballMm <= 0) return 0;
        double fr = rpm / 60.0;
        return 0.5 * balls * fr * (1.0 - (ballMm / pitchMm) * Math.cos(Math.toRadians(contactDeg)));
    }

    /** Stefan-Boltzmann 辐射换热 P = ε·σ·A·(T_h⁴ − T_c⁴) (kW)，σ = 5.670374419e-8 W/(m²·K⁴)。 */
    public static double radiationKw(double areaM2, double emissivity, double tHotK, double tColdK) {
        if (areaM2 <= 0 || emissivity <= 0 || tHotK <= tColdK || tColdK <= 0) return 0;
        return emissivity * 5.670374419e-8 * areaM2
                * (Math.pow(tHotK, 4) - Math.pow(tColdK, 4)) / 1000.0;
    }

    /** 超声脉冲回波测厚 / 缺陷定位：d = c·Δt / 2 (m)。 */
    public static double ultrasonicDepthM(double speedMps, double echoDelayUs) {
        return Math.max(0.0, speedMps) * Math.max(0.0, echoDelayUs) * 1e-6 / 2.0;
    }

    /** 离散 PID 输出 u = K_p·e + K_i·Σe·Δt + K_d·Δe/Δt。 */
    public static double pidOutput(double kp, double ki, double kd, double error, double integral, double derivative) {
        return kp * error + ki * integral + kd * derivative;
    }

    /** 一维卡尔曼增益 K = P_pred / (P_pred + R)。 */
    public static double kalmanGain(double pPred, double r) {
        if (pPred + r <= 0) return 0;
        return pPred / (pPred + r);
    }

    /** 一维卡尔曼状态更新 x = x_pred + K·(z − x_pred)。 */
    public static double kalmanUpdate(double xPred, double z, double k) {
        return xPred + k * (z - xPred);
    }

    /** 经济订货批量 EOQ：Q* = √(2·D·S / H) (件/单)。 */
    public static double eoq(double annualDemand, double orderCost, double holdingCost) {
        if (annualDemand <= 0 || orderCost <= 0 || holdingCost <= 0) return 0;
        return Math.sqrt(2.0 * annualDemand * orderCost / holdingCost);
    }

    /** 安全库存 SS = z·σ_L·√L (件)。 */
    public static double safetyStock(double z, double sigmaDemand, double leadTime) {
        return Math.max(0, z) * Math.max(0, sigmaDemand) * Math.sqrt(Math.max(0, leadTime));
    }

    /** 过程能力指数 C_p = (USL − LSL) / (6σ)。 */
    public static double processCp(double usl, double lsl, double sigma) {
        if (sigma <= 0 || usl <= lsl) return 0;
        return (usl - lsl) / (6.0 * sigma);
    }

    /** 过程能力指数 C_pk = min((USL − μ)/(3σ), (μ − LSL)/(3σ))。 */
    public static double processCpk(double usl, double lsl, double mean, double sigma) {
        if (sigma <= 0 || usl <= lsl) return 0;
        return Math.min((usl - mean) / (3.0 * sigma), (mean - lsl) / (3.0 * sigma));
    }

    /** 正态累积分布 Φ(x)（Abramowitz-Stegun 近似，用于六西格玛良率）。 */
    public static double normalCdf(double x) {
        double t = 1.0 / (1.0 + 0.2316419 * Math.abs(x));
        double d = 0.3989422804014327 * Math.exp(-0.5 * x * x);
        double p = d * t * (0.319381530 + t * (-0.356563782 + t * (1.781477937
                + t * (-1.821255978 + t * 1.330274429))));
        return x >= 0 ? 1.0 - p : p;
    }

    /** 1.5σ 漂移下的长期过程良率 = Φ(3·C_pk − 1.5)。 */
    public static double longTermYield(double cpk) {
        return normalCdf(3.0 * cpk - 1.5);
    }

    public static String[] constants() {
        return new String[] {
                "§b=== Beta 2 预测性维护与数字孪生 · SI 工程常数 ===",
                "§7威布尔 §fR(t)=exp(−(t/η)^β) §7| λ(t)=(β/η)(t/η)^(β−1) §7| MTTF=η·Γ(1+1/β)",
                "§7振动 §fISO 10816-3 §7| 采样 §f" + Units.fmt(B2Twin.VIB_SAMPLE_HZ) + " Hz §7| 报警 §f"
                        + Units.fmt(B2Twin.VIB_ALARM_MMS) + " mm/s RMS",
                "§7频谱 §f奈奎斯特 f_s≥2f_max §7| 轴承 §fBPFI/BPFO=(n/2)f_r(1±d/D·cosα)",
                "§7热像 §fP=εσA(T_h⁴−T_c⁴) §7| σ=5.6704e−8 W/(m²·K⁴) §7| 超声 §f c="
                        + Units.fmt(B2Twin.US_SPEED_MPS) + " m/s",
                "§7控制 §fu=K_p·e+K_i∫e dt+K_d·de/dt §7| 卡尔曼 §fK=P/(P+R)",
                "§7库存 §fEOQ=√(2DS/H) §7| 安全库存 §fSS=z·σ_L·√L §7| SPC §fC_p / C_pk / 1.5σ 漂移"
        };
    }

    public static String[] weibullReport(double tH, double etaH, double beta) {
        double r = weibullReliability(tH, etaH, beta);
        double h = weibullHazard(tH, etaH, beta);
        double mttf = weibullMttf(etaH, beta);
        return new String[] {
                "§b=== 威布尔可靠性与剩余寿命 ===",
                "§7运行 §f" + Units.fmt(tH) + " h §7| η=" + Units.fmt(etaH) + " h §7| β=" + Units.fmt(beta),
                "§7可靠度 §fR(t)=" + pct(r) + " §7| 失效率 §f" + Units.fmt(h) + " 1/h",
                "§7平均寿命 MTTF §f" + Units.fmt(mttf) + " h §7| 已消耗寿命 §f" + pct(1.0 - r)
        };
    }

    public static String[] bearingReport(double rpm, int balls, double pitchMm, double ballMm, double contactDeg, double fMaxHz) {
        double bpfi = bearingBpfiHz(rpm, balls, pitchMm, ballMm, contactDeg);
        double bpfo = bearingBpfoHz(rpm, balls, pitchMm, ballMm, contactDeg);
        double fs = nyquistMinSampleHz(fMaxHz);
        return new String[] {
                "§b=== 轴承故障特征频率与奈奎斯特采样 ===",
                "§7转速 §f" + Units.fmt(rpm) + " rpm §7| 滚珠 " + balls + " §7| 节圆 " + Units.fmt(pitchMm)
                        + " mm §7| 滚珠径 " + Units.fmt(ballMm) + " mm §7| α=" + Units.fmt(contactDeg) + "°",
                "§7内圈 BPFI §f" + Units.fmt(bpfi) + " Hz §7| 外圈 BPFO §f" + Units.fmt(bpfo) + " Hz",
                "§7f_max=" + Units.fmt(fMaxHz) + " Hz §7→ 奈奎斯特最低采样 §f" + Units.fmt(fs) + " Hz"
                        + " §7| 实际 " + Units.fmt(B2Twin.VIB_SAMPLE_HZ) + " Hz §f"
                        + (B2Twin.VIB_SAMPLE_HZ >= fs ? "§a满足" : "§c混叠")
        };
    }

    public static String[] thermalReport(double areaM2, double emissivity, double hotC, double coldC) {
        double kw = radiationKw(areaM2, emissivity, hotC + 273.15, coldC + 273.15);
        return new String[] {
                "§b=== 红外热像 · Stefan-Boltzmann 辐射换热 ===",
                "§7面积 §f" + Units.fmt(areaM2) + " m² §7| 发射率 ε=" + Units.fmt(emissivity),
                "§7热面 §f" + Units.fmt(hotC) + " °C §7| 环境 §f" + Units.fmt(coldC) + " °C",
                "§7辐射散热 §a" + Units.power(kw) + " §7| 温升 §f" + Units.fmt(hotC - coldC) + " K"
        };
    }

    public static String[] ultrasonicReport(double speedMps, double echoUs) {
        double depthM = ultrasonicDepthM(speedMps, echoUs);
        double resolM = speedMps * B2Twin.US_TIME_RES_NS * 1e-9 / 2.0;
        return new String[] {
                "§b=== 超声脉冲回波探伤 ===",
                "§7介质声速 §f" + Units.fmt(speedMps) + " m/s §7| 回波时差 §f" + Units.fmt(echoUs) + " µs",
                "§7缺陷深度 §fd=c·Δt/2=" + Units.fmt(depthM * 1000.0) + " mm",
                "§7时基分辨率 §f" + Units.fmt(resolM * 1000.0) + " mm"
        };
    }

    public static String[] eoqReport(double demand, double orderCost, double holdingCost, double z, double sigma, double leadW) {
        double q = eoq(demand, orderCost, holdingCost);
        double ss = safetyStock(z, sigma, leadW);
        double cycles = q > 0 ? demand / q : 0;
        return new String[] {
                "§b=== 备件库存 EOQ 与安全库存 ===",
                "§7年需求 §f" + Units.fmt(demand) + " 件 §7| 订货 §f" + Units.fmt(orderCost)
                        + " 币/单 §7| 持有 §f" + Units.fmt(holdingCost) + " 币/(件·a)",
                "§7EOQ §fQ*=" + Units.fmt(q) + " 件/单 §7| 年订货频次 §f" + Units.fmt(cycles) + " 次",
                "§7安全库存 §fSS=" + Units.fmt(ss) + " 件 §7(z=" + Units.fmt(z) + ", σ="
                        + Units.fmt(sigma) + ", L=" + Units.fmt(leadW) + " 周)"
        };
    }

    public static String[] spcReport(double usl, double lsl, double mean, double sigma) {
        double cp = processCp(usl, lsl, sigma);
        double cpk = processCpk(usl, lsl, mean, sigma);
        double yield = longTermYield(cpk);
        return new String[] {
                "§b=== 六西格玛 SPC 过程能力 ===",
                "§7规格 §f[" + Units.fmt(lsl) + ", " + Units.fmt(usl) + "] §7| 均值 μ="
                        + Units.fmt(mean) + " §7| σ=" + Units.fmt(sigma),
                "§7C_p §f" + Units.fmt(cp) + " §7| §aC_pk §f" + Units.fmt(cpk)
                        + " §7| 等级 §f" + (cpk >= 1.5 ? "§a6σ" : cpk >= 1.0 ? "§e达标" : "§c需整改"),
                "§7长期良率（1.5σ 漂移）§f" + pct(yield)
        };
    }

    public static String[] pidReport(double kp, double ki, double kd, double error, double integral, double derivative) {
        double u = pidOutput(kp, ki, kd, error, integral, derivative);
        return new String[] {
                "§b=== PID 闭环控制 ===",
                "§7增益 §fK_p=" + Units.fmt(kp) + " K_i=" + Units.fmt(ki) + " K_d=" + Units.fmt(kd),
                "§7偏差 e=" + Units.fmt(error) + " §7| 积分项 §f" + Units.fmt(integral)
                        + " §7| 微分项 §f" + Units.fmt(derivative),
                "§7控制输出 §au=" + Units.fmt(u)
        };
    }

    public static String pct(double ratio) { return Units.fmt(ratio * 100.0) + "%"; }

    private TwinMechanics() {}
}

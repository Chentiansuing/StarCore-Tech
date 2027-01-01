package com.owner.techdemo.relswitch;

import java.util.Locale;

/**
 * 1.3 正式版 — 拉闸器、刀闸、熔断与保护继电器真实 SI 电气物理。
 * 覆盖：触头接触电阻与温升、电弧能量、熔断器 I²t 与安秒特性、
 * 短路分断能力、CT 变比、热继电器反时限、漏保动作、急停响应。
 */
public final class RelMechanics {

    public static final double NOMINAL_V = 220.0;            // V 单相市电基准
    public static final double THREE_PHASE_V = 380.0;        // V 三相线电压
    public static final double RATED_A = 63.0;               // A 主刀闸额定电流
    public static final double R_CONTACT_OHM = 0.00045;      // Ω 单触头接触电阻
    public static final double R_FUSE_OHM = 0.0021;          // Ω 熔断器内阻
    public static final double ALPHA_CU = 0.00393;           // 1/K 铜电阻温度系数
    public static final double I2T_FUSE = 18_500.0;          // A²·s 63A gG 熔断器熔化积分
    public static final double BREAK_KA = 6.0;               // kA 额定短路分断能力
    public static final double TRIP_TIME_S = 0.02;           // s 电磁脱扣
    public static final double RCD_MA = 30.0;                // mA 漏电动作电流
    public static final double CT_RATIO = 200.0 / 5.0;       // 200/5 A 电流互感器

    /** 触头功率损耗 P = I²·R_c，W。 */
    public static double contactLossW(double currentA, double resistanceOhm) {
        return currentA * currentA * resistanceOhm;
    }

    /** 铜触头温度电阻 R(T) = R20[1 + α(T − 20)]，Ω。 */
    public static double resistanceAtTemp(double r20, double tempC) {
        return r20 * (1.0 + ALPHA_CU * (tempC - 20.0));
    }

    /** 触头温升 ΔT = P/(h·A)，K（自然对流 h≈12 W/(m²·K)）。 */
    public static double contactTempRiseK(double lossW, double areaM2, double hWm2K) {
        return areaM2 <= 1e-9 || hWm2K <= 1e-9 ? 0.0 : lossW / (areaM2 * hWm2K);
    }

    /** 熔断器焦耳积分 I²t = ∫i²dt，A²·s（短路持续时间 t）。 */
    public static double fuseI2t(double faultA, double durationS) {
        return faultA * faultA * durationS;
    }

    /** 熔断器熔化时间 t = (I²t)_fuse / I²，s。 */
    public static double fuseMeltingS(double i2t, double faultA) {
        return faultA <= 1e-6 ? 0.0 : i2t / (faultA * faultA);
    }

    /** 分断时的电弧能量 E_arc ≈ V·I·t_arc，J。 */
    public static double arcEnergyJ(double voltageV, double currentA, double arcTimeS) {
        return voltageV * currentA * arcTimeS;
    }

    /** 短路视在功率 S = √3·V·I_k，MVA。 */
    public static double shortCircuitMva(double lineV, double faultKa) {
        return Math.sqrt(3.0) * lineV * faultKa / 1000.0;
    }

    /** CT 二次电流 I_s = I_p / K_CT，A。 */
    public static double ctSecondaryA(double primaryA, double ratio) {
        return ratio <= 1e-9 ? 0.0 : primaryA / ratio;
    }

    /** 热继电器反时限动作 t = t_0 / [(I/I_set)² − 1]，s。 */
    public static double thermalRelayS(double currentA, double settingA, double t0S) {
        double r = currentA / Math.max(1e-6, settingA);
        return r <= 1.0001 ? 0.0 : t0S / (r * r - 1.0);
    }

    /** 导线压降 ΔU = √3·I·L·(R cosφ + X sinφ)，V。 */
    public static double voltageDropV(double currentA, double lengthM, double rOhmM, double xOhmM, double pf) {
        double phi = Math.acos(Math.max(0.0, Math.min(1.0, pf)));
        return Math.sqrt(3.0) * currentA * lengthM * (rOhmM * Math.cos(phi) + xOhmM * Math.sin(phi));
    }

    /** 急停链条响应总时间 t = t_detect + t_relay + t_brake，s。 */
    public static double estopResponseS(double detectS, double relayS, double brakeS) {
        return detectS + relayS + brakeS;
    }

    /** 红石脉冲占空比对应的平均控制电流（脉宽调制等效）。 */
    public static double pwmEquivalentA(double peakA, int redstoneLevel) {
        return peakA * Math.max(0, Math.min(15, redstoneLevel)) / 15.0;
    }

    public static String[] report() {
        double loss = contactLossW(RATED_A, R_CONTACT_OHM);
        double rise = contactTempRiseK(loss, 0.0008, 12.0);
        double meld = fuseMeltingS(I2T_FUSE, 600.0);
        return new String[]{
                "§b=== 1.3 正式版 · 拉闸器与开关保护 SI 校核 ===",
                "§f[触头] 63 A 主刀闸 P = I²R_c = " + String.format(Locale.ROOT, "%.2f W", loss)
                        + " | ΔT = P/(hA) = " + String.format(Locale.ROOT, "%.1f K", rise)
                        + " | R(80°C) = " + String.format(Locale.ROOT, "%.6f Ω", resistanceAtTemp(R_CONTACT_OHM, 80)),
                "§f[熔断] 63A gG I²t = " + (int) I2T_FUSE + " A²·s | 600 A 短路熔化 "
                        + String.format(Locale.ROOT, "%.3f s", meld)
                        + " | 6 kA 电弧能量 " + String.format(Locale.ROOT, "%.1f kJ", arcEnergyJ(THREE_PHASE_V, 6000, 0.01) / 1000.0),
                "§f[短路] S_k = √3·V·I_k = " + String.format(Locale.ROOT, "%.2f MVA", shortCircuitMva(THREE_PHASE_V, BREAK_KA))
                        + " | CT 200/5 @ 150 A → " + String.format(Locale.ROOT, "%.2f A", ctSecondaryA(150, CT_RATIO)),
                "§f[保护] 热继 1.2×I_set 动作 " + String.format(Locale.ROOT, "%.1f s",
                        thermalRelayS(63 * 1.2, 63, 60))
                        + " | 漏保 " + (int) RCD_MA + " mA | 急停链条 " + String.format(Locale.ROOT, "%.3f s",
                        estopResponseS(0.01, 0.02, 0.15))
        };
    }

    private RelMechanics() {}
}

package com.owner.techdemo.b4transmission;

/**
 * 1.3 Beta 4 — 动力单位与热力单位体系（SI 为主，附工程常用换算）。
 *
 * 动力（旋转机械 / 直线驱动）：
 *   N·m（扭矩）、rad/s（角速度）、RPM（转每分）、W/kW/MW（轴功率）、
 *   kg·m²（转动惯量）、J/kJ/MJ（转动动能）、N（力）、m/s（线速度）
 * 热力（传热 / 流体 / 热机）：
 *   K / °C（温度）、J/kJ/MJ（热量）、W/kW（热流率）、
 *   kJ/(kg·K)（比热容）、kg/s（质量流量）、Pa/kPa/MPa（压力）、
 *   W/(m²·K)（对流换热系数）、kWh（能量）
 *
 * 工程换算（严格常数，不做拍脑袋系数）：
 *   1 公制马力 PS = 75 kgf·m/s = 735.49875 W
 *   1 英制马力 hp = 550 ft·lbf/s = 745.699872 W
 *   1 BTU/h = 0.293071070 W   |   1 kcal/h = 1.163 W
 *   1 bar = 100 kPa = 1e5 Pa  |   1 atm = 101.325 kPa
 */
public final class PowerUnits {

    public static final double W_PER_PS = 735.49875;
    public static final double W_PER_HP = 745.699872;
    public static final double W_PER_BTUH = 0.293071070;
    public static final double W_PER_KCALH = 1.163;
    public static final double KPA_PER_BAR = 100.0;
    public static final double KPA_PER_ATM = 101.325;
    public static final double J_PER_KCAL = 4186.8;
    public static final double J_PER_BTU = 1055.05585262;
    public static final double J_PER_KWH = 3_600_000.0;

    /** 扭矩 N·m */
    public static String torque(double nm) { return f(nm) + " N·m"; }

    /** 转速 RPM（附 rad/s） */
    public static String speedRot(double rpm) {
        return f(rpm) + " RPM (" + f(rpm * Math.PI / 30.0, 2) + " rad/s)";
    }

    /** 角速度 rad/s（附 RPM） */
    public static String omega(double radS) {
        return f(radS, 2) + " rad/s (" + f(radS * 30.0 / Math.PI) + " RPM)";
    }

    /** 轴功率 / 热流率 W → W / kW / MW */
    public static String watt(double w) {
        double a = Math.abs(w);
        if (a >= 1_000_000) return f(w / 1_000_000, 3) + " MW";
        if (a >= 1000) return f(w / 1000, 2) + " kW";
        return f(w, 1) + " W";
    }

    /** 轴功率 kW 简写 */
    public static String kilowatt(double kw) { return watt(kw * 1000.0); }

    /** 公制马力 PS（输入 W） */
    public static String metricHp(double w) { return f(w / W_PER_PS, 2) + " PS"; }

    /** 英制马力 hp（输入 W） */
    public static String imperialHp(double w) { return f(w / W_PER_HP, 2) + " hp"; }

    /** 转动惯量 kg·m² */
    public static String inertia(double kgM2) { return f(kgM2, 3) + " kg·m²"; }

    /** 能量 J → J / kJ / MJ */
    public static String joule(double j) {
        double a = Math.abs(j);
        if (a >= 1_000_000) return f(j / 1_000_000, 3) + " MJ";
        if (a >= 1000) return f(j / 1000, 2) + " kJ";
        return f(j, 1) + " J";
    }

    /** 热量 kJ 简写 */
    public static String heat(double kj) { return joule(kj * 1000.0); }

    /** 电能 kWh */
    public static String kwh(double kwh) { return f(kwh, 3) + " kWh"; }

    /** 温度 °C 与 K */
    public static String tempC(double c) { return f(c, 1) + " °C (" + f(c + 273.15, 2) + " K)"; }

    /** 热力学温度 K 与 °C */
    public static String tempK(double k) { return f(k, 2) + " K (" + f(k - 273.15, 1) + " °C)"; }

    /** 温差 ΔT（K 与 °C 等值） */
    public static String deltaT(double k) { return f(k, 2) + " K"; }

    /** 比热容 kJ/(kg·K) */
    public static String specificHeat(double kjKgK) { return f(kjKgK, 3) + " kJ/(kg·K)"; }

    /** 质量流量 kg/s（附 kg/h） */
    public static String massFlow(double kgS) {
        return f(kgS, 3) + " kg/s (" + f(kgS * 3600.0, 1) + " kg/h)";
    }

    /** 压强（输入 kPa）→ Pa / kPa / MPa，附 bar */
    public static String pressure(double kpa) {
        String base = Math.abs(kpa) >= 1000 ? f(kpa / 1000, 3) + " MPa"
                : Math.abs(kpa) < 1 ? f(kpa * 1000, 1) + " Pa"
                : f(kpa, 2) + " kPa";
        return base + " (" + f(kpa / KPA_PER_BAR, 3) + " bar)";
    }

    /** 对流换热系数 W/(m²·K) */
    public static String htc(double wM2K) { return f(wM2K, 1) + " W/(m²·K)"; }

    /** 线速度 m/s（附 km/h） */
    public static String linearSpeed(double ms) {
        return f(ms, 2) + " m/s (" + f(ms * 3.6, 1) + " km/h)";
    }

    /** 力 N */
    public static String force(double n) { return f(n, 1) + " N"; }

    /** 效率 / 百分比 */
    public static String pct(double ratio) { return f(ratio * 100.0, 1) + " %"; }

    /** 传动比 i（如 3.00 : 1） */
    public static String ratio(double i) { return f(i, 2) + " : 1"; }

    /** /starcoremain beta4 units 的完整单位速查表 */
    public static String[] table() {
        return new String[] {
                "§b=== Beta 4 动力单位与热力单位（SI）===",
                "§e[动力] §fτ(N·m) §7扭矩 · ω(rad/s) = 2π·RPM/60 §7角速度 · P(W) = τ·ω §7轴功率",
                "§e[动力] §fI(kg·m²) §7转动惯量 · E(J) = ½·I·ω² §7飞轮动能 · v(m/s) = ω·r §7线速度",
                "§e[热力] §fT(K) = t(°C)+273.15 §7温度 · Q(J) = ṁ·c_p·ΔT §7热量 · Φ(W) = Q/t §7热流率",
                "§e[热力] §fc_p(kJ/(kg·K)) §7比热容 · ṁ(kg/s) §7质量流量 · p(Pa) §7压力 · h(W/(m²·K)) §7换热系数",
                "§7工程换算 §f1 PS = 735.499 W §7| 1 hp = 745.700 W §7| 1 BTU/h = 0.293071 W",
                "§7工程换算 §f1 bar = 100 kPa §7| 1 atm = 101.325 kPa §7| 1 kWh = 3.6 MJ = 860.42 kcal",
                "§7模组时间 §f1 tick = 3.6 s = 0.001 h §7| 1 kW 持续 1 tick = 0.001 kWh = 3.6 kJ"
        };
    }

    public static String f(double v) { return f(v, 1); }

    public static String f(double v, int digits) {
        double d = Double.isFinite(v) ? v : 0.0;
        return String.format(java.util.Locale.ROOT, "%." + digits + "f", d);
    }

    private PowerUnits() {}
}

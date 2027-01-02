package com.owner.techdemo.a3industry;

/**
 * 1.3 Alpha 3 — 全模组统一工程计量单位体系（SI / IEC）。
 *
 * 电力：V（伏特）、A（安培）、W/kW/MW（瓦特）、J/kJ/MJ（焦耳）、kWh（千瓦时）
 * 流体：Pa/kPa/MPa（压强）、mB/L（体积，1000 mB = 1 L）
 * 热工：°C / K（摄氏度 / 开尔文）
 * 机械：N·m（扭矩）、RPM（转每分）、rad/s（角速度）、kW（机械功率）
 * 载具：kg（质量）、m/s 与 km/h（速度）、km（里程）
 *
 * 核心物理关系（全部为真实公式，不做拍脑袋换算）：
 *   ω [rad/s] = RPM × 2π / 60
 *   P_mech [W] = τ [N·m] × ω [rad/s]
 *   F_drive [N] = τ [N·m] × 传动比 / 轮半径 [m]
 *   E [kWh] = P [kW] × t [h]（1 tick = 3.6 s = 0.001 h，与 MainsGrid 时间压缩一致）
 *   L_lift [N] = 0.5 × ρ × v² × S × C_L
 */
public final class Units {

    public static final double AIR_DENSITY = 1.225;   // kg/m³，海平面 15°C
    public static final double GRAVITY = 9.80665;     // m/s²
    public static final double HOURS_PER_TICK = 0.001; // 与 MainsGrid.HOURS_PER_TICK 一致
    public static final double J_PER_KWH = 3_600_000.0;
    public static final double MB_PER_L = 1000.0;

    /** RPM → rad/s */
    public static double radPerSec(double rpm) { return rpm * 2.0 * Math.PI / 60.0; }

    /** 扭矩 N·m + 转速 RPM → 机械功率 kW */
    public static double mechKw(double torqueNm, double rpm) {
        return torqueNm * radPerSec(rpm) / 1000.0;
    }

    /** 机械功率 kW + 转速 RPM → 扭矩 N·m */
    public static double torqueFromKw(double kw, double rpm) {
        double w = radPerSec(rpm);
        return w < 1e-6 ? 0.0 : kw * 1000.0 / w;
    }

    /** 功率 kW 持续 1 tick 所消耗的电能 kWh */
    public static double kwhPerTick(double kw) { return kw * HOURS_PER_TICK; }

    /** m/s → km/h */
    public static double kmh(double ms) { return ms * 3.6; }

    /** km/h → m/s */
    public static double ms(double kmh) { return kmh / 3.6; }

    /** 伏特 */
    public static String volt(double v) { return fmt(v) + " V"; }

    /** 安培 */
    public static String amp(double a) { return fmt(a) + " A"; }

    /** 功率 W / kW / MW（输入 W） */
    public static String watt(double w) {
        if (Math.abs(w) >= 1_000_000) return fmt(w / 1_000_000) + " MW";
        if (Math.abs(w) >= 1000) return fmt(w / 1000) + " kW";
        return fmt(w) + " W";
    }

    /** 功率 kW 简写 */
    public static String power(double kw) { return watt(kw * 1000.0); }

    /** 能量 J / kJ / MJ（输入 J） */
    public static String joule(double j) {
        if (Math.abs(j) >= 1_000_000) return fmt(j / 1_000_000) + " MJ";
        if (Math.abs(j) >= 1000) return fmt(j / 1000) + " kJ";
        return fmt(j) + " J";
    }

    /** 能量 kJ 简写 */
    public static String energy(double kj) { return joule(kj * 1000.0); }

    /** 电能 kWh（输入 kWh） */
    public static String kwh(double kwh) { return fmt(kwh, 3) + " kWh"; }

    /** 压强 Pa / kPa / MPa（输入 kPa） */
    public static String pressure(double kpa) {
        if (Math.abs(kpa) >= 1000) return fmt(kpa / 1000) + " MPa";
        if (Math.abs(kpa) < 1) return fmt(kpa * 1000) + " Pa";
        return fmt(kpa) + " kPa";
    }

    /** 温度 °C 及其开尔文值 */
    public static String temp(double c) { return fmt(c) + " °C (" + fmt(c + 273.15) + " K)"; }

    /** 扭矩 N·m */
    public static String torque(double nm) { return fmt(nm) + " N·m"; }

    /** 转速 RPM */
    public static String rpm(double rpm) { return fmt(rpm) + " RPM (" + fmt(radPerSec(rpm), 2) + " rad/s)"; }

    /** 速度 m/s 与 km/h（输入 m/s） */
    public static String speed(double ms) { return fmt(ms, 2) + " m/s (" + fmt(kmh(ms), 1) + " km/h)"; }

    /** 体积 mB / L（输入 mB） */
    public static String volume(double mb) {
        if (Math.abs(mb) >= MB_PER_L) return fmt(mb / MB_PER_L, 2) + " L";
        return fmt(mb) + " mB";
    }

    /** 质量 kg / t */
    public static String mass(double kg) {
        if (Math.abs(kg) >= 1000) return fmt(kg / 1000, 2) + " t";
        return fmt(kg, 1) + " kg";
    }

    /** 距离 m / km */
    public static String distance(double m) {
        if (Math.abs(m) >= 1000) return fmt(m / 1000, 2) + " km";
        return fmt(m, 1) + " m";
    }

    /** 升力 N（输入 m/s、翼面积 m²、升力系数） */
    public static double liftN(double speedMs, double wingAreaM2, double cl) {
        return 0.5 * AIR_DENSITY * speedMs * speedMs * wingAreaM2 * cl;
    }

    public static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }

    public static String fmt(double v) { return fmt(v, 1); }

    public static String fmt(double v, int digits) {
        double d = Double.isFinite(v) ? v : 0.0;
        return String.format(java.util.Locale.ROOT, "%." + digits + "f", d);
    }

    /** /units 命令打印的换算速查表 */
    public static String[] table() {
        return new String[] {
                "§b=== StarCore Comprehensive 统一工程计量单位 (SI / IEC) ===",
                "§7电力 §f1 kW = 1000 W = 220 V × 4.545 A §7| 1 kWh = 3.6 MJ",
                "§7流体 §f1 L = 1000 mB §7| 1 MPa = 1000 kPa = 1,000,000 Pa",
                "§7热工 §fT(K) = t(°C) + 273.15 §7| Q(kJ) = C(kJ/°C) × ΔT",
                "§7机械 §fω(rad/s) = RPM × 2π/60 §7| P(kW) = τ(N·m) × ω / 1000",
                "§7牵引 §fF(N) = τ(N·m) × 传动比 / 轮半径(m) §7| a = F / m",
                "§7气动 §fL(N) = 0.5 × ρ(1.225 kg/m³) × v² × S × C_L",
                "§7时间 §f1 tick = 3.6 s = 0.001 h §7| 1 m/s = 3.6 km/h",
                "§7提示 §f/starcoremain units status §7查看当前世界四网与动力实时读数"
        };
    }

    private Units() {}
}

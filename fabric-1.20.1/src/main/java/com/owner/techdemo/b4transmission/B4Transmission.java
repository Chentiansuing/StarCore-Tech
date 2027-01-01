package com.owner.techdemo.b4transmission;

/**
 * 1.3 Beta 4 — 机械传动与热工动力（纯科技，全 SI 单位）。
 *
 * 设备常量全部取自真实机械设计手册的典型工业值：
 *   轴功率 P = τ·ω；ω = 2π·RPM/60
 *   齿轮传动比 i = z₂/z₁；τ₂ = i·η·τ₁；ω₂ = ω₁/i
 *   带速 v = ω·r；链速 v = z·p·RPM/60
 *   摩擦离合器 T = μ·F·R·n
 *   飞轮储能 E = ½·I·ω²，实心圆盘 I = ½·m·r²
 *   轴承摩擦功耗 P_f = μ·F·r·ω；油温升 ΔT = P_f/(ṁ·c_p)
 *   蒸汽轮机轴功率 P = ṁ·Δh·η
 */
public final class B4Transmission {

    /** 工位编号（与 B4Blocks.workKind 对应） */
    public static final int SHAFT = 0;
    public static final int GEAR = 1;
    public static final int PLANETARY = 2;
    public static final int BELT = 3;
    public static final int CHAIN = 4;
    public static final int CLUTCH = 5;
    public static final int COUPLING = 6;
    public static final int FLYWHEEL = 7;
    public static final int BEARING = 8;
    public static final int TURBINE = 9;
    public static final int DYNO = 10;
    public static final int GOVERNOR = 11;

    /** 额定输入转速（RPM） */
    public static final double BASE_RPM = 600.0;
    /** 额定输入扭矩（N·m） */
    public static final double BASE_TORQUE = 42.0;
    /** 额定轴功率（kW）：42 × 62.83 / 1000 ≈ 2.64 kW */
    public static final double BASE_SHAFT_KW = 2.64;

    /** 齿轮副齿数 z₁ / z₂ 与啮合效率 */
    public static final int GEAR_Z1 = 18, GEAR_Z2 = 54;
    public static final double GEAR_EFF = 0.96;
    /** 行星排太阳轮/齿圈齿数与效率 */
    public static final int PLANET_SUN = 24, PLANET_RING = 72;
    public static final double PLANET_EFF = 0.97;
    /** 带轮半径 (m) 与滑移率 */
    public static final double BELT_R1 = 0.12, BELT_R2 = 0.24, BELT_SLIP = 0.018;
    /** 链轮齿数、节距 (m) 与效率 */
    public static final int CHAIN_Z1 = 15, CHAIN_Z2 = 45;
    public static final double CHAIN_PITCH = 0.0127, CHAIN_EFF = 0.98;
    /** 摩擦离合器：摩擦系数、压紧力 (N)、有效半径 (m)、摩擦面数 */
    public static final double CLUTCH_MU = 0.35, CLUTCH_FORCE = 1800.0, CLUTCH_R = 0.09;
    public static final int CLUTCH_SURFACES = 2;
    /** 弹性联轴器额定扭矩与扭转刚度 */
    public static final double COUPLING_RATED_NM = 120.0, COUPLING_K_NM_RAD = 4200.0;
    /** 飞轮：质量 (kg)、半径 (m) */
    public static final double FLYWHEEL_MASS = 48.0, FLYWHEEL_R = 0.28;
    /** 轴承：摩擦系数、径向载荷 (N)、轴颈半径 (m)、润滑油流量 (kg/s)、比热容 kJ/(kg·K) */
    public static final double BEARING_MU = 0.004, BEARING_LOAD_N = 2400.0, BEARING_JOURNAL_R = 0.025;
    public static final double BEARING_OIL_FLOW = 0.03, OIL_CP = 1.9;
    /** 蒸汽轮机：蒸汽质量流量 (kg/s)、焓降 (kJ/kg)、内效率、机械效率 */
    public static final double TURBINE_FLOW = 0.42, TURBINE_DH = 1450.0;
    public static final double TURBINE_INTERNAL_EFF = 0.78, TURBINE_MECH_EFF = 0.97;
    /** 测功机满量程扭矩与转速 */
    public static final double DYNO_MAX_NM = 200.0, DYNO_MAX_RPM = 3000.0;
    /** 离心调速器飞球质量 (kg)、回转半径 (m) */
    public static final double GOVERNOR_MASS = 0.65, GOVERNOR_R = 0.11;

    /** 每 tick 的压缩时间（与 MainsGrid / Units 一致：1 tick = 3.6 s = 0.001 h） */
    public static final double SECONDS_PER_TICK = 3.6;
    public static final double HOURS_PER_TICK = 0.001;
    /** 标准重力加速度 m/s² */
    public static final double G0 = 9.80665;
    /** 钢密度 kg/m³、铜密度 kg/m³、润滑油密度 kg/m³ */
    public static final double RHO_STEEL = 7850.0, RHO_COPPER = 8960.0, RHO_OIL = 870.0;

    private B4Transmission() {}
}

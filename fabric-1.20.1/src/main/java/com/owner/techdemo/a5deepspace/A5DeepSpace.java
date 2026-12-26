package com.owner.techdemo.a5deepspace;

/** 1.3 Alpha 5 — 深空与聚变工业公共常量。 */
public final class A5DeepSpace {

    /** 全部 Alpha 5 注册 ID 的统一前缀。 */
    public static final String PREFIX = "a5d_";

    /** 流体网介质 ID。 */
    public static final String FLUID_HEAVY_WATER = "a5d_heavy_water";
    public static final String FLUID_O2 = "a5d_o2";
    public static final String FLUID_WATER_LOOP = "a5d_water_loop";
    public static final String FLUID_XENON = "a5d_xenon";

    /** D-T 聚变：每支微型燃料靶丸含 3.8×10⁻⁷ mol 反应对（约 1.9 µg D-T），使 8+8 支/循环对应约 3 kW 并网功率，匹配 16 A 市电断路器。 */
    public static final double MOL_PER_CELL = 3.8e-7;
    /** 单次聚变循环时长 (tick)。 */
    public static final int FUSION_CYCLE_TICKS = 200;
    /** 聚变热电转换效率。 */
    public static final double FUSION_EFFICIENCY = 0.42;
    /** 聚变堆并网电动势 (V)。 */
    public static final double FUSION_VOLTAGE = 220.0;
    /** 聚变堆点火耗电 (kW)。 */
    public static final double FUSION_IGNITION_KW = 12.0;

    /** 探测器载荷类型。 */
    public static final int PROBE_SURVEY = 0;
    public static final int PROBE_SCIENCE = 1;
    public static final int PROBE_RELAY = 2;

    /** 深空探测器默认目标轨道高度 (km)，近地同步轨道。 */
    public static final double DEFAULT_TARGET_KM = 35786.0;

    private A5DeepSpace() {}
}

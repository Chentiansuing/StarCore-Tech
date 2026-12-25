package com.owner.techdemo.a4space;

/** 1.3 Alpha 4 — 航天与轨道工业公共常量。 */
public final class A4Space {

    /** 全部 Alpha 4 注册 ID 的统一前缀（便于审计与命令筛选）。 */
    public static final String PREFIX = "a4s_";

    /** 流体网推进剂 ID（与 220b 流体系统共用命名规则）。 */
    public static final String FLUID_RP1 = "a4s_rp1";
    public static final String FLUID_LOX = "a4s_lox";
    public static final String FLUID_LH2 = "a4s_lh2";

    /** 载荷类型（写入卫星实体 NBT）。 */
    public static final int PAYLOAD_RELAY = 0;
    public static final int PAYLOAD_OBSERVER = 1;
    public static final int PAYLOAD_LAB = 2;

    /** 标准发射目标轨道高度 (km)。 */
    public static final double TARGET_ORBIT_KM = 200.0;

    private A4Space() {}
}

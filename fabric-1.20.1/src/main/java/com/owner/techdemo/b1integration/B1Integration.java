package com.owner.techdemo.b1integration;

/** 1.3 Beta 1 — 全域工业闭环常量（SI 单位，纯科技）。 */
public final class B1Integration {

    /** MES 制造执行主控台额定功率 (kW)。 */
    public static final double MES_KW = 1.2;
    /** 超算集群调度器额定功率 (kW)。 */
    public static final double SCHED_KW = 1.4;
    /** OHT 天车吊具额定功率 (kW) / 行走速度 (m/s) / 单次行走距离 (m)。 */
    public static final double OHT_KW = 0.9, OHT_SPEED = 1.2, OHT_DISTANCE = 6.0;
    /** AGV 充电桩充电功率 (kW) / 电芯容量 (kWh) / 行驶速度 (m/s)。 */
    public static final double AGV_CHARGE_KW = 0.36, AGV_BATTERY_KWH = 0.48, AGV_SPEED = 0.8;
    /** 六轴伺服机械臂额定功率 (kW) / 理想节拍 (s)。 */
    public static final double ARM_KW = 1.1, ARM_CYCLE_S = 4.5;
    /** CNC 数控机床额定功率 (kW) / 冷却液消耗 (mB/件) / 排热 (kJ/件) / 理想节拍 (s)。 */
    public static final double CNC_KW = 3.2, CNC_HEAT_KJ = 45.0, CNC_CYCLE_S = 12.0;
    public static final int CNC_COOLANT_MB = 24;
    /** 机器视觉质检工位额定功率 (kW) / 理想节拍 (s) / 基准良率。 */
    public static final double QC_KW = 0.8, QC_CYCLE_S = 3.0, QC_BASE_YIELD = 0.92;
    /** 自动化立体仓库额定功率 (kW) / 堆垛机节拍 (s)。 */
    public static final double ASRS_KW = 0.7, ASRS_CYCLE_S = 5.0;
    /** 全厂能源路由器额定功率 (kW) / 额定母线电流上限 (A)。 */
    public static final double ROUTER_KW = 0.6, ROUTER_LIMIT_A = 32.0;
    /** 工业网关额定功率 (kW) / 每单结算企业币。 */
    public static final double GATEWAY_KW = 0.5;
    public static final long GATEWAY_ORDER_COIN = 120L;
    /** 液冷 CDU 额定功率 (kW) / 冷却液流量 (L/min) / 换热能力 (kW)。 */
    public static final double CDU_KW = 1.6, CDU_FLOW_LPM = 12.0, CDU_CAPACITY_KW = 18.0;
    /** 余热回收模块额定功率 (kW) / 入口热网温度门槛 (°C) / 卡诺相对效率。 */
    public static final double HRE_KW = 0.4, HRE_INLET_C = 120.0, HRE_CARNOT_FRACTION = 0.28;
    /** 冷却液比热容 (kJ/(kg·K)) 与密度 (kg/L)。 */
    public static final double COOLANT_CP = 3.9, COOLANT_RHO = 1.05;
    /** 环境基准温度 (K)。 */
    public static final double AMBIENT_K = 293.15;

    /** B1WorkBlockEntity 工位类型。 */
    public static final int OHT = 0;
    public static final int AGV = 1;
    public static final int ARM = 2;
    public static final int CNC = 3;
    public static final int QC = 4;
    public static final int ASRS = 5;
    public static final int ROUTER = 6;
    public static final int GATEWAY = 7;

    /** B1ThermalLoopBlockEntity 类型。 */
    public static final int CDU = 0;
    public static final int HEAT_RECOVERY = 1;

    /** 每 tick 基础市电能量 (kWh)，20 tick = 1 s。 */
    public static final double TICK_H = 1.0 / (20.0 * 3600.0);

    private B1Integration() {}
}

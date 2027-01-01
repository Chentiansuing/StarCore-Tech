package com.owner.techdemo.b2twin;

/** 1.3 Beta 2 — 预测性维护与工业数字孪生常量（SI 单位，纯科技）。 */
public final class B2Twin {

    /** 数字孪生主控服务器额定功率 (kW) / 扫描半径 (格)。 */
    public static final double TWIN_SERVER_KW = 2.4, TWIN_RADIUS = 12.0;
    /** 三轴振动监测仪额定功率 (kW) / 采样率 (Hz) / ISO 10816 报警阈值 (mm/s RMS)。 */
    public static final double VIB_KW = 0.35, VIB_SAMPLE_HZ = 2560.0, VIB_ALARM_MMS = 7.1;
    /** 红外热像仪额定功率 (kW) / 发射率 / 视场面积 (m²) / 噪声等效温差 (K)。 */
    public static final double IR_KW = 0.45, IR_EMISSIVITY = 0.92, IR_AREA_M2 = 0.04, IR_NETD_K = 0.05;
    /** 频谱分析仪额定功率 (kW) / 最高分析频率 (Hz) / 奈奎斯特采样率 (Hz)。 */
    public static final double FFT_KW = 0.8, FFT_FMAX_HZ = 1200.0;
    /** 超声探伤仪额定功率 (kW) / 钢中纵波声速 (m/s) / 时基分辨率 (ns)。 */
    public static final double US_KW = 0.6, US_SPEED_MPS = 5920.0, US_TIME_RES_NS = 2.0;
    /** 油液铁谱分析仪额定功率 (kW) / 冷却液采样量 (mB) / 磨粒报警 (ppm)。 */
    public static final double OIL_KW = 0.5;
    public static final int OIL_SAMPLE_MB = 8;
    public static final double OIL_ALARM_PPM = 120.0;
    /** PID 闭环控制器额定功率 (kW) / 比例、积分、微分增益。 */
    public static final double PID_KW = 0.4, PID_KP = 2.2, PID_KI = 0.35, PID_KD = 0.08;
    /** 预测性维护调度器额定功率 (kW) / 威布尔形状参数 β / 尺度参数 η (h)。 */
    public static final double PRED_KW = 1.1, WEIBULL_BETA = 1.8, WEIBULL_ETA_H = 4200.0;
    /** 备件立体库额定功率 (kW) / 年需求 (件) / 单次订货成本 (币) / 单位年持有成本 (币)。 */
    public static final double SPARES_KW = 0.75, EOQ_D = 600.0, EOQ_S = 45.0, EOQ_H = 2.4;
    /** 批次追溯终端额定功率 (kW)。 */
    public static final double TRACE_KW = 0.45;
    /** 六西格玛 SPC 工位额定功率 (kW) / 单件节拍 (s) / 规格上下限与过程标准差。 */
    public static final double SPC_KW = 0.65, SPC_CYCLE_S = 3.5, SPC_USL = 10.0, SPC_LSL = 8.0, SPC_SIGMA = 0.28;
    /** OPC UA 实时网关额定功率 (kW) / 确定性周期 (ms) / 每单结算企业币。 */
    public static final double OPCUA_KW = 0.7, OPCUA_CYCLE_MS = 4.0;
    public static final long OPCUA_ORDER_COIN = 150L;
    /** 卡尔曼滤波过程噪声方差与观测噪声方差。 */
    public static final double KALMAN_Q = 0.02, KALMAN_R = 0.15;
    /** 标准正态 z 值（95% 服务水准）与提前期需求标准差 (件/周)。 */
    public static final double SS_Z = 1.645, SS_SIGMA = 9.0, SS_LEAD_W = 2.0;
    /** 环境基准温度 (K)。 */
    public static final double AMBIENT_K = 293.15;

    /** B2WorkBlockEntity 工位类型。 */
    public static final int VIB_SENSOR = 0;
    public static final int IR_CAMERA = 1;
    public static final int FFT_ANALYZER = 2;
    public static final int ULTRASONIC = 3;
    public static final int OIL_ANALYZER = 4;
    public static final int PID_CONTROLLER = 5;
    public static final int SPARES_CRANE = 6;
    public static final int BATCH_TRACER = 7;
    public static final int SPC_STATION = 8;
    public static final int OPCUA_GATEWAY = 9;

    /** B2TwinBlockEntity 类型。 */
    public static final int TWIN_SERVER = 0;
    public static final int PRED_SCHEDULER = 1;

    /** 每 tick 基础市电能量 (kWh)，20 tick = 1 s。 */
    public static final double TICK_H = 1.0 / (20.0 * 3600.0);

    private B2Twin() {}
}

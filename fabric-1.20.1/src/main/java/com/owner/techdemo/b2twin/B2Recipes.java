package com.owner.techdemo.b2twin;

/** 1.3 Beta 2 — 预测性维护与数字孪生工序链说明。 */
public final class B2Recipes {

    public static final String[] FLOW = {
            "① 三轴振动采集：MEMS 加速度计 2560 Hz 采样 → ISO 10816-3 振动烈度分级",
            "② 频谱诊断：24 位 Δ-Σ ADC → 奈奎斯特判据与 BPFI/BPFO 轴承特征频率",
            "③ 红外热像与辐射测温：热电堆 + Stefan-Boltzmann 计算热面辐射散热",
            "④ 超声探伤：压电换能器 5920 m/s 纵波回波，d=c·Δt/2 定位缺陷",
            "⑤ 油液铁谱：冷却液 8 mB 采样，磨粒 ppm 趋势与磨损率报警",
            "⑥ PID 闭环与数字孪生：铷钟授时 + 卡尔曼滤波估计 + 威布尔剩余寿命调度",
            "⑦ EOQ 备件与 SPC 质量：安全库存补货、C_pk 过程能力、批次谱系与 OPC UA 订单结算"
    };

    private B2Recipes() {}
}

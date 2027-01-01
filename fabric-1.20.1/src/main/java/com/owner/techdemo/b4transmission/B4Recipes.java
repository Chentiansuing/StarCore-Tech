package com.owner.techdemo.b4transmission;

/** 1.3 Beta 4 — 机械传动与热工动力工序链说明。 */
public final class B4Recipes {

    public static final String[] FLOW = {
            "① 精密轴系：钢轴 + 深沟球轴承 + 轴承座 → 摩擦扭矩 μ·F·r 与润滑油温升 ΔT=P/(ṁ·c_p)",
            "② 齿轮放大：斜齿齿轮 + 齿轮机壳 → 传动比 i=z₂/z₁，τ₂=i·η·τ₁，ω₂=ω₁/i",
            "③ 行星减速：太阳轮/齿圈 + 传动机壳 → i=1+z_r/z_s，高扭矩低背隙输出",
            "④ 带链柔性传动：V 带滑移 1.8% / 滚子链节距 12.7 mm → 线速度 v=ω·r 与 z·p·RPM/60",
            "⑤ 离合与储能：摩擦片 T=μ·F·R·n + 飞轮 E=½·I·ω² → 平滑接合与惯量缓冲",
            "⑥ 蒸汽轮机与调速：热网抽热 → ṁ·Δh·η 轴功率，离心调速器 m·ω²·r 反馈稳速",
            "⑦ 测功与机壳封装：测功机 P=τ·ω 标定 → 机壳面板封装成完整传动机组，零额外操作"
    };

    private B4Recipes() {}
}

package com.owner.techdemo.b1integration;

import net.minecraft.item.Item;

/** 1.3 Beta 1 — 产线工序链与物料流说明（合成配方见 data/starcoretech/recipes）。 */
public final class B1Recipes {

    public record LineStep(String label, String machine, Item input, Item output,
                           String medium, double cycleS, double kw) {
    }

    /** 晶圆厂 → 自动化封测 → 精密装配 → 集群调度的完整 Beta 1 闭环。 */
    public static final LineStep[] FLOW = {
            new LineStep("OHT 晶圆自动转运", "b1i_oht_hoist",
                    com.owner.techdemo.a6semiconductor.A6Items.SILICON_WAFER,
                    com.owner.techdemo.a6semiconductor.A6Items.PROCESSED_WAFER,
                    "悬挂轨道 1.2 m/s", 10.0, B1Integration.OHT_KW),
            new LineStep("CNC 精密导轨加工", "b1i_cnc_machine",
                    com.owner.techdemo.thermal301a.Thermal301aItems.ALLOY_PLATE,
                    B1Items.LINEAR_RAIL,
                    "冷却液 24 mB + 排热 45 kJ", B1Integration.CNC_CYCLE_S, B1Integration.CNC_KW),
            new LineStep("六轴伺服装配", "b1i_robotic_arm",
                    B1Items.SERVO_DRIVE,
                    B1Items.HARMONIC_REDUCER,
                    "6-DOF 轨迹 4.5 s", B1Integration.ARM_CYCLE_S, B1Integration.ARM_KW),
            new LineStep("机器视觉质检", "b1i_vision_qc",
                    com.owner.techdemo.a6semiconductor.A6Items.DIE_GOOD,
                    com.owner.techdemo.a6semiconductor.A6Items.LOGIC_CHIP,
                    "工业相机 + 泊松良率门控", B1Integration.QC_CYCLE_S, B1Integration.QC_KW),
            new LineStep("AGV 电芯充电与配送", "b1i_agv_dock",
                    B1Items.AGV_BATTERY,
                    B1Items.EDGE_NODE,
                    "0.48 kWh 电芯 · 0.8 m/s", 60.0, B1Integration.AGV_CHARGE_KW),
            new LineStep("AS/RS 立体仓储", "b1i_asrs_rack",
                    B1Items.FIBER_PATCH,
                    B1Items.OHT_TROLLEY,
                    "FIFO 堆垛机 5 s", B1Integration.ASRS_CYCLE_S, B1Integration.ASRS_KW),
            new LineStep("工业网关订单结算", "b1i_industrial_gateway",
                    com.owner.techdemo.a6semiconductor.A6Items.LOGIC_CHIP,
                    null,
                    "EconLedger 120 币/单入国库", 20.0, B1Integration.GATEWAY_KW),
    };

    private B1Recipes() {}
}

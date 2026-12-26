package com.owner.techdemo.a6semiconductor;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

/** 1.3 Alpha 6 — 半导体与超算工业公共常量与晶圆工艺 NBT 工具。 */
public final class A6Semiconductor {

    /** 全部 Alpha 6 注册 ID 的统一前缀。 */
    public static final String PREFIX = "a6s_";

    /** 工艺流体网介质 ID。 */
    public static final String FLUID_UPW = "a6s_upw";              // 超纯水 UPW (18.2 MΩ·cm)
    public static final String FLUID_COOLANT = "a6s_coolant";      // 液冷工质（去离子水/乙二醇）
    public static final String FLUID_PROCESS_GAS = "a6s_process_gas"; // 高纯工艺气体 (NF₃ / SiH₄ / Ar)

    /** 可选制程节点 (nm)，按先进程度升序。 */
    public static final int[] NODES = { 28, 14, 7, 5, 3 };
    public static final String[] NODE_NAMES = { "28 nm DUV", "14 nm DUV+SADP", "7 nm EUV", "5 nm EUV+SADP", "3 nm EUV+SAQP" };

    /** 晶圆工序阶段：0 曝光显影 → 1 等离子刻蚀 → 2 薄膜沉积 → 3 热处理/退火 → 4 CMP 抛光 → 5 可测试成品。 */
    public static final int STAGE_EXPOSED = 0;
    public static final int STAGE_ETCHED = 1;
    public static final int STAGE_DEPOSITED = 2;
    public static final int STAGE_ANNEALED = 3;
    public static final int STAGE_POLISHED = 4;
    public static final int STAGE_READY = 5;

    /** 300 mm 晶圆面积 (cm²) = π × 15² */
    public static final double WAFER_AREA_CM2 = Math.PI * 15.0 * 15.0;
    /** 默认裸片面积 (cm²)，约 8 mm × 8 mm = 0.64 cm² */
    public static final double DIE_AREA_CM2 = 0.64;

    /** 晶圆面有效曝光功率 (W)：250 W 等离子体光源 × 约 0.1% 集光与照明系统传输效率 ≈ 0.25 W。 */
    public static final double EUV_WAFER_POWER_W = 0.25;
    /** 每次曝光场所需曝光时间 (s)，按 1 tick = 3.6 s 映射。 */
    public static final double EXPOSURE_TIME_S = 0.9;
    /** 单场曝光视场面积 (cm²)，26 mm × 33 mm ≈ 8.58 cm² */
    public static final double FIELD_AREA_CM2 = 2.6 * 3.3;

    /** 超算机柜 IT 负载上限 (kW)，受 16 A 断路器限制。 */
    public static final double RACK_MAX_IT_KW = 3.2;
    /** 单芯片典型交换电容 (F) 与供电电压 (V) 基准（按节点缩放）。 */
    public static final double BASE_CAP_F = 1.4e-9;
    public static final double BASE_VOLT_V = 0.85;

    /** 写入晶圆/裸片/逻辑芯片的工艺 NBT。 */
    public static ItemStack stamp(ItemStack stack, int nodeNm, int stage, double doseMjCm2) {
        NbtCompound nbt = stack.getOrCreateNbt();
        nbt.putInt("a6s_node", nodeNm);
        nbt.putInt("a6s_stage", stage);
        nbt.putDouble("a6s_dose", doseMjCm2);
        return stack;
    }

    /** 读取工艺节点 (nm)；非半导体中间品返回 0。 */
    public static int nodeOf(ItemStack stack) {
        return stack.hasNbt() && stack.getNbt().contains("a6s_node") ? stack.getNbt().getInt("a6s_node") : 0;
    }

    /** 读取工序阶段；非半导体中间品返回 -1。 */
    public static int stageOf(ItemStack stack) {
        return stack.hasNbt() && stack.getNbt().contains("a6s_stage") ? stack.getNbt().getInt("a6s_stage") : -1;
    }

    /** 读取曝光剂量 (mJ/cm²)。 */
    public static double doseOf(ItemStack stack) {
        return stack.hasNbt() && stack.getNbt().contains("a6s_dose") ? stack.getNbt().getDouble("a6s_dose") : 0.0;
    }

    /** 按制程节点返回多重曝光次数：≥7 nm 单次，5 nm 2 次，3 nm 4 次（SAQP）。 */
    public static int multiPattern(int nodeNm) {
        if (nodeNm <= 3) return 4;
        if (nodeNm <= 5) return 2;
        return 1;
    }

    /** 节点在 NODES 数组中的下标；未知返回 -1。 */
    public static int nodeIndex(int nodeNm) {
        for (int i = 0; i < NODES.length; i++) if (NODES[i] == nodeNm) return i;
        return -1;
    }

    private A6Semiconductor() {}
}

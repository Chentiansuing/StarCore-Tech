package com.owner.techdemo.a6semiconductor;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

/** 1.3 Alpha 6 — 晶圆工序链说明（合成配方见 data/starcoretech/recipes）。 */
public final class A6Recipes {

    public record FabStep(String label, Block machine, int fromStage, int toStage,
                          Item input, String medium, double kw) {
    }

    public static final FabStep[] FAB_LINE = {
            new FabStep("EUV 曝光显影", A6Blocks.LITHOGRAPHY, -1, A6Semiconductor.STAGE_EXPOSED,
                    A6Items.SILICON_WAFER, "光刻胶 + EUV 掩模 + 超纯水", 1.8),
            new FabStep("等离子刻蚀", A6Blocks.ETCHER, A6Semiconductor.STAGE_EXPOSED, A6Semiconductor.STAGE_ETCHED,
                    A6Items.PROCESSED_WAFER, "高纯工艺气体", 2.2),
            new FabStep("薄膜沉积", A6Blocks.DEPOSITION, A6Semiconductor.STAGE_ETCHED, A6Semiconductor.STAGE_DEPOSITED,
                    A6Items.PROCESSED_WAFER, "高纯工艺气体", 2.8),
            new FabStep("热处理退火", A6Blocks.WAFER_FURNACE, A6Semiconductor.STAGE_DEPOSITED, A6Semiconductor.STAGE_ANNEALED,
                    A6Items.PROCESSED_WAFER, "热网 ≥650 °C", 3.5),
            new FabStep("化学机械抛光", A6Blocks.CMP, A6Semiconductor.STAGE_ANNEALED, A6Semiconductor.STAGE_POLISHED,
                    A6Items.PROCESSED_WAFER, "超纯水", 1.6),
            new FabStep("晶圆测试分选", A6Blocks.DIE_TESTER, A6Semiconductor.STAGE_POLISHED, A6Semiconductor.STAGE_READY,
                    A6Items.PROCESSED_WAFER, "泊松良率抽样", 1.4),
            new FabStep("先进封装", A6Blocks.CHIP_PACKAGER, A6Semiconductor.STAGE_READY, A6Semiconductor.STAGE_READY,
                    A6Items.DIE_GOOD, "导热界面材料 TIM", 2.0),
    };

    private A6Recipes() {}
}

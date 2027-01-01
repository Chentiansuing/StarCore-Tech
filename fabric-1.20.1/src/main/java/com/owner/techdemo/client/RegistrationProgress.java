package com.owner.techdemo.client;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 1.3 Prerelease 6 — 真实模组注册阶段记录，供启动加载动画可视化。
 * 每个阶段由 TechDemo.onInitialize() 在对应模块注册前打点。
 */
public final class RegistrationProgress {

    public static final List<String> STAGES = new CopyOnWriteArrayList<>();

    public static void mark(String stage) {
        STAGES.add(stage);
    }

    /** 连接远端服务器时本进程未执行 common 注册，提供同版本的阶段清单展示。 */
    public static List<String> displayStages() {
        if (!STAGES.isEmpty()) return STAGES;
        return List.of(
                "核心方块与物品", "Demo / Pre-Alpha 基础", "Alpha 1 电力与传动",
                "Alpha 2 网络与传送带", "Alpha 3 组合机械", "Alpha 4 航天与工厂",
                "Alpha 5 深空与聚变", "Alpha 6 半导体与超算", "Beta 1 全域工业闭环",
                "Beta 2 预测性维护", "Beta 4 机械传动与热工动力", "Prerelease 2 矿山采选与重工业",
                "Prerelease 3 实用机械与车间套件", "Prerelease 4 影像数据与绿石增强",
                "Prerelease 5 化工/仓储/输配电", "Prerelease 6 完整化学与 SSAA 集成",
                "EULA 2 与启动加载动画", "命令总入口 /starcoremain"
        );
    }

    private RegistrationProgress() {}
}

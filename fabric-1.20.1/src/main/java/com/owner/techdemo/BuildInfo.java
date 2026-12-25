package com.owner.techdemo;

/**
 * 1.3-alpha4.1 — 版本信息单一真相源（BuildInfo）。
 *
 * 所有运行时显示的版本号（命令、日志、GUI）都从此类读取，
 * 避免散落硬编码导致发布时漏改。发布新版本只需改：
 *   ① fabric-1.20.1/gradle.properties 的 mod_version
 *   ② 本类的 VERSION / PHASE 常量
 */
public final class BuildInfo {

    /** 完整版本字符串（与 fabric.mod.json 的 version 一致） */
    public static final String VERSION = "1.3-alpha4.1";

    /** 阶段中文名：Demo / Alpha / Beta / Beta 1.1 / RC / 正式 / 预发布 / 原型 / 预Alpha */
    public static final String PHASE = "Alpha 4.1 · 统一命令入口 /starcoremain 与航天轨道工业";

    /** 目标 Minecraft 版本 */
    public static final String MC_VERSION = "1.20.1";

    /** 分支名 */
    public static final String BRANCH = "Future-Platform";

    /** 内容规模（rc 稳定化统计，用于 /starcore info） */
    public static final int BLOCKS = 809;
    public static final int RECIPES = 995;
    public static final int LANGUAGES = 8;

    /** 带前缀的完整显示串 */
    public static String display() {
        return "v" + VERSION + " (" + PHASE + ")";
    }

    private BuildInfo() {}
}

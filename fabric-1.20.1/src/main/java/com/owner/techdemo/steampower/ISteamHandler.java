package com.owner.techdemo.steampower;

/**
 * 1.2 Beta 1 build64a — 蒸汽接口。
 * 任何 BlockEntity 实现它即可参与蒸汽网络（锅炉/管道/轮机/冷凝器）。
 * 纯公开接口，其他模组可接入，无需依赖内部实现。
 */
public interface ISteamHandler {

    /** 当前蒸汽量（单位：SPU，Steam Pressure Unit） */
    int getSteam();

    /** 蒸汽容量 */
    int getCapacity();

    /** 注入蒸汽，返回实际注入量 */
    default int receiveSteam(int amount, boolean simulate) { return 0; }

    /** 抽取蒸汽，返回实际抽取量 */
    default int extractSteam(int amount, boolean simulate) { return 0; }
}

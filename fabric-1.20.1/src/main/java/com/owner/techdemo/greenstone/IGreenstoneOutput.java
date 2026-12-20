package com.owner.techdemo.greenstone;

/**
 * 1.3 Prototype 2 — 绿石信号输出接口。
 * 实现它的方块实体可向相邻绿石线/逻辑元件输出信号。
 */
public interface IGreenstoneOutput {
    /** 当前输出强度（0-15） */
    int getOutput();
}

package com.owner.techdemo.api;

import net.minecraft.nbt.NbtCompound;

/**
 * 1.2 Beta 1 build109a — 旋转动力源接口。
 * 实现它的 BlockEntity 可向相邻传动轴（RotaryShaft）输出转速。
 * 让高速马达、蒸汽轮机等动力设备能被传动网络识别，其他模组也可接入。
 *
 * @since 1.2.0-beta1 (build109a)
 */
public interface IRotarySource {

    /** 当前输出转速（0.0 - 5.0+，1.0 = 标准转速） */
    float getOutputRpm();

    /** 是否正在输出动力 */
    default boolean isOutputting() { return getOutputRpm() > 0.01f; }

    /** 可选 NBT 持久化钩子 */
    default void writeRotaryNbt(NbtCompound nbt) {}

    /** 可选 NBT 持久化钩子 */
    default void readRotaryNbt(NbtCompound nbt) {}
}

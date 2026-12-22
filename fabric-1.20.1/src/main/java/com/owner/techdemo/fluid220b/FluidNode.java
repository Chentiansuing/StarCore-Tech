package com.owner.techdemo.fluid220b;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 1.3 build 220b — 流体节点接口：按「朝向」暴露流体、压力与吞吐能力。 */
public interface FluidNode {

    /** 朝 toward 方向呈现的流体 ID；空串表示可通用于任意流体（阀门/仪表）。 */
    default String sideFluid(World world, BlockPos pos, Direction toward) { return ""; }

    /** 朝 toward 方向可提供的流体量（mB）。 */
    default int sideAmount(World world, BlockPos pos, Direction toward) { return 0; }

    /** 朝 toward 方向是否允许流体连通。 */
    default boolean sideConducts(World world, BlockPos pos, Direction toward) { return true; }

    /** 朝 toward 方向提供的压力（kPa，相对 100 kPa 基准的增压）。 */
    default double sidePressure(World world, BlockPos pos, Direction toward) { return 0.0; }

    /** 从该侧抽出流体，返回实际抽出量（mB）。 */
    default int drainSide(World world, BlockPos pos, Direction toward, String id, int mb) { return 0; }

    /** 从该侧注入流体，返回实际注入量（mB）。 */
    default int fillSide(World world, BlockPos pos, Direction toward, String id, int mb) { return 0; }
}

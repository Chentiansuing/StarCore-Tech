package com.owner.techdemo.thermal301a;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 build 301a — 热网节点接口：按「朝向」暴露传导温度、热容与吞吐能力。
 *
 * <p>热源（电弧炉/感应炉）只通过 {@link #sideTemperature} 给出辐射温度并向热网
 * {@link ThermalGrid.Grid#inject} 注入热量；蓄热器与工艺设备以自身
 * {@link #thermalTemp} 存储真实热量，保证能量守恒、无法凭空产热。
 */
public interface ThermalNode {

    /** 朝 toward 方向判断是否允许热传导（与 FluidNode.sideConducts 区分，便于设备同时接入热/流体网）。 */
    default boolean thermalConducts(World world, BlockPos pos, Direction toward) { return true; }

    /** 朝 toward 方向呈现的传导温度（°C）；<= 环境温度表示不作为热源。 */
    default double sideTemperature(World world, BlockPos pos, Direction toward) { return Thermal301a.AMBIENT; }

    /** 节点自身蓄热温度（°C）。 */
    default double thermalTemp() { return Thermal301a.AMBIENT; }

    /** 节点热容（kJ/°C）；0 表示不蓄热（导热管/阀门/仪表/热源）。 */
    default double thermalCapacity() { return 0.0; }

    /** 从本节点抽出最多 kj 热量，返回实际抽出量（kJ）。 */
    default double extractHeat(World world, BlockPos pos, double kj) { return 0.0; }

    /** 向本节点注入最多 kj 热量，返回实际注入量（kJ）。 */
    default double injectHeat(World world, BlockPos pos, double kj) { return 0.0; }
}

package com.owner.techdemo.mains58z;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.3 build113a — 市电系统扩展设备统一接口。
 *
 * 求解器（{@link MainsGrid}）只认这一组方法，因此任何包里的方块实体都能接入市电网络：
 *  - 负载：{@link #mainsDemand} 返回额定电流（A）；<=0 视为非负载；
 *  - 开关：{@link #mainsConducts} 为 false 时求解器 BFS 在此断开（交流接触器 / 熔断器盒）；
 *  - 保护：{@link #mainsProtectionRating} > 0 为过流保护器件（熔断器盒 25A 等），
 *          过流时求解器调用 {@link #mainsTrip} 让其动作；
 *  - 调压：{@link #mainsVoltageRatio} 在电压松弛穿过本设备时乘入（自耦调压器）。
 */
public interface MainsDevice {

    /** 额定负载电流（A）；0 = 不是负载。 */
    default double mainsDemand(World world, BlockPos pos) { return 0.0; }

    /** 是否导通；断开时作为回路断路点。 */
    default boolean mainsConducts(World world, BlockPos pos) { return true; }

    /** 过流保护额定电流（A）；<=0 = 非保护器件。 */
    default double mainsProtectionRating() { return 0.0; }

    /** 过流动作（跳闸 / 熔断）；返回是否已动作。 */
    default boolean mainsTrip(World world, BlockPos pos) { return false; }

    /** 调压比：电压穿过本设备时乘以该系数（默认 1.0）。 */
    default double mainsVoltageRatio() { return 1.0; }

    /** 1.3 Alpha Milestone 2：作为市电电源时的电动势（V）；<=1 表示不是电源。 */
    default double mainsSourceEmf(World world, BlockPos pos) { return 0.0; }

    /** 1.3 Alpha Milestone 2：作为市电电源时的额定电流（A）。 */
    default double mainsSourceAmps(World world, BlockPos pos) { return 0.0; }
}

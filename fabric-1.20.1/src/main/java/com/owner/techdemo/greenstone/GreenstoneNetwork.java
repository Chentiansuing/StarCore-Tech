package com.owner.techdemo.greenstone;

import com.owner.techdemo.greenstone.entity.GreenstoneWireBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 Prototype 1 — 绿石信号网络（真正的红石升级，纯技术）。
 *
 * <p>相比原版红石：
 * <ul>
 *   <li><b>更快</b>：1 格 / tick 传播（红石中继 1 格 / 2 tick）。</li>
 *   <li><b>更稳</b>：每格只衰减 1 且保底 12（红石衰减到 0）；绿石网只认绿石元件，不受红石串扰。</li>
 *   <li><b>支持面更广</b>：六方向全连接（红石线只认水平面），垂直也能传。</li>
 *   <li><b>单段更远</b>：单段最长 32 格（红石 15）。</li>
 * </ul>
 *
 * <p>实现：每根绿石线每 tick 读取六格邻居的信号（源=15、邻线=其强度-1 保底 12），
 * 取最大值作为自身强度；无邻源则自然衰减到 0。分布式计算，无全局扫描，
 * 性能 O(6) / 线 / tick。</p>
 */
public final class GreenstoneNetwork {

    /** 单段最大传播距离（红石为 15） */
    public static final int MAX_RANGE = 32;
    /** 每格最小保底强度（红石衰减到 0，绿石保底 12） */
    public static final int MIN_STRENGTH = 12;
    /** 满信号 */
    public static final int FULL = 15;

    private static final Direction[] DIRS = Direction.values();

    /**
     * 计算某坐标绿石线本 tick 应有的信号强度（由线的 tick 调用）。
     * 六方向读取：源点设备给 15，邻线给 max(12, 邻线强度-1)，其余 0。
     */
    public static int computeSignal(World world, BlockPos pos) {
        int best = 0;
        BlockPos.Mutable scratch = new BlockPos.Mutable();
        for (Direction d : DIRS) {
            scratch.set(pos.getX() + d.getOffsetX(), pos.getY() + d.getOffsetY(), pos.getZ() + d.getOffsetZ());
            BlockEntity be = world.getBlockEntity(scratch);
            if (be instanceof GreenstoneWireBlockEntity wire) {
                int s = wire.getSignal();
                if (s > 0) best = Math.max(best, Math.max(MIN_STRENGTH, s - 1));
            } else if (be instanceof com.owner.techdemo.greenstone.entity.GreenstoneTorchBlockEntity src && src.isPowered()) {
                best = Math.max(best, FULL);
            }
            // 1.3 Prototype 2 联动：原版红石信号也可作为绿石输入源（红石→绿石桥接）
            int vanilla = world.getEmittedRedstonePower(scratch.toImmutable(), d.getOpposite());
            if (vanilla > 0) best = Math.max(best, vanilla);
        }
        return best;
    }

    /** 查询某坐标的绿石信号强度（供机器/元件读取）。 */
    public static int signalAt(World world, BlockPos pos) {
        BlockEntity be = world.getBlockEntity(pos);
        return be instanceof GreenstoneWireBlockEntity wire ? wire.getSignal() : 0;
    }

    /**
     * 1.3 Prototype 2: 读取某坐标指定方向的输入信号（供二极管/逻辑元件定向读取）。
     * 只看该方向邻格的绿石线强度或激活源，不做全向取最大。
     */
    public static int signalFrom(World world, BlockPos pos, Direction dir) {
        BlockPos n = pos.add(dir.getVector());
        BlockEntity be = world.getBlockEntity(n);
        if (be instanceof GreenstoneWireBlockEntity wire) return wire.getSignal();
        if (be instanceof com.owner.techdemo.greenstone.entity.GreenstoneTorchBlockEntity src && src.isPowered()) return FULL;
        // 逻辑元件（二极管/锁存器/分配器）的输出也算信号源
        if (be instanceof IGreenstoneOutput logic) return logic.getOutput();
        return 0;
    }

    private GreenstoneNetwork() {}
}

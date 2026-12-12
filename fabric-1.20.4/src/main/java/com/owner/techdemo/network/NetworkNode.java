package com.owner.techdemo.network;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 网络节点接口 - Alpha 2 所有能接入网络的方块实体实现此接口。
 * 网络通过 BFS 从源点遍历所有相连且类型匹配的节点。
 */
public interface NetworkNode {
    /** 节点所属网络类型 */
    NetworkType getNetworkType();

    /** 是否与相邻坐标连接（子类根据方块类型判断，如导线只连特定方向） */
    default boolean canConnectTo(World world, BlockPos neighbor) { return true; }

    /** 是否为网络源（发电机/泵/服务器），源会启动 BFS */
    default boolean isSource() { return false; }

    /** 网络tick：每20tick由网络管理器调用 */
    default void networkTick(World world, BlockPos pos, NetworkSnapshot snapshot) {}
}

package com.owner.techdemo.network;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.*;

/**
 * 网络管理器 —— Alpha 2 核心算法。
 * 用 BFS（广度优先搜索）从源点遍历所有同类型相连节点，形成网络快照。
 * 每 20 tick 由网络核心方块触发一次重算。
 */
public final class NetworkManager {

    private static final Direction[] DIRS = Direction.values();

    /** 从起点 BFS 找出同类型的整个连通网络 */
    public static Set<BlockPos> findNetwork(World world, BlockPos start, NetworkType type) {
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        visited.add(start);

        // 1.2.1-prerelease2 性能: curNode 每个节点只查一次（原实现每个方向重复 getNode），
        // 邻格坐标用 Mutable 复用，BFS 每 20 tick 全网络跑，网络大时省下大量哈希查找与对象分配。
        BlockPos.Mutable scratch = new BlockPos.Mutable();
        while (!queue.isEmpty()) {
            BlockPos cur = queue.poll();
            NetworkNode curNode = getNode(world, cur);
            if (curNode == null) continue;
            for (Direction d : DIRS) {
                scratch.set(cur.getX() + d.getOffsetX(), cur.getY() + d.getOffsetY(), cur.getZ() + d.getOffsetZ());
                BlockPos next = scratch.toImmutable();
                if (visited.contains(next)) continue;
                NetworkNode node = getNode(world, next);
                if (node == null || node.getNetworkType() != type) continue;
                // 双向连接判定
                if (!curNode.canConnectTo(world, next)) continue;
                if (!node.canConnectTo(world, cur)) continue;
                visited.add(next);
                queue.add(next);
            }
        }
        return visited;
    }

    /** 计算网络快照（产出/消耗统计） */
    public static NetworkSnapshot snapshot(World world, BlockPos start, NetworkType type) {
        Set<BlockPos> nodes = findNetwork(world, start, type);
        int produced = 0, consumed = 0;
        for (BlockPos p : nodes) {
            NetworkNode node = getNode(world, p);
            if (node == null) continue;
            if (node.isSource()) produced += 100; // 每个源基础产出
            consumed += 10; // 每个节点基础消耗
        }
        return new NetworkSnapshot(type, nodes, produced, consumed);
    }

    /** 把快照分发给网络内所有节点（调用 networkTick） */
    public static void broadcast(World world, NetworkSnapshot snapshot) {
        for (BlockPos p : snapshot.getNodes()) {
            NetworkNode node = getNode(world, p);
            if (node != null) node.networkTick(world, p, snapshot);
        }
    }

    /** 获取坐标处的 NetworkNode（若方块实体实现了接口） */
    public static NetworkNode getNode(World world, BlockPos pos) {
        if (world == null) return null;
        BlockEntity be = world.getBlockEntity(pos);
        return be instanceof NetworkNode node ? node : null;
    }

    /** 网络核心每20tick调用：找网络→生成快照→广播 */
    public static void tickNetwork(World world, BlockPos pos, NetworkType type) {
        if (world.isClient || world.getTime() % 20 != 0) return;
        NetworkSnapshot snap = snapshot(world, pos, type);
        broadcast(world, snap);
    }

    private NetworkManager() {}
}

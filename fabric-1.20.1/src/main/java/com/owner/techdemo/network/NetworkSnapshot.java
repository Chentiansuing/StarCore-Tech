package com.owner.techdemo.network;

import net.minecraft.util.math.BlockPos;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** 网络快照 - 一次 BFS 的结果，供节点查询 */
public final class NetworkSnapshot {
    private final NetworkType type;
    private final Set<BlockPos> nodes;
    private final int produced;
    private final int consumed;

    public NetworkSnapshot(NetworkType type, Set<BlockPos> nodes, int produced, int consumed) {
        this.type = type;
        this.nodes = Collections.unmodifiableSet(new HashSet<>(nodes));
        this.produced = produced;
        this.consumed = consumed;
    }

    public NetworkType getType() { return type; }
    public Set<BlockPos> getNodes() { return nodes; }
    public int size() { return nodes.size(); }
    public int getProduced() { return produced; }
    public int getConsumed() { return consumed; }

    /** 每个节点平均分得的能量（能量网络用） */
    public int perNode() { return nodes.isEmpty() ? 0 : produced / nodes.size(); }
}

package com.owner.techdemo.fluid220b;

import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * 1.3 Alpha Milestone 2 build 220b — 工艺流体网络求解器（压力 kPa / 流量 mB）。
 *
 *  - 按「面」判定连通与流体种类：转换器（锅炉/冷凝器/混合器/冷却器）两面分别呈现不同流体，
 *    因此水网与蒸汽网即使紧贴也不会串流；
 *  - 多源最大压力松弛：泵 +220 kPa、锅炉/罐 +100~320 kPa，每经过一格管损 0.5 kPa；
 *  - Grid.consume / fill 按压力从高到低从源节点抽取、向罐/转换器注入，实现真实物料守恒。
 */
public final class FluidGrid {
    public static final int MAX_NODES = 256;
    public static final double PIPE_LOSS = 0.5;
    public static final double BASE_PRESSURE = 100.0;
    private static final Map<World, Cache> CACHES = new WeakHashMap<>();

    private FluidGrid() {}

    private static final class Cache {
        long tick = Long.MIN_VALUE;
        final Map<BlockPos, Grid> byNode = new HashMap<>();
    }

    /** 一次连通分量求解结果。 */
    public static final class Grid {
        public final Set<BlockPos> nodes = new HashSet<>();
        public final Map<BlockPos, Double> pressures = new HashMap<>();
        public final Map<BlockPos, String> nodeFluids = new HashMap<>();
        public String fluid = "";
        public double peakPressure = 0.0;
        public int supplyMb = 0;
        public int consumedMb = 0;

        public double pressureAt(BlockPos p) { return pressures.getOrDefault(p, 0.0); }
        public boolean hasFluid(String id) { return !fluid.isEmpty() && fluid.equals(id); }

        /** 从本分量中压力最高的源节点抽出 mb 流体；返回实际抽出量。 */
        public int consume(World world, String id, int mb) {
            if (mb <= 0 || !hasFluid(id)) return 0;
            List<BlockPos> sources = new ArrayList<>(nodes);
            sources.sort((a, b) -> Double.compare(pressureAt(b), pressureAt(a)));
            int left = mb;
            for (BlockPos p : sources) {
                if (left <= 0) break;
                Double pr = pressures.get(p);
                if (pr == null || pr < 20.0) continue;
                if (!(world.getBlockEntity(p) instanceof FluidNode node)) continue;
                for (Direction d : Direction.values()) {
                    if (!id.equals(node.sideFluid(world, p, d))) continue;
                    if (node.sideAmount(world, p, d) <= 0) continue;
                    int got = node.drainSide(world, p, d, id, left);
                    if (got > 0) {
                        left -= got;
                        consumedMb += got;
                        break;
                    }
                }
            }
            return mb - left;
        }

        /** 向本分量中可接收的节点注入 mb 流体；返回实际注入量。 */
        public int fill(World world, String id, int mb) {
            if (mb <= 0 || !hasFluid(id)) return 0;
            int left = mb;
            for (BlockPos p : nodes) {
                if (left <= 0) break;
                if (!(world.getBlockEntity(p) instanceof FluidNode node)) continue;
                for (Direction d : Direction.values()) {
                    if (!id.equals(node.sideFluid(world, p, d))) continue;
                    int put = node.fillSide(world, p, d, id, left);
                    if (put > 0) { left -= put; break; }
                }
            }
            return mb - left;
        }
    }

    public static Grid at(World world, BlockPos pos) {
        if (world == null || world.isClient || pos == null) return new Grid();
        Cache c = CACHES.computeIfAbsent(world, k -> new Cache());
        long t = world.getTime();
        if (c.tick != t) { c.tick = t; c.byNode.clear(); }
        Grid g = c.byNode.get(pos);
        if (g != null) return g;
        g = solve(world, pos);
        for (BlockPos p : g.nodes) c.byNode.put(p, g);
        c.byNode.put(pos.toImmutable(), g);
        return g;
    }

    private static final class NodeV {
        final BlockPos pos;
        final double v;
        NodeV(BlockPos pos, double v) { this.pos = pos; this.v = v; }
    }

    private static Grid solve(World world, BlockPos origin) {
        Grid g = new Grid();
        Map<BlockPos, String> nf = new HashMap<>();
        ArrayDeque<BlockPos> q = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        q.add(origin);
        seen.add(origin);

        while (!q.isEmpty() && g.nodes.size() < MAX_NODES) {
            BlockPos p = q.poll();
            if (!Fluid220bBlocks.isFluid(world.getBlockState(p).getBlock())) continue;
            g.nodes.add(p.toImmutable());
            if (world.getBlockEntity(p) instanceof FluidNode node) {
                for (Direction d : Direction.values()) {
                    String s = node.sideFluid(world, p, d);
                    if (!s.isEmpty()) {
                        g.fluid = s;
                        nf.put(p, s);
                        break;
                    }
                }
            }
            String own = nf.getOrDefault(p, "");
            for (Direction d : Direction.values()) {
                BlockPos n = p.offset(d);
                Direction back = d.getOpposite();
                if (world.getBlockEntity(p) instanceof FluidNode here && !here.sideConducts(world, p, d)) continue;
                if (!(world.getBlockEntity(n) instanceof FluidNode nn)) continue;
                if (!nn.sideConducts(world, n, back)) continue;
                String fp = own.isEmpty()
                        ? (world.getBlockEntity(p) instanceof FluidNode h ? h.sideFluid(world, p, d) : "")
                        : own;
                String fn = nf.getOrDefault(n, nn.sideFluid(world, n, back));
                if (!fp.isEmpty() && !fn.isEmpty() && !fp.equals(fn)) continue;
                String chosen = !fp.isEmpty() ? fp : fn;
                if (!g.fluid.isEmpty() && !chosen.isEmpty() && !chosen.equals(g.fluid)) continue;
                if (g.fluid.isEmpty() && !chosen.isEmpty()) g.fluid = chosen;
                if (seen.add(n)) {
                    nf.put(n, chosen);
                    q.add(n);
                }
            }
        }
        if (g.nodes.isEmpty()) return g;
        g.nodeFluids.putAll(nf);
        if (g.fluid.isEmpty()) return g;

        // 多源最大压力松弛
        Map<BlockPos, Double> best = new HashMap<>();
        PriorityQueue<NodeV> pq = new PriorityQueue<>((a, b) -> Double.compare(b.v, a.v));
        Set<BlockPos> counted = new HashSet<>();
        for (BlockPos p : g.nodes) {
            if (!(world.getBlockEntity(p) instanceof FluidNode node)) continue;
            double boost = 0.0;
            int amount = 0;
            for (Direction d : Direction.values()) {
                if (!g.fluid.equals(node.sideFluid(world, p, d))) continue;
                boost = Math.max(boost, node.sidePressure(world, p, d));
                amount = Math.max(amount, node.sideAmount(world, p, d));
            }
            if (boost > 0.0 && amount > 0) {
                double v = BASE_PRESSURE + boost;
                if (v > best.getOrDefault(p, 0.0)) {
                    best.put(p, v);
                    pq.add(new NodeV(p, v));
                }
            }
            if (amount > 0 && counted.add(p)) g.supplyMb += amount;
        }
        while (!pq.isEmpty()) {
            NodeV cur = pq.poll();
            if (cur.v < best.getOrDefault(cur.pos, 0.0) - 1e-4) continue;
            for (Direction d : Direction.values()) {
                BlockPos n = cur.pos.offset(d);
                if (!g.nodes.contains(n)) continue;
                double v = cur.v - PIPE_LOSS;
                if (v <= 0.0) continue;
                if (v > best.getOrDefault(n, 0.0) + 1e-4) {
                    best.put(n, v);
                    pq.add(new NodeV(n, v));
                }
            }
        }
        for (BlockPos p : g.nodes) {
            double v = best.getOrDefault(p, 0.0);
            g.pressures.put(p, v);
            g.peakPressure = Math.max(g.peakPressure, v);
        }
        return g;
    }
}

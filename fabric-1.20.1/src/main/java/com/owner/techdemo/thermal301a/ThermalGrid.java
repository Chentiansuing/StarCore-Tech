package com.owner.techdemo.thermal301a;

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
 * 1.3 Alpha Milestone 2 build 301a — 热工网络求解器（温度 °C / 热量 kJ）。
 *
 * <p>与 {@link com.owner.techdemo.fluid220b.FluidGrid} 同构，但传播的是温度场：
 * <ul>
 *   <li>按面连通，导热管/热闸阀两端都可导热，工艺设备按面暴露不同传导温度；</li>
 *   <li>多源最大温度松弛：电弧炉 1350°C、感应炉 1050°C、蓄热器自身温度，每格 -2.5°C；</li>
 *   <li>{@link Grid#inject} / {@link Grid#extract} 按温度梯度在真实蓄热节点间搬运热量，
 *       热源只放热不吸热，加工设备必须消耗真实 kJ 才能运转，杜绝永动机。</li>
 * </ul>
 */
public final class ThermalGrid {
    public static final int MAX_NODES = 256;
    private static final Map<World, Cache> CACHES = new WeakHashMap<>();

    private ThermalGrid() {}

    private static final class Cache {
        long tick = Long.MIN_VALUE;
        final Map<BlockPos, Grid> byNode = new HashMap<>();
    }

    /** 一次连通分量求解结果。 */
    public static final class Grid {
        public final Set<BlockPos> nodes = new HashSet<>();
        public final Map<BlockPos, Double> temperatures = new HashMap<>();
        public double peakTemp = Thermal301a.AMBIENT;
        public double heatKj = 0.0;
        public double consumedKj = 0.0;
        public double injectedKj = 0.0;

        public double temperatureAt(BlockPos p) { return temperatures.getOrDefault(p, Thermal301a.AMBIENT); }

        /** 从蓄热温度最高的节点抽取最多 kj 热量；返回实际抽出量。 */
        public double extract(World world, double kj) {
            if (kj <= 0.0) return 0.0;
            List<BlockPos> candidates = new ArrayList<>();
            for (BlockPos p : nodes) {
                if (!(world.getBlockEntity(p) instanceof ThermalNode node)) continue;
                if (node.thermalCapacity() > 0.0 && node.thermalTemp() > Thermal301a.AMBIENT + 1e-3) {
                    candidates.add(p);
                }
            }
            candidates.sort((a, b) -> {
                double ta = world.getBlockEntity(a) instanceof ThermalNode na ? na.thermalTemp() : 0.0;
                double tb = world.getBlockEntity(b) instanceof ThermalNode nb ? nb.thermalTemp() : 0.0;
                return Double.compare(tb, ta);
            });
            double left = kj;
            for (BlockPos p : candidates) {
                if (left <= 1e-6) break;
                ThermalNode node = (ThermalNode) world.getBlockEntity(p);
                double got = node.extractHeat(world, p, left);
                if (got > 0.0) {
                    left -= got;
                    consumedKj += got;
                    heatKj = Math.max(0.0, heatKj - got);
                }
            }
            return kj - left;
        }

        /** 向蓄热温度最低的节点注入最多 kj 热量；返回实际注入量。 */
        public double inject(World world, double kj) {
            if (kj <= 0.0) return 0.0;
            List<BlockPos> candidates = new ArrayList<>();
            for (BlockPos p : nodes) {
                if (!(world.getBlockEntity(p) instanceof ThermalNode node)) continue;
                if (node.thermalCapacity() > 0.0 && node.thermalTemp() < Thermal301a.MAX_TEMP - 1e-3) {
                    candidates.add(p);
                }
            }
            candidates.sort((a, b) -> {
                double ta = world.getBlockEntity(a) instanceof ThermalNode na ? na.thermalTemp() : 0.0;
                double tb = world.getBlockEntity(b) instanceof ThermalNode nb ? nb.thermalTemp() : 0.0;
                return Double.compare(ta, tb);
            });
            double left = kj;
            for (BlockPos p : candidates) {
                if (left <= 1e-6) break;
                ThermalNode node = (ThermalNode) world.getBlockEntity(p);
                double put = node.injectHeat(world, p, left);
                if (put > 0.0) {
                    left -= put;
                    injectedKj += put;
                    heatKj += put;
                }
            }
            return kj - left;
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

    private static boolean conducts(World world, BlockPos p, Direction toward) {
        if (world.getBlockEntity(p) instanceof ThermalNode node) {
            return node.thermalConducts(world, p, toward);
        }
        return Thermal301aBlocks.isThermal(world.getBlockState(p).getBlock());
    }

    private static double sideTemp(World world, BlockPos p, Direction toward) {
        return world.getBlockEntity(p) instanceof ThermalNode node
                ? node.sideTemperature(world, p, toward)
                : Thermal301a.AMBIENT;
    }

    private static final class NodeT {
        final BlockPos pos;
        final double t;
        NodeT(BlockPos pos, double t) { this.pos = pos; this.t = t; }
    }

    private static Grid solve(World world, BlockPos origin) {
        Grid g = new Grid();
        ArrayDeque<BlockPos> q = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        q.add(origin);
        seen.add(origin);

        while (!q.isEmpty() && g.nodes.size() < MAX_NODES) {
            BlockPos p = q.poll();
            Block b = world.getBlockState(p).getBlock();
            if (! Thermal301aBlocks.isThermal(b)) continue;
            g.nodes.add(p.toImmutable());
            for (Direction d : Direction.values()) {
                BlockPos n = p.offset(d);
                if (!conducts(world, p, d)) continue;
                if (!Thermal301aBlocks.isThermal(world.getBlockState(n).getBlock())) continue;
                if (!conducts(world, n, d.getOpposite())) continue;
                if (seen.add(n)) q.add(n);
            }
        }
        if (g.nodes.isEmpty()) return g;

        // 多源最大温度松弛
        Map<BlockPos, Double> best = new HashMap<>();
        PriorityQueue<NodeT> pq = new PriorityQueue<>((a, b) -> Double.compare(b.t, a.t));
        for (BlockPos p : g.nodes) {
            double src = Thermal301a.AMBIENT;
            for (Direction d : Direction.values()) {
                src = Math.max(src, sideTemp(world, p, d));
            }
            if (src > Thermal301a.AMBIENT + 1e-3) {
                double v = Math.min(Thermal301a.MAX_TEMP, src);
                if (v > best.getOrDefault(p, Thermal301a.AMBIENT)) {
                    best.put(p, v);
                    pq.add(new NodeT(p, v));
                }
            }
        }
        while (!pq.isEmpty()) {
            NodeT cur = pq.poll();
            if (cur.t < best.getOrDefault(cur.pos, Thermal301a.AMBIENT) - 1e-4) continue;
            for (Direction d : Direction.values()) {
                BlockPos n = cur.pos.offset(d);
                if (!g.nodes.contains(n)) continue;
                if (!conducts(world, cur.pos, d) || !conducts(world, n, d.getOpposite())) continue;
                double v = cur.t - Thermal301a.PIPE_LOSS;
                if (v <= Thermal301a.AMBIENT + 1e-4) continue;
                if (v > best.getOrDefault(n, Thermal301a.AMBIENT) + 1e-4) {
                    best.put(n, v);
                    pq.add(new NodeT(n, v));
                }
            }
        }
        for (BlockPos p : g.nodes) {
            double v = best.getOrDefault(p, Thermal301a.AMBIENT);
            g.temperatures.put(p, v);
            g.peakTemp = Math.max(g.peakTemp, v);
            if (world.getBlockEntity(p) instanceof ThermalNode node && node.thermalCapacity() > 0.0) {
                g.heatKj += node.thermalCapacity() * Math.max(0.0, node.thermalTemp() - Thermal301a.AMBIENT);
            }
        }
        return g;
    }
}

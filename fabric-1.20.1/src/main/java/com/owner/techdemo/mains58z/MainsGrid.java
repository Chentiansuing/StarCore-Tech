package com.owner.techdemo.mains58z;

import com.owner.techdemo.mains113a.Mains113aBlocks;
import com.owner.techdemo.mains58z.entity.BatteryBlockEntity;
import com.owner.techdemo.mains58z.entity.BreakerBlockEntity;
import com.owner.techdemo.mains58z.entity.DistBoxBlockEntity;
import com.owner.techdemo.mains58z.entity.GeneratorBlockEntity;
import com.owner.techdemo.mains58z.entity.HeaterBlockEntity;
import com.owner.techdemo.mains58z.entity.InverterBlockEntity;
import com.owner.techdemo.mains58z.entity.LampBlockEntity;
import com.owner.techdemo.mains58z.entity.MeterBlockEntity;
import com.owner.techdemo.mains58z.entity.PlugBlockEntity;
import com.owner.techdemo.mains58z.entity.SocketBlockEntity;
import com.owner.techdemo.mains58z.entity.StabilizerBlockEntity;
import com.owner.techdemo.mains58z.entity.TransformerBlockEntity;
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
 * 1.3 Alpha Milestone 1 (Interim Alpha 2) build 58z — 市电网络求解器（交流 220V 标称）。
 *
 * 与旧能量网（EnergyStorage）/绿石网独立：本系统是"电压-电流-功率"模型：
 *  - 发电 / 逆变 / 蓄电池 为电源（电动势 emf + 额定电流），插座 / 电灯 / 电暖器 / 蓄电池充电 为负载；
 *  - 多源最大电压松弛（Dijkstra 风格）：每过一格线损 0.1%，变压器 ×0.5 降压，稳压器 ≥180V 时拉回 220V；
 *  - 负载需求 > 供电能力 → 全网电压按 supply/demand 跌落（灯光变暗/加热器停机）；
 *  - 负载电流 > 断路器 16A 额定 → 最近断路器跳闸，回路断电，需右键复位；
 *  - 每 tick 求解一次并按方块坐标缓存（同一网络的多台设备共享一次 BFS）。
 */
public final class MainsGrid {
    public static final double NOMINAL_V = 220.0;
    public static final double BREAKER_RATING_A = 16.0;
    public static final int MAX_NODES = 256;
    /** 时间压缩：24000 tick = 24h → 1 tick = 3.6s = 0.001h（电表 kWh / 电池充放电按此累积） */
    public static final double HOURS_PER_TICK = 0.001;
    private static final double CABLE_DROP = 0.999;
    private static final double TRANSFORMER_RATIO = 0.5;
    private static final double EPS = 1e-4;

    private static final Map<World, Cache> CACHES = new WeakHashMap<>();

    private MainsGrid() {}

    private static final class Cache {
        long tick = Long.MIN_VALUE;
        final Map<BlockPos, Grid> byNode = new HashMap<>();
    }

    /** 一次网络求解的结果（同一连通分量的所有方块共享同一实例） */
    public static final class Grid {
        public final Set<BlockPos> nodes = new HashSet<>();
        public final Map<BlockPos, Double> voltages = new HashMap<>();
        /** 每节点电流：正 = 该电源输出，负 = 该负载吸取（A） */
        public final Map<BlockPos, Double> flows = new HashMap<>();
        public final List<BlockPos> breakers = new ArrayList<>();
        /** 113a 起：扩展保护器件（熔断器盒等，实现 MainsDevice#mainsProtectionRating） */
        public final List<BlockPos> protections = new ArrayList<>();
        public int sourceCount;
        public int loadCount;
        public int socketCount;
        public double supplyA;
        public double demandA;
        public double current;
        public double busVoltage;
        public double powerW;
        public boolean shorted;
        public BlockPos trippedBreaker;

        public double voltageAt(BlockPos p) { return voltages.getOrDefault(p, 0.0); }
        public double flowAt(BlockPos p) { return flows.getOrDefault(p, 0.0); }
        public boolean energized() { return current > 0.001 && busVoltage > 1.0; }
    }

    /** 取得该坐标所在市电网络的当前求解结果（每 tick 缓存）。 */
    public static Grid at(World world, BlockPos pos) {
        if (world == null || world.isClient || pos == null) return new Grid();
        Cache c = CACHES.computeIfAbsent(world, k -> new Cache());
        long t = world.getTime();
        if (c.tick != t) {
            c.tick = t;
            c.byNode.clear();
        }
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
        // ① 连通分量（遇到断开/跳闸的断路器视为断点）
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        queue.add(origin);
        seen.add(origin);
        while (!queue.isEmpty() && g.nodes.size() < MAX_NODES) {
            BlockPos p = queue.poll();
            Block b = world.getBlockState(p).getBlock();
            if (!MainsBlocks.isMains(b)) continue;
            if (b == MainsBlocks.BREAKER) {
                g.breakers.add(p.toImmutable());
                BlockEntity be = world.getBlockEntity(p);
                if (!(be instanceof BreakerBlockEntity br) || !br.isConducting()) continue;
            }
            // 113a：扩展开关器件（接触器断开 / 熔断器盒熔断）同样视为断路点
            if (world.getBlockEntity(p) instanceof MainsDevice md && !md.mainsConducts(world, p)) continue;
            g.nodes.add(p.toImmutable());
            for (Direction d : Direction.values()) {
                BlockPos n = p.offset(d);
                if (seen.add(n)) queue.add(n);
            }
        }
        if (g.nodes.isEmpty()) return g;

        // ② 识别电源 / 负载
        Map<BlockPos, Double> emf = new HashMap<>();
        Map<BlockPos, Double> caps = new HashMap<>();
        Map<BlockPos, Double> demands = new HashMap<>();
        List<BlockPos> primaries = new ArrayList<>();
        List<BlockPos> batteries = new ArrayList<>();
        boolean hasPrimary = false;

        for (BlockPos p : g.nodes) {
            BlockEntity be = world.getBlockEntity(p);
            if (be instanceof GeneratorBlockEntity gen) {
                if (gen.isRunning()) {
                    primaries.add(p);
                    emf.put(p, NOMINAL_V);
                    caps.put(p, 16.0);
                    g.sourceCount++;
                    hasPrimary = true;
                }
            } else if (be instanceof InverterBlockEntity inv) {
                double v = inv.computeOutput(world, p);
                if (v > 1.0) {
                    primaries.add(p);
                    emf.put(p, v);
                    caps.put(p, 5.0);
                    g.sourceCount++;
                    hasPrimary = true;
                }
            } else if (be instanceof BatteryBlockEntity) {
                batteries.add(p);
            } else if (be instanceof SocketBlockEntity s) {
                g.socketCount++;
                if (s.isSwitchedOn()) demands.put(p, 0.1);
            } else if (be instanceof PlugBlockEntity) {
                if (hasActiveSocketAdjacent(world, p)) demands.put(p, 2.0);
            } else if (be instanceof LampBlockEntity l) {
                if (l.isEnabled()) demands.put(p, 0.3);
            } else if (be instanceof HeaterBlockEntity h) {
                if (h.isEnabled()) demands.put(p, 8.0);
            } else if (be instanceof DistBoxBlockEntity) {
                demands.put(p, 0.05);
            } else if (be instanceof TransformerBlockEntity || be instanceof StabilizerBlockEntity) {
                demands.put(p, 0.05);
            } else if (be instanceof MainsDevice dev) {
                // 113a 扩展设备：负载 / 保护器件
                double d = dev.mainsDemand(world, p);
                if (d > 0.0) demands.put(p, d);
                if (dev.mainsProtectionRating() > 0.0) g.protections.add(p.toImmutable());
                // 220b：扩展电源（蒸汽轮机等）——电动势与额定电流
                double emfV = dev.mainsSourceEmf(world, p);
                if (emfV > 1.0) {
                    primaries.add(p);
                    emf.put(p, emfV);
                    caps.put(p, dev.mainsSourceAmps(world, p));
                    g.sourceCount++;
                    hasPrimary = true;
                }
            }
            // 电表：串联计量，自身不耗电；电线 / 断路器：无负载
        }

        // 蓄电池角色：有主电源 → 作为负载充电（未满）；无主电源 → 作为电源放电
        for (BlockPos bp : batteries) {
            if (!(world.getBlockEntity(bp) instanceof BatteryBlockEntity bat)) continue;
            if (!hasPrimary) {
                if (bat.getChargeWh() > 0.5) {
                    emf.put(bp, NOMINAL_V);
                    caps.put(bp, 8.0);
                    g.sourceCount++;
                }
            } else if (bat.getChargeWh() < BatteryBlockEntity.CAPACITY_WH - 0.5) {
                demands.put(bp, 5.0);
            }
        }

        double supply = 0.0, demand = 0.0;
        for (double c : caps.values()) supply += c;
        for (double d : demands.values()) demand += d;
        g.supplyA = supply;
        g.demandA = demand;
        g.loadCount = demands.size();

        if (supply <= 0.0) {
            for (BlockPos p : g.nodes) g.voltages.put(p, 0.0);
            return g;
        }

        // ③ 过流保护：断路器（16A 自动跳闸）与扩展保护器件（熔断器盒 25A 等）中，
        //    选额定最低且已被超过的那一个动作（113a：多级保护）
        double tripRating = Double.MAX_VALUE;
        BlockPos tripPos = null;
        boolean tripIsBreaker = false;
        if (demand > BREAKER_RATING_A + EPS) {
            for (BlockPos bp : g.breakers) {
                if (world.getBlockEntity(bp) instanceof BreakerBlockEntity br && br.isConducting()) {
                    tripRating = BREAKER_RATING_A;
                    tripPos = bp;
                    tripIsBreaker = true;
                    break;
                }
            }
        }
        for (BlockPos bp : g.protections) {
            if (!(world.getBlockEntity(bp) instanceof MainsDevice md)) continue;
            double r = md.mainsProtectionRating();
            if (r <= 0.0 || !md.mainsConducts(world, bp)) continue;
            if (demand > r + EPS && r < tripRating) {
                tripRating = r;
                tripPos = bp;
                tripIsBreaker = false;
            }
        }
        if (tripPos != null) {
            if (tripIsBreaker) {
                if (world.getBlockEntity(tripPos) instanceof BreakerBlockEntity br) br.trip();
            } else if (world.getBlockEntity(tripPos) instanceof MainsDevice md) {
                md.mainsTrip(world, tripPos);
            }
            g.shorted = true;
            g.trippedBreaker = tripPos;
            for (BlockPos p : g.nodes) g.voltages.put(p, 0.0);
            return g;
        }

        // ④ 电压分布：多源最大电压松弛
        Map<BlockPos, Double> best = new HashMap<>();
        PriorityQueue<NodeV> pq = new PriorityQueue<>((a, b) -> Double.compare(b.v, a.v));
        for (Map.Entry<BlockPos, Double> e : emf.entrySet()) {
            best.put(e.getKey(), e.getValue());
            pq.add(new NodeV(e.getKey(), e.getValue()));
        }
        while (!pq.isEmpty()) {
            NodeV cur = pq.poll();
            if (cur.v < best.getOrDefault(cur.pos, 0.0) - EPS) continue;
            for (Direction d : Direction.values()) {
                BlockPos n = cur.pos.offset(d);
                if (!g.nodes.contains(n)) continue;
                Block nb = world.getBlockState(n).getBlock();
                // 113a：按导线等级取每格线损 —— 高压输电线 0.02%/格，母线槽 0 损耗，其余 0.1%/格
                double stepLoss = CABLE_DROP;
                if (nb == Mains113aBlocks.HV_CABLE) stepLoss = 0.9998;
                else if (nb == Mains113aBlocks.BUSBAR) stepLoss = 1.0;
                double v = cur.v * stepLoss;
                if (nb == MainsBlocks.TRANSFORMER) v *= TRANSFORMER_RATIO;
                else if (nb == MainsBlocks.STABILIZER && v >= 180.0) v = NOMINAL_V;
                else if (nb == Mains113aBlocks.VARIAC && world.getBlockEntity(n) instanceof MainsDevice vd) {
                    // 自耦调压器：按抽头比例调压（100%..50%）
                    v *= vd.mainsVoltageRatio();
                }
                Double own = emf.get(n);
                if (own != null && own > v) v = own;
                if (v > best.getOrDefault(n, 0.0) + EPS) {
                    best.put(n, v);
                    pq.add(new NodeV(n, v));
                }
            }
        }

        // ⑤ 容量不足 → 全网电压跌落
        double maxV = 0.0;
        for (double v : best.values()) maxV = Math.max(maxV, v);
        double sag = demand > supply ? supply / demand : 1.0;
        g.busVoltage = maxV * sag;
        g.current = Math.min(demand, supply);
        g.powerW = g.busVoltage * g.current;
        for (BlockPos p : g.nodes) g.voltages.put(p, best.getOrDefault(p, 0.0) * sag);

        // ⑥ 电流分配：主电源按容量优先承担，蓄电池只补缺口；负载按需求吸取
        double remaining = g.current;
        for (BlockPos p : primaries) {
            double share = Math.min(caps.getOrDefault(p, 0.0), remaining);
            if (share > 0) g.flows.put(p, share);
            remaining -= share;
        }
        for (BlockPos p : batteries) {
            Double cap = caps.get(p);
            if (cap != null) {
                double share = Math.min(cap, Math.max(0.0, remaining));
                if (share > 0) g.flows.put(p, share);
                remaining -= share;
            }
        }
        for (Map.Entry<BlockPos, Double> e : demands.entrySet()) g.flows.put(e.getKey(), -e.getValue());
        return g;
    }

    private static boolean hasActiveSocketAdjacent(World world, BlockPos pos) {
        for (Direction d : Direction.values()) {
            BlockPos n = pos.offset(d);
            if (world.getBlockState(n).getBlock() != MainsBlocks.SOCKET) continue;
            if (world.getBlockEntity(n) instanceof SocketBlockEntity s && s.isSwitchedOn()) return true;
        }
        return false;
    }
}

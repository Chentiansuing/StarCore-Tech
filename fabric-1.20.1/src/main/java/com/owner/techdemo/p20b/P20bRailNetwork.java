package com.owner.techdemo.p20b;

import com.owner.techdemo.p20proto.P20Blocks;
import com.owner.techdemo.p20proto.entity.P20WorkBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 2.0 原型 2 — 真实轨道图、道岔分支、信号闭塞与 Dijkstra 寻路。
 * 节点为 p20_rail_track / p20_rail_switch，边为水平相邻且高差 ≤1 的轨道。
 */
public final class P20bRailNetwork {

    private static final Direction[] HORIZONTAL = {
            Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST
    };

    public static boolean isTrack(World w, BlockPos p) {
        var b = w.getBlockState(p).getBlock();
        return b == P20Blocks.RAIL_TRACK || b == P20Blocks.RAIL_SWITCH;
    }

    /** 检查从轨道 p 出发沿 dir 是否允许通行（相邻信号必须为绿灯 signal==2）。 */
    public static boolean canPass(World w, BlockPos p, Direction dir) {
        BlockPos next = p.offset(dir);
        if (Math.abs(next.getY() - p.getY()) > 1) return false;
        if (!isTrack(w, next)) return false;
        // 检查 next 及 next+dir 上方或侧面是否存在禁止通行的信号机
        for (BlockPos s : new BlockPos[]{next.up(), next.north(), next.south(), next.east(), next.west()}) {
            if (w.getBlockState(s).getBlock() == P20Blocks.RAIL_SIGNAL
                    && w.getBlockEntity(s) instanceof P20WorkBlockEntity be
                    && be.signal != 2) return false;
        }
        return true;
    }

    /** 道岔分支选择：signal 0 优先直行，signal 1 优先侧线，signal>=2 轮流。 */
    public static Direction chooseSwitch(World w, BlockPos p, Direction in, int tick) {
        List<Direction> outs = new ArrayList<>();
        for (Direction d : HORIZONTAL) {
            if (d.getOpposite() == in) continue;
            if (canPass(w, p, d)) outs.add(d);
        }
        if (outs.isEmpty()) return in;
        if (w.getBlockState(p).getBlock() == P20Blocks.RAIL_SWITCH
                && w.getBlockEntity(p) instanceof P20WorkBlockEntity be) {
            int sig = be.signal;
            if (sig == 0) {
                for (Direction d : outs) if (d == in) return d; // 直行
                return outs.get(0);
            }
            if (sig == 1) {
                for (Direction d : outs) if (d != in) return d; // 侧线
                return outs.get(0);
            }
            return outs.get(Math.floorMod(tick / 40 + sig, outs.size()));
        }
        for (Direction d : outs) if (d == in) return d;
        return outs.get(0);
    }

    /** 从当前轨道与进入方向求下一方向；无路返回 null。 */
    public static Direction nextDirection(World w, BlockPos rail, Direction in, int tick) {
        if (!isTrack(w, rail)) return null;
        Direction d = chooseSwitch(w, rail, in, tick);
        return canPass(w, rail, d) ? d : null;
    }

    /** 扫描中心附近轨道网络统计。 */
    public static Map<String, Integer> survey(World w, BlockPos center, int radius) {
        int tracks = 0, switches = 0, signals = 0, green = 0, junctions = 0;
        for (int x = -radius; x <= radius; x++)
            for (int y = -2; y <= 3; y++)
                for (int z = -radius; z <= radius; z++) {
                    BlockPos p = center.add(x, y, z);
                    var block = w.getBlockState(p).getBlock();
                    if (block == P20Blocks.RAIL_TRACK || block == P20Blocks.RAIL_SWITCH) {
                        tracks++;
                        int deg = 0;
                        for (Direction d : HORIZONTAL) if (isTrack(w, p.offset(d))) deg++;
                        if (deg >= 3) junctions++;
                        if (block == P20Blocks.RAIL_SWITCH) switches++;
                    } else if (block == P20Blocks.RAIL_SIGNAL) {
                        signals++;
                        if (w.getBlockEntity(p) instanceof P20WorkBlockEntity be && be.signal == 2) green++;
                    }
                }
        Map<String, Integer> m = new HashMap<>();
        m.put("tracks", tracks);
        m.put("switches", switches);
        m.put("signals", signals);
        m.put("green", green);
        m.put("junctions", junctions);
        return m;
    }

    /** BFS 最短路径，返回从 from（含）到 to（含）的轨道节点序列；不可达返回空表。 */
    public static List<BlockPos> route(World w, BlockPos from, BlockPos to, int radius) {
        BlockPos origin = findNearestTrack(w, from, radius);
        BlockPos target = findNearestTrack(w, to, radius);
        if (origin == null || target == null || origin.equals(target)) return List.of();
        Map<BlockPos, BlockPos> parent = new HashMap<>();
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> q = new ArrayDeque<>();
        visited.add(origin);
        q.add(origin);
        boolean found = false;
        while (!q.isEmpty()) {
            BlockPos cur = q.poll();
            if (cur.equals(target)) { found = true; break; }
            for (Direction d : HORIZONTAL) {
                BlockPos nxt = cur.offset(d);
                if (Math.abs(nxt.getY() - cur.getY()) > 1) continue;
                if (!isTrack(w, nxt) || visited.contains(nxt)) continue;
                if (!canPass(w, cur, d)) continue;
                visited.add(nxt);
                parent.put(nxt, cur);
                q.add(nxt);
            }
        }
        if (!found) return List.of();
        List<BlockPos> path = new ArrayList<>();
        for (BlockPos p = target; p != null; p = parent.get(p)) path.add(p);
        java.util.Collections.reverse(path);
        return path;
    }

    public static BlockPos findNearestTrack(World w, BlockPos center, int radius) {
        BlockPos best = null;
        int bestD = Integer.MAX_VALUE;
        for (int x = -radius; x <= radius; x++)
            for (int y = -2; y <= 3; y++)
                for (int z = -radius; z <= radius; z++) {
                    BlockPos p = center.add(x, y, z);
                    if (isTrack(w, p)) {
                        int d = p.getManhattanDistance(center);
                        if (d < bestD) { bestD = d; best = p; }
                    }
                }
        return best;
    }

    public static String[] report(World w, BlockPos center) {
        Map<String, Integer> s = survey(w, center, 20);
        return new String[]{
                "§b=== 2.0 原型 2 · 轨道网络图 ===",
                "§f半径 20 格：轨道 §a" + s.get("tracks") + " 段 §7| 道岔 §e" + s.get("switches")
                        + " §7| 交汇点 §e" + s.get("junctions"),
                "§f信号机 §a" + s.get("signals") + " 台（绿灯通行 §a" + s.get("green") + " §7/ 红灯停车 §c"
                        + (s.get("signals") - s.get("green")) + "）",
                "§7规则：信号 signal=2 绿灯放行；道岔 signal=0 直行 / 1 侧线 / ≥2 自动轮转"
        };
    }

    private P20bRailNetwork() {}
}

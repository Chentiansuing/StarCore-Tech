package com.owner.techdemo.p30struct;

import com.owner.techdemo.p30struct.entity.P30WorkBlockEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * 2.0 原型 3 — 世界结构受力网络：自顶向下传递恒载/活载，逐构件验算
 * 弯曲、剪切、挠度、轴压、欧拉屈曲与地基承载力，并在严重超载时触发真实坍塌。
 */
public final class StructNetwork {

    public record Result(BlockPos pos, int kind, double loadN, double sigmaPa,
                         double deflectionM, double safetyFactor, double bucklingN,
                         double footingKpa, int stressLevel, String note) {
        public String line() {
            P30Blocks.Spec s = P30Blocks.SPECS[kind];
            return String.format(Locale.ROOT,
                    "§b[%s] §f%s §7| 轴力/总载 §a%.1f kN §7| σ §a%.1f MPa §7| δ §a%.2f mm §7| SF §a%.2f §7| %s",
                    s.label(), s.mat().label, loadN / 1000.0, sigmaPa / 1e6,
                    deflectionM * 1000.0, safetyFactor, note);
        }
    }

    private static long lastAnalyzeTick = -1000;
    private static long lastCollapseTick = -1000;
    private static BlockPos lastCenter = BlockPos.ORIGIN;
    private static Map<BlockPos, Result> cache = Map.of();

    /** 节流分析：每 40 tick 至多一次，且中心移动超过 4 格重算。 */
    public static Map<BlockPos, Result> analyzeArea(World world, BlockPos center, int radius) {
        long tick = world.getTime();
        if (tick - lastAnalyzeTick < 40 && center.getManhattanDistance(lastCenter) <= 4) return cache;
        lastAnalyzeTick = tick;
        lastCenter = center.toImmutable();
        cache = analyze(world, center, radius);
        return cache;
    }

    public static Map<BlockPos, Result> analyze(World world, BlockPos center, int radius) {
        TreeMap<BlockPos, Integer> members = new TreeMap<>(Comparator.comparingInt(BlockPos::getY).reversed()
                .thenComparingInt(BlockPos::getX).thenComparingInt(BlockPos::getZ));
        for (int x = -radius; x <= radius; x++)
            for (int y = -2; y <= 10; y++)
                for (int z = -radius; z <= radius; z++) {
                    BlockPos p = center.add(x, y, z);
                    if (P30Blocks.isP30(world.getBlockState(p).getBlock())) members.put(p, P30Blocks.kindOf(world.getBlockState(p).getBlock()));
                }
        Map<BlockPos, Double> verticalDead = new HashMap<>();
        Map<BlockPos, Double> verticalLive = new HashMap<>();
        Map<BlockPos, Result> out = new HashMap<>();
        // 自顶向下传力
        for (Map.Entry<BlockPos, Integer> entry : members.entrySet()) {
            BlockPos p = entry.getKey();
            int kind = entry.getValue();
            P30Blocks.Spec spec = P30Blocks.SPECS[kind];
            var mat = spec.mat();
            var sec = spec.section();

            double selfDead = sec.weightPerM(mat.rho); // 1 格 = 1 m
            double fromAboveDead = verticalDead.getOrDefault(p, 0.0);
            double fromAboveLive = verticalLive.getOrDefault(p, 0.0);
            double extra = 0.0;
            if (world.getBlockEntity(p) instanceof P30WorkBlockEntity be) extra = be.extraLoadKn * 1000.0;
            double live = 2000.0 + fromAboveLive + extra; // 施工/设备活载 2 kN
            double dead = selfDead + fromAboveDead;
            double Nuls = StructMechanics.ultimateLoad(dead, live);
            double Nsls = StructMechanics.serviceLoad(dead, live);

            double sigma = 0, delta = 0, pcr = 0, footingKpa = 0, sf = 99;
            String note = "正常";
            var role = spec.role();
            if (role == P30Blocks.Role.BEAM || role == P30Blocks.Role.SLAB) {
                int span = horizontalSpan(world, p, kind, radius);
                double q = Nuls / Math.max(1, span);
                var r = StructMechanics.simpleBeamUdl(q, span, mat, sec, 1.0);
                sigma = r.sigmaPa(); delta = r.deflectionM(); sf = r.safetyFactor();
                double defLimit = span / StructMechanics.DEFLECTION_LIMIT;
                if (delta > defLimit) sf = Math.min(sf, defLimit / Math.max(1e-9, delta));
                note = String.format(Locale.ROOT, "跨 %.0f m M=%.1f kN·m 挠跨 1/%.0f",
                        (double) span, r.momentNm() / 1000.0, r.spanRatio());
            } else if (role == P30Blocks.Role.COLUMN || role == P30Blocks.Role.WALL) {
                int height = verticalRun(world, p, kind);
                sigma = Nuls / Math.max(1e-9, sec.A());
                pcr = StructMechanics.eulerBucklingN(mat.E, Math.min(sec.Ix(), sec.Iy()), 1.0, height);
                double sfBuck = StructMechanics.bucklingSafety(pcr, Nuls);
                sf = Math.min(mat.allowable() / Math.max(1.0, sigma), sfBuck);
                note = String.format(Locale.ROOT, "高 %.0f m Pcr=%.0f kN λ=%.1f",
                        (double) height, pcr / 1000.0, StructMechanics.slenderness(1.0, height, sec));
            } else if (role == P30Blocks.Role.FOUNDATION) {
                double area = 1.6 * 1.6;
                footingKpa = Nsls / area / 1000.0;
                sigma = footingKpa * 1000.0;
                double settle = StructMechanics.settlementM(sigma, 1.6, 30e6, 0.30) * 1000.0;
                sf = 200.0 / Math.max(1.0, footingKpa); // 地基承载力特征值 200 kPa
                note = String.format(Locale.ROOT, "基底 %.1f kPa 沉降 %.2f mm", footingKpa, settle);
            } else {
                sigma = Nuls / Math.max(1e-9, sec.A());
                if (role == P30Blocks.Role.BRACE || role == P30Blocks.Role.TIE) {
                    pcr = StructMechanics.eulerBucklingN(mat.E, sec.Ix(), 1.0, 1.0);
                    sf = Math.min(mat.allowable() / Math.max(1.0, sigma),
                            StructMechanics.bucklingSafety(pcr, Nuls));
                } else sf = mat.allowable() / Math.max(1.0, sigma);
                note = String.format(Locale.ROOT, "ε=%.0f με", StructMechanics.microStrain(sigma, mat.E));
            }
            int level = sf >= 1.5 ? 0 : sf >= 1.0 ? 1 : 2;
            out.put(p, new Result(p, kind, Nuls, sigma, delta, sf, pcr, footingKpa, level, note));

            // 竖向传力到正下方构件（若无则传至地面基础）
            BlockPos down = p.down();
            if (members.containsKey(down)) {
                verticalDead.merge(down, dead, Double::sum);
                verticalLive.merge(down, live, Double::sum);
            } else if (!world.getBlockState(down).isAir()) {
                // 直接落在地面/基础上，荷载消散
            }
        }
        return out;
    }

    private static int horizontalSpan(World world, BlockPos p, int kind, int radius) {
        int best = 1;
        for (int[] d : new int[][]{{1, 0}, {0, 1}}) {
            int n = 1;
            for (int sgn : new int[]{-1, 1}) {
                for (int i = 1; i <= 6 && i <= radius; i++) {
                    BlockPos q = p.add(d[0] * i * sgn, 0, d[1] * i * sgn);
                    if (P30Blocks.kindOf(world.getBlockState(q).getBlock()) != kind) break;
                    n++;
                }
            }
            best = Math.max(best, Math.min(6, n));
        }
        return best;
    }

    private static int verticalRun(World world, BlockPos p, int kind) {
        int h = 1;
        for (int i = 1; i <= 8; i++) {
            if (P30Blocks.kindOf(world.getBlockState(p.down(i)).getBlock()) != kind) break;
            h++;
        }
        return h;
    }

    /** 严重超载（SF < 0.70）时每 20 tick 破坏一块最危险构件，形成真实连锁坍塌。 */
    public static void collapseOverloaded(ServerWorld world, BlockPos center, int radius) {
        if (world.getTime() - lastCollapseTick < 20) return;
        lastCollapseTick = world.getTime();
        Map<BlockPos, Result> res = analyzeArea(world, center, radius);
        Result worst = null;
        for (Result r : res.values())
            if (r.safetyFactor() < 0.70 && (worst == null || r.safetyFactor() < worst.safetyFactor())) worst = r;
        if (worst == null) return;
        world.breakBlock(worst.pos(), true);
        for (var player : world.getPlayers())
            if (player.getBlockPos().getSquaredDistance(worst.pos()) < 400)
                player.sendMessage(Text.literal("§c[结构破坏] " + P30Blocks.SPECS[worst.kind()].label()
                        + " @ " + worst.pos().toShortString()
                        + " SF=" + String.format(Locale.ROOT, "%.2f", worst.safetyFactor()) + " 已超载坍塌"), false);
    }

    public static String[] report(World world, BlockPos center, int radius) {
        Map<BlockPos, Result> res = analyze(world, center, radius);
        if (res.isEmpty()) return new String[]{"§7半径 " + radius + " 格内没有结构构件。放置钢梁/柱/楼板/基础后自动形成受力体系。"};
        Result worst = null;
        double totalMass = 0;
        int danger = 0, warning = 0;
        for (Result r : res.values()) {
            P30Blocks.Spec s = P30Blocks.SPECS[r.kind()];
            totalMass += s.section().A() * s.mat().rho;
            if (r.stressLevel() >= 2) danger++;
            else if (r.stressLevel() == 1) warning++;
            if (worst == null || r.safetyFactor() < worst.safetyFactor()) worst = r;
        }
        return new String[]{
                "§b=== 2.0 原型 3 · 结构受力分析（半径 " + radius + " 格） ===",
                "§f构件 §a" + res.size() + " 件 §7| 总质量 §a" + String.format(Locale.ROOT, "%.2f t", totalMass / 1000.0)
                        + " §7| 最低安全系数 §a" + String.format(Locale.ROOT, "%.2f", worst.safetyFactor()),
                "§f警戒 §e" + warning + " 件 §7| 超限 §c" + danger + " 件（SF<0.70 自动坍塌）",
                "§f最危险构件 §e" + worst.pos().toShortString() + " §7| " + worst.line()
        };
    }

    private StructNetwork() {}
}

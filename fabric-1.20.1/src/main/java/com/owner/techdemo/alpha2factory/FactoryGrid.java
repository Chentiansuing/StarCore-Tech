package com.owner.techdemo.alpha2factory;

import com.owner.techdemo.econ177a.EconLedger;
import com.owner.techdemo.fluid220b.Fluid220bBlocks;
import com.owner.techdemo.fluid220b.FluidGrid;
import com.owner.techdemo.mains58z.MainsDevice;
import com.owner.techdemo.mains58z.MainsGrid;
import com.owner.techdemo.thermal301a.Thermal301aBlocks;
import com.owner.techdemo.thermal301a.ThermalGrid;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 1.3 Alpha 2 — 工厂域求解器：沿工厂总线按面 BFS 建域，并采样市电/流体/热工/经济四网。
 *
 * <p>物理网络仍由各自的 MainsGrid / FluidGrid / ThermalGrid 独立求解，
 * 本求解器只负责「跨域观测 + 行情驱动的配额决策 + 安全联锁」，
 * 通过优先继电器与安全联锁器反向影响真实物理网络。
 */
public final class FactoryGrid {

    /** 一次工厂域的观测与调度结果。 */
    public static final class Domain {
        public final World world;
        public final Set<BlockPos> nodes = new HashSet<>();
        public final List<BlockPos> dispatchers = new ArrayList<>();
        public final List<BlockPos> relays = new ArrayList<>();
        public final List<BlockPos> stocks = new ArrayList<>();
        public final List<BlockPos> orders = new ArrayList<>();
        public final List<BlockPos> payrolls = new ArrayList<>();
        public final List<BlockPos> safeties = new ArrayList<>();
        public final List<BlockPos> telemetries = new ArrayList<>();

        public MainsGrid.Grid mains;
        public FluidGrid.Grid fluid;
        public ThermalGrid.Grid thermal;
        public EconLedger ledger;

        public String priorityItem = "";
        public double priorityRatio = 1.0;
        public double mainsHealth = 0.0;
        public double thermalHealth = 1.0;
        public double fluidHealth = 1.0;
        public boolean interlocked = false;
        public String reason = "待机";
        public int quotaLevel = 0;

        private Domain(World world) { this.world = world; }
    }

    /** 从任意工厂节点出发构建完整工厂域并采样四网。 */
    public static Domain at(World world, BlockPos origin) {
        Domain d = new Domain(world);
        if (world == null || origin == null || world.isClient) return d;

        Deque<BlockPos> queue = new ArrayDeque<>();
        queue.add(origin.toImmutable());
        d.nodes.add(origin.toImmutable());
        while (!queue.isEmpty() && d.nodes.size() < Alpha2Factory.MAX_DOMAIN_NODES) {
            BlockPos p = queue.poll();
            classify(d, p);
            for (Direction dir : Direction.values()) {
                BlockPos n = p.offset(dir);
                if (d.nodes.contains(n)) continue;
                if (!Alpha2FactoryBlocks.isFactory(world.getBlockState(n).getBlock())) continue;
                BlockPos key = n.toImmutable();
                d.nodes.add(key);
                queue.add(key);
            }
        }
        sampleNetworks(d);
        decide(d);
        return d;
    }

    private static void classify(Domain d, BlockPos p) {
        if (!(d.world.getBlockEntity(p) instanceof FactoryNode node)) return;
        if (!node.factoryEnabled()) return;
        switch (node.factoryRole()) {
            case "dispatcher" -> d.dispatchers.add(p);
            case "relay" -> d.relays.add(p);
            case "stock" -> d.stocks.add(p);
            case "order" -> d.orders.add(p);
            case "payroll" -> d.payrolls.add(p);
            case "safety" -> d.safeties.add(p);
            case "telemetry" -> d.telemetries.add(p);
            default -> {}
        }
    }

    /** 在工厂域节点及其 6 邻中寻找各物理网络的接入点，取峰值最大的子网络。 */
    private static void sampleNetworks(Domain d) {
        BlockPos mainsAt = null, fluidAt = null, thermalAt = null;
        for (BlockPos p : d.nodes) {
            if (mainsAt == null && d.world.getBlockEntity(p) instanceof MainsDevice) mainsAt = p;
            for (Direction dir : Direction.values()) {
                BlockPos n = p.offset(dir);
                if (d.world.getBlockEntity(n) instanceof MainsDevice && mainsAt == null) mainsAt = n;
                if (Alpha2FactoryBlocks.isFactory(d.world.getBlockState(n).getBlock())) continue;
                if (fluidAt == null && (Fluid220bBlocks.isFluid(d.world.getBlockState(n).getBlock())
                        || d.world.getBlockEntity(n) instanceof com.owner.techdemo.fluid220b.FluidNode)) fluidAt = n;
                if (thermalAt == null && (Thermal301aBlocks.isThermal(d.world.getBlockState(n).getBlock())
                        || d.world.getBlockEntity(n) instanceof com.owner.techdemo.thermal301a.ThermalNode)) thermalAt = n;
            }
        }
        if (mainsAt != null) d.mains = MainsGrid.at(d.world, mainsAt);
        if (fluidAt != null) d.fluid = FluidGrid.at(d.world, fluidAt);
        if (thermalAt != null) d.thermal = ThermalGrid.at(d.world, thermalAt);
        if (d.world instanceof ServerWorld sw) d.ledger = EconLedger.get(sw);
    }

    /** 行情驱动配额 + 安全联锁决策。 */
    private static void decide(Domain d) {
        if (d.ledger != null) {
            double best = Double.NEGATIVE_INFINITY;
            for (EconLedger.MarketEntry e : d.ledger.entries()) {
                double ratio = e.price / Math.max(1.0, e.base);
                if (ratio > best) { best = ratio; d.priorityItem = e.id; d.priorityRatio = ratio; }
            }
        }

        if (d.mains != null) {
            d.mainsHealth = d.mains.energized()
                    ? Alpha2Factory.clamp(Math.min(d.mains.busVoltage / 220.0, d.mains.supplyA / Math.max(0.001, d.mains.demandA)), 0.0, 1.0)
                    : 0.0;
        }
        if (d.thermal != null) {
            d.thermalHealth = Alpha2Factory.clamp(1.0 - Math.max(0.0, d.thermal.peakTemp - 1200.0) / 400.0, 0.2, 1.0);
        }
        if (d.fluid != null) {
            d.fluidHealth = Alpha2Factory.clamp(1.0 - Math.max(0.0, d.fluid.peakPressure - 250.0) / 200.0, 0.2, 1.0);
        }

        String trip = null;
        if (d.mains != null && (d.mains.shorted || d.mains.trippedBreaker != null)) trip = "市电保护跳闸";
        else if (d.mains != null && d.mains.energized() && d.mains.busVoltage < Alpha2Factory.MIN_BUS_VOLTAGE) trip = "市电欠压";
        else if (d.thermal != null && d.thermal.peakTemp > Alpha2Factory.SAFE_TEMP_C) trip = "热网超温";
        else if (d.fluid != null && d.fluid.peakPressure > Alpha2Factory.SAFE_PRESSURE_KPA) trip = "流体超压";
        else if (d.mains == null || !d.mains.energized()) trip = "市电未接通";

        d.interlocked = trip != null;
        if (trip != null) {
            d.reason = "联锁保护：" + trip;
            d.quotaLevel = 0;
        } else {
            double marketBoost = Alpha2Factory.clamp(0.6 + 0.4 * d.priorityRatio, 0.6, 1.0);
            double safety = d.thermalHealth * d.fluidHealth;
            d.quotaLevel = (int) Math.round(15.0 * d.mainsHealth * safety * marketBoost);
            d.reason = "行情优先 " + Alpha2Factory.display(d.priorityItem)
                    + " ×" + String.format("%.2f", d.priorityRatio);
        }
    }

    /** 统计工厂域内正在运转的 301a / 220b 产线数量（用于工资结算）。 */
    public static int activeMachines(Domain d) {
        int n = 0;
        Set<BlockPos> seen = new HashSet<>();
        for (BlockPos p : d.nodes) {
            for (Direction dir : Direction.values()) {
                BlockPos q = p.offset(dir);
                if (!seen.add(q)) continue;
                if (d.world.getBlockEntity(q) instanceof com.owner.techdemo.thermal301a.entity.ThermalMachineBlockEntity tm
                        && tm.isActive()) n++;
                else if (d.world.getBlockEntity(q) instanceof com.owner.techdemo.fluid220b.entity.FluidMachineBlockEntity fm
                        && fm.isActive()) n++;
            }
        }
        return n;
    }

    public static String describe(Domain d) {
        StringBuilder sb = new StringBuilder();
        sb.append("§b=== Alpha 2 四网联调 ===\n");
        sb.append("§7工厂节点 §f").append(d.nodes.size()).append(" §7· 配额 §f").append(d.quotaLevel).append(" / 15\n");
        sb.append("§7状态 §f").append(d.interlocked ? "§c" : "§a").append(d.reason).append("\n");
        if (d.mains != null) {
            sb.append("§7市电 §f").append(Alpha2Factory.fmt(d.mains.busVoltage)).append(" V · ")
                    .append(Alpha2Factory.fmt(d.mains.current)).append(" A · ")
                    .append(Alpha2Factory.fmt(d.mains.powerW)).append(" W\n");
        } else sb.append("§7市电 §8未接入\n");
        if (d.fluid != null) {
            sb.append("§7流体 §f").append(Alpha2Factory.display(d.fluid.fluid)).append(" · 峰值 §f")
                    .append(Alpha2Factory.fmt(d.fluid.peakPressure)).append(" kPa\n");
        } else sb.append("§7流体 §8未接入\n");
        if (d.thermal != null) {
            sb.append("§7热网 §f").append(Alpha2Factory.fmt(d.thermal.peakTemp)).append(" °C · 蓄热 §f")
                    .append(Alpha2Factory.fmt(d.thermal.heatKj)).append(" kJ\n");
        } else sb.append("§7热网 §8未接入\n");
        if (d.ledger != null) {
            sb.append("§7国库 §f").append(d.ledger.treasury()).append(" §7· 热门商品 §f")
                    .append(Alpha2Factory.display(d.priorityItem)).append(" ×")
                    .append(String.format("%.2f", d.priorityRatio));
        }
        return sb.toString();
    }

    private FactoryGrid() {}
}

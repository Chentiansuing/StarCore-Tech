package com.owner.techdemo.a6semiconductor.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a6semiconductor.A6BlockEntities;
import com.owner.techdemo.a6semiconductor.A6Items;
import com.owner.techdemo.a6semiconductor.A6Semiconductor;
import com.owner.techdemo.thermal301a.Thermal301a;
import com.owner.techdemo.thermal301a.ThermalGrid;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 6 — 四类晶圆工序机（等离子刻蚀 / 薄膜沉积 / 热处理退火 / 化学机械抛光）。
 *
 * <p>工序严格按 stage 接力：曝光(0) → 刻蚀(1) → 沉积(2) → 退火(3) → CMP(4) → 测试分选。
 * 每道工序真实消耗市电、工艺气体或超纯水；退火须从邻接热网获得 ≥650 °C 的真实热量。
 */
public final class FabProcessBlockEntity extends A6MachineBlockEntity {

    public static final int ETCH = 0;
    public static final int DEPOSIT = 1;
    public static final int ANNEAL = 2;
    public static final int CMP = 3;

    public static final String[] NAMES = { "等离子刻蚀机", "薄膜沉积台", "晶圆热处理炉", "化学机械抛光台" };
    private static final double[] KW = { 2.2, 2.8, 3.5, 1.6 };
    private static final int[] BASE_TICKS = { 20, 24, 30, 16 };
    private static final int[] FLUID_MB = { 32, 24, 0, 96 };

    public final int kind;
    public int wafersProcessed = 0;

    public FabProcessBlockEntity(BlockPos pos, BlockState state, int kind) {
        super(A6BlockEntities.PROCESS, pos, state, 2);
        this.kind = (int) Units.clamp(kind, 0, 3);
    }

    @Override protected double ratedKw() { return enabled ? KW[kind] : 0.0; }

    /** 按制程节点复杂度缩放工序耗时。 */
    public int ticksFor(int nodeNm) {
        return Math.max(1, (int) Math.round(BASE_TICKS[kind] * (1.0 + (28.0 - nodeNm) / 18.0)));
    }

    /** 退火所需热网最低温度 (°C)。 */
    public static final double ANNEAL_MIN_C = 650.0;

    public static void tick(World world, BlockPos pos, BlockState state, FabProcessBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        if (!be.gridReady()) { be.lastPowerKw = 0.0; return; }
        ItemStack in = be.getStack(0);
        if (!in.isOf(A6Items.PROCESSED_WAFER) || A6Semiconductor.stageOf(in) != be.kind) {
            be.lastPowerKw = 0.0;
            be.progress = 0;
            return;
        }
        int node = A6Semiconductor.nodeOf(in);
        if (node <= 0 || A6Semiconductor.nodeIndex(node) < 0) { be.lastPowerKw = 0.0; return; }
        int iso = cleanroomIso(sw, pos);
        if (iso > LithographyBlockEntity.minIso(node) + 1) { be.lastPowerKw = 0.0; be.progress = 0; return; }

        if (be.kind == ANNEAL) {
            double temp = thermalTempAt(sw, pos);
            if (temp < ANNEAL_MIN_C) { be.lastPowerKw = 0.0; be.progress = 0; return; }
        }
        int ticks = be.ticksFor(node);
        if (FLUID_MB[be.kind] > 0) {
            int need = Math.max(1, (int) Math.ceil((double) FLUID_MB[be.kind] / ticks));
            String fluid = be.kind == CMP ? A6Semiconductor.FLUID_UPW : A6Semiconductor.FLUID_PROCESS_GAS;
            if (consumeFluid(sw, pos, fluid, need) < need) { be.lastPowerKw = 0.0; return; }
        }
        be.lastPowerKw = KW[be.kind];
        be.progress++;
        be.workTicks++;
        if (be.progress >= ticks) {
            be.progress = 0;
            be.getStack(0).decrement(1);
            double dose = A6Semiconductor.doseOf(in);
            ItemStack next = A6Semiconductor.stamp(new ItemStack(A6Items.PROCESSED_WAFER, 1),
                    node, be.kind + 1, dose);
            if (be.kind == ANNEAL) {
                // 热处理向热网注入 12 kJ 排热（能量守恒）
                dumpHeat(sw, pos, 12.0);
            }
            if (!be.pushOutput(next)) {
                ItemStack out = be.getStack(1);
                if (out.isEmpty()) be.setStack(1, next);
                else out.increment(1);
            }
            be.wafersProcessed++;
            be.markDirty();
        } else if (be.workTicks % 40 == 0) {
            be.markDirty();
        }
    }

    private static double thermalTempAt(ServerWorld sw, BlockPos pos) {
        double best = Thermal301a.AMBIENT;
        for (Direction d : Direction.values()) {
            BlockPos np = pos.offset(d);
            if (com.owner.techdemo.thermal301a.Thermal301aBlocks.isThermal(sw.getBlockState(np).getBlock())) {
                best = Math.max(best, ThermalGrid.at(sw, np).peakTemp);
            }
        }
        return best;
    }

    public String statusLine() {
        ItemStack in = getStack(0);
        int node = A6Semiconductor.nodeOf(in);
        int ticks = ticksFor(node > 0 ? node : 7);
        return "§b[" + NAMES[kind] + "] §7工序 §f" + A6Semiconductor.stageOf(in) + "→" + (kind + 1)
                + " §7| 节点 §f" + (node > 0 ? node + " nm" : "待料")
                + " §7| 进度 §f" + progress + "/" + ticks
                + " §7| 功率 §f" + Units.power(lastPowerKw)
                + (kind == ANNEAL ? " §7| 热网 §f" + Units.fmt(world instanceof ServerWorld sw
                        ? thermalTempAt(sw, pos) : Thermal301a.AMBIENT, 0) + " °C (≥" + ANNEAL_MIN_C + ")" : "")
                + " §7| 已加工 §f" + wafersProcessed;
    }
}

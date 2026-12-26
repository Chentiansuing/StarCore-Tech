package com.owner.techdemo.a6semiconductor.entity;

import com.owner.techdemo.a3industry.A3Tech;
import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a6semiconductor.A6BlockEntities;
import com.owner.techdemo.a6semiconductor.A6Items;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 6 — 三类厂房基础设施（按 kind 区分）：
 * 0 洁净室模块 / 1 高速互连交换矩阵 / 2 EDA 设计终端。
 */
public final class A6WorkBlockEntity extends A6MachineBlockEntity {

    public static final int CLEANROOM = 0;
    public static final int FABRIC = 1;
    public static final int EDA = 2;

    private static final int[] ISO_PRESETS = { 1, 2, 3, 4, 5, 7 };
    public static final int CYCLE_TICKS = 200;

    public final int kind;
    public int isoIdx = 2; // 默认 ISO 3
    public double designRp = 0.0;
    public int fabricCount = 0;

    public A6WorkBlockEntity(BlockPos pos, BlockState state, int kind) {
        super(A6BlockEntities.WORK, pos, state, 1);
        this.kind = (int) Units.clamp(kind, 0, 2);
    }

    public int isoLevel() { return ISO_PRESETS[(int) Units.clamp(isoIdx, 0, ISO_PRESETS.length - 1)]; }

    /** 无 ULPA 滤芯时只能维持粗净 ISO 5。 */
    public int effectiveIso() {
        return hasFilter() ? isoLevel() : Math.max(5, isoLevel());
    }

    public boolean hasFilter() { return getStack(0).isOf(A6Items.ULPA_FILTER); }

    public void cycleIso() {
        if (kind != CLEANROOM) return;
        isoIdx = (isoIdx + 1) % ISO_PRESETS.length;
        markDirty();
    }

    @Override protected double ratedKw() {
        if (!enabled) return 0.0;
        return switch (kind) {
            case CLEANROOM -> 4.0 + (8.0 - isoLevel()) * 1.6;
            case FABRIC -> 1.2;
            default -> 6.0;
        };
    }

    /** 邻接 8 格内高速互连矩阵提供的并行度上界（Amdahl p）。 */
    public static double parallelFraction(World world, BlockPos pos) {
        double best = 0.45;
        int count = 0;
        for (int dx = -6; dx <= 6; dx++)
            for (int dy = -3; dy <= 3; dy++)
                for (int dz = -6; dz <= 6; dz++)
                    if (world.getBlockEntity(pos.add(dx, dy, dz)) instanceof A6WorkBlockEntity w
                            && w.kind == FABRIC && w.enabled && w.gridReady()) count++;
        if (count > 0) best = Math.min(0.96, 0.70 + 0.065 * (count - 1));
        return best;
    }

    public static void tick(World world, BlockPos pos, BlockState state, A6WorkBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        if (!be.gridReady()) { be.lastPowerKw = 0.0; return; }
        be.lastPowerKw = be.ratedKw();
        be.workTicks++;
        if (be.kind == CLEANROOM) {
            // ULPA 滤芯每 4000 tick 真实消耗 1 个
            if (be.workTicks % 4000 == 0 && be.hasFilter()) {
                be.getStack(0).decrement(1);
                be.markDirty();
            }
        } else if (be.kind == FABRIC && be.workTicks % 60 == 0) {
            be.fabricCount = (int) Math.round(parallelFraction(sw, pos) * 100);
            be.markDirty();
        } else if (be.kind == EDA && be.workTicks % CYCLE_TICKS == 0) {
            // 邻接液冷超算机柜有效算力加速 EDA 设计（最高 ×4），真实消耗市电转 RP
            double tflops = 0.0;
            for (Direction d : Direction.values()) {
                if (sw.getBlockEntity(pos.offset(d)) instanceof HpcRackBlockEntity rack)
                    tflops += rack.lastTflops;
            }
            double boost = 1.0 + Math.min(3.0, tflops / 50.0);
            double rp = 0.5 * boost;
            double kwh = be.ratedKw() * Units.HOURS_PER_TICK * CYCLE_TICKS;
            A3Tech.get(sw).addRp(rp, kwh);
            be.designRp += rp;
            be.markDirty();
        }
    }

    public String statusLine() {
        return switch (kind) {
            case CLEANROOM -> "§b[洁净室模块] §7目标 §fISO " + isoLevel()
                    + " §7| 实际 §fISO " + effectiveIso()
                    + (hasFilter() ? " §a[ULPA 在线]" : " §c[缺 ULPA 滤芯，限 ISO 5]")
                    + " §7| 风机 §f" + Units.power(lastPowerKw)
                    + " §7| 右键切换等级 · 槽0放 ULPA 滤芯";
            case FABRIC -> "§b[高速互连交换矩阵] §7并行度 §f"
                    + Units.fmt(parallelFraction(world, pos) * 100.0, 1) + " %"
                    + " §7| 功率 §f" + Units.power(lastPowerKw)
                    + " §7| 支撑 Amdahl 集群加速";
            default -> "§b[EDA 设计终端] §7功率 §f" + Units.power(lastPowerKw)
                    + " §7| 累计产出 §f" + Units.fmt(designRp, 2) + " RP"
                    + " §7| 邻接超算机柜可加速至 4× · 每 "
                    + CYCLE_TICKS + " tick 结算";
        };
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        isoIdx = (int) Units.clamp(nbt.getInt("isoIdx"), 0, ISO_PRESETS.length - 1);
        designRp = nbt.getDouble("designRp");
        fabricCount = nbt.getInt("fabricCount");
    }

    @Override public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("isoIdx", isoIdx);
        nbt.putDouble("designRp", designRp);
        nbt.putInt("fabricCount", fabricCount);
    }
}

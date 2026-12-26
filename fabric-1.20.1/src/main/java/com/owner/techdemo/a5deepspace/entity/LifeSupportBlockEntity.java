package com.owner.techdemo.a5deepspace.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a5deepspace.A5BlockEntities;
import com.owner.techdemo.a5deepspace.A5DeepSpace;
import com.owner.techdemo.a5deepspace.DeepSpaceMechanics;
import com.owner.techdemo.fluid220b.Fluid220bBlocks;
import com.owner.techdemo.fluid220b.FluidGrid;
import com.owner.techdemo.fluid220b.FluidNode;
import com.owner.techdemo.thermal301a.Thermal301aBlocks;
import com.owner.techdemo.thermal301a.ThermalGrid;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 5 — 闭环生命维持系统（接流体网 O₂ / 循环水 + 热网人体热负荷）。
 *
 * <p>按 SI 生理定额真实扣减：人均 O₂ 0.84 kg/d、水循环补损 3.0 kg/d、代谢热 100 W。
 * 液氧 1.14 kg/mB、水 1.0 kg/mB；内部 64 mB 缓冲以整数 mB 从流体网补充，
 * 以小数 mB 按 tick 精确消耗，保证物料守恒且不会因取整凭空产氧。
 */
public final class LifeSupportBlockEntity extends A5MachineBlockEntity implements FluidNode {

    public static final double RATED_KW = 4.0;
    public static final int BUFFER_CAP_MB = 64;
    public static final int REFILL_MB = 16;
    public static final long DAY_TICKS = 24000L;
    public static final double O2_KG_PER_MB = 1.14;
    public static final double WATER_KG_PER_MB = 1.0;
    public static final int MAX_CREW = 6;

    public int crew = 2;
    public int o2Mb = 0;
    public int waterMb = 0;
    public double o2Accum = 0.0;
    public double waterAccum = 0.0;
    public boolean supplied = false;
    public double lastBodyHeatKj = 0.0;

    public LifeSupportBlockEntity(BlockPos pos, BlockState state) {
        super(A5BlockEntities.LIFE_SUPPORT, pos, state, 0);
    }

    @Override protected double ratedKw() { return RATED_KW; }

    @Override public String sideFluid(World world, BlockPos pos, Direction toward) {
        return o2Mb < waterMb ? A5DeepSpace.FLUID_O2 : A5DeepSpace.FLUID_WATER_LOOP;
    }
    @Override public int sideAmount(World world, BlockPos pos, Direction toward) { return Math.max(o2Mb, waterMb); }
    @Override public double sidePressure(World world, BlockPos pos, Direction toward) {
        return 20.0 + 80.0 * Math.max(o2Mb, waterMb) / BUFFER_CAP_MB;
    }
    @Override public int drainSide(World world, BlockPos pos, Direction toward, String id, int mb) {
        if (A5DeepSpace.FLUID_O2.equals(id)) {
            int got = Math.min(mb, o2Mb); o2Mb -= got; if (got > 0) markDirty(); return got;
        }
        if (A5DeepSpace.FLUID_WATER_LOOP.equals(id)) {
            int got = Math.min(mb, waterMb); waterMb -= got; if (got > 0) markDirty(); return got;
        }
        return 0;
    }
    @Override public int fillSide(World world, BlockPos pos, Direction toward, String id, int mb) {
        if (A5DeepSpace.FLUID_O2.equals(id)) {
            int got = Math.min(mb, BUFFER_CAP_MB - o2Mb); o2Mb += got; if (got > 0) markDirty(); return got;
        }
        if (A5DeepSpace.FLUID_WATER_LOOP.equals(id)) {
            int got = Math.min(mb, BUFFER_CAP_MB - waterMb); waterMb += got; if (got > 0) markDirty(); return got;
        }
        return 0;
    }

    public static void tick(World world, BlockPos pos, BlockState state, LifeSupportBlockEntity be) {
        if (world.isClient || !(world instanceof net.minecraft.server.world.ServerWorld sw)) return;
        if (!be.enabled) { be.lastPowerKw = 0; be.supplied = false; return; }
        be.lastPowerKw = RATED_KW;
        be.crew = (int) Units.clamp(be.crew, 0, MAX_CREW);

        // 从流体网按整数 mB 补充两种介质
        if (be.o2Mb <= BUFFER_CAP_MB - REFILL_MB) be.refill(sw, A5DeepSpace.FLUID_O2, REFILL_MB);
        if (be.waterMb <= BUFFER_CAP_MB - REFILL_MB) be.refill(sw, A5DeepSpace.FLUID_WATER_LOOP, REFILL_MB);

        double o2NeedMb = be.crew * DeepSpaceMechanics.O2_KG_PER_PERSON_DAY
                / O2_KG_PER_MB / DAY_TICKS;
        double waterNeedMb = be.crew * DeepSpaceMechanics.WATER_KG_PER_PERSON_DAY
                / WATER_KG_PER_MB / DAY_TICKS;
        be.o2Accum += o2NeedMb;
        be.waterAccum += waterNeedMb;
        int o2Spend = (int) be.o2Accum;
        int waterSpend = (int) be.waterAccum;
        be.o2Accum -= o2Spend;
        be.waterAccum -= waterSpend;
        be.supplied = be.o2Mb >= o2Spend && be.waterMb >= waterSpend;
        if (be.supplied) {
            be.o2Mb -= o2Spend;
            be.waterMb -= waterSpend;
            // 人体代谢热真实注入热网：100 W × 人数 × 0.25 s/tick = 25 J/tick = 0.025 kJ/tick
            double heatKj = be.crew * DeepSpaceMechanics.BODY_HEAT_W * 0.25 / 1000.0;
            for (Direction d : Direction.values()) {
                BlockPos np = pos.offset(d);
                if (Thermal301aBlocks.isThermal(sw.getBlockState(np).getBlock())) {
                    ThermalGrid.at(sw, np).inject(sw, heatKj);
                    break;
                }
            }
            be.lastBodyHeatKj = heatKj;
            be.workTicks++;
        } else {
            be.lastBodyHeatKj = 0.0;
        }
        if (be.workTicks % 100 == 0) be.markDirty();
    }

    private void refill(net.minecraft.server.world.ServerWorld sw, String id, int want) {
        for (Direction d : Direction.values()) {
            BlockPos np = pos.offset(d);
            if (Fluid220bBlocks.isFluid(sw.getBlockState(np).getBlock())) {
                int got = FluidGrid.at(sw, np).consume(sw, id, want);
                if (got > 0) { fillSide(sw, pos, d, id, got); return; }
            }
        }
    }

    public int signal() { return supplied ? 15 : 0; }

    public String statusLine() {
        return "§b[闭环生命维持] §7定员 §f" + crew + " 人 §7| 供氧/供水 §f" + (supplied ? "正常" : "§c中断")
                + " §7| O₂ 缓冲 §f" + Units.volume(o2Mb) + " §7| 水缓冲 §f" + Units.volume(waterMb)
                + " §7| 代谢热 §f" + Units.fmt(lastBodyHeatKj * 4.0, 1) + " W"
                + " §7| 右键增减定员 · 潜行启停";
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        crew = (int) Units.clamp(nbt.getInt("crew"), 0, MAX_CREW);
        o2Mb = (int) Units.clamp(nbt.getInt("o2Mb"), 0, BUFFER_CAP_MB);
        waterMb = (int) Units.clamp(nbt.getInt("waterMb"), 0, BUFFER_CAP_MB);
        o2Accum = nbt.getDouble("o2Accum");
        waterAccum = nbt.getDouble("waterAccum");
        supplied = nbt.getBoolean("supplied");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("crew", crew);
        nbt.putInt("o2Mb", o2Mb);
        nbt.putInt("waterMb", waterMb);
        nbt.putDouble("o2Accum", o2Accum);
        nbt.putDouble("waterAccum", waterAccum);
        nbt.putBoolean("supplied", supplied);
    }
}

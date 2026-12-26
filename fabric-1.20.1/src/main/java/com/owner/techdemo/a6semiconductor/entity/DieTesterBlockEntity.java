package com.owner.techdemo.a6semiconductor.entity;

import com.owner.techdemo.a3industry.A3Tech;
import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a6semiconductor.A6BlockEntities;
import com.owner.techdemo.a6semiconductor.A6Items;
import com.owner.techdemo.a6semiconductor.A6Semiconductor;
import com.owner.techdemo.a6semiconductor.SemiconductorMechanics;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 6 — 晶圆测试与分选机。
 *
 * <p>按 ISO 洁净室等级与制程节点计算致命缺陷密度 D₀，再用泊松良率 Y = exp(−D₀·A_die)
 * 逐单元真实抽样，仅良品裸片进入封装；次品如实计入废品统计，绝不凭空产出。
 */
public final class DieTesterBlockEntity extends A6MachineBlockEntity {

    public static final double RATED_KW = 1.4;
    public static final int CYCLE_TICKS = 20;
    /** 每片晶圆分选的裸片单元数（每单元代表 138 颗 8×8 mm 物理裸片）。 */
    public static final int DIE_UNITS_PER_WAFER = 8;
    public static final int TECH_IDX = 18; // a6s_fab

    public int testedWafers = 0;
    public int goodDies = 0;
    public int badDies = 0;
    public double lastYield = 0.0;

    public DieTesterBlockEntity(BlockPos pos, BlockState state) {
        super(A6BlockEntities.TESTER, pos, state, 2);
    }

    @Override protected double ratedKw() { return enabled ? RATED_KW : 0.0; }

    public static void tick(World world, BlockPos pos, BlockState state, DieTesterBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        if (!A3Tech.get(sw).has(TECH_IDX) || !be.gridReady()) { be.lastPowerKw = 0.0; return; }
        ItemStack in = be.getStack(0);
        if (!in.isOf(A6Items.PROCESSED_WAFER)
                || A6Semiconductor.stageOf(in) != A6Semiconductor.STAGE_POLISHED) {
            be.lastPowerKw = 0.0;
            be.progress = 0;
            return;
        }
        int node = A6Semiconductor.nodeOf(in);
        if (node <= 0 || A6Semiconductor.nodeIndex(node) < 0) { be.lastPowerKw = 0.0; return; }
        int iso = cleanroomIso(sw, pos);
        if (iso > LithographyBlockEntity.minIso(node) + 1) { be.lastPowerKw = 0.0; be.progress = 0; return; }
        be.lastPowerKw = RATED_KW;
        be.progress++;
        be.workTicks++;
        if (be.progress >= CYCLE_TICKS) {
            be.progress = 0;
            double d0 = SemiconductorMechanics.defectDensity(iso, node);
            double y = SemiconductorMechanics.poissonYield(d0, A6Semiconductor.DIE_AREA_CM2);
            be.lastYield = y;
            be.getStack(0).decrement(1);
            int good = 0;
            for (int i = 0; i < DIE_UNITS_PER_WAFER; i++) {
                if (sw.random.nextDouble() < y) {
                    good++;
                    ItemStack die = A6Semiconductor.stamp(new ItemStack(A6Items.DIE_GOOD, 1),
                            node, A6Semiconductor.STAGE_READY, A6Semiconductor.doseOf(in));
                    if (!be.pushOutput(die)) {
                        ItemStack out = be.getStack(1);
                        if (out.isEmpty()) be.setStack(1, die);
                        else if (ItemStack.canCombine(out, die) && out.getCount() < out.getMaxCount()) out.increment(1);
                        else { be.badDies++; continue; }
                    }
                    be.goodDies++;
                } else {
                    be.badDies++;
                }
            }
            be.testedWafers++;
            be.markDirty();
        } else if (be.workTicks % 40 == 0) {
            be.markDirty();
        }
    }

    public String statusLine() {
        int iso = world != null ? cleanroomIso(world, pos) : 7;
        return "§b[晶圆测试分选机] §7洁净室 §fISO " + iso
                + " §7| 理论泊松良率 §f" + Units.fmt(SemiconductorMechanics.poissonYield(
                        SemiconductorMechanics.defectDensity(iso, 7), A6Semiconductor.DIE_AREA_CM2) * 100.0, 2) + " %"
                + " §7| 上片实测 §f" + Units.fmt(lastYield * 100.0, 1) + " %"
                + " §7| 良品 §f" + goodDies + " §7| 次品 §f" + badDies
                + " §7| 测试晶圆 §f" + testedWafers
                + " §7| 功率 §f" + Units.power(lastPowerKw);
    }

    @Override public int signal() {
        return (int) Units.clamp(Math.round(lastYield * 15), 0, 15);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        testedWafers = nbt.getInt("testedWafers");
        goodDies = nbt.getInt("goodDies");
        badDies = nbt.getInt("badDies");
        lastYield = nbt.getDouble("lastYield");
    }

    @Override public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("testedWafers", testedWafers);
        nbt.putInt("goodDies", goodDies);
        nbt.putInt("badDies", badDies);
        nbt.putDouble("lastYield", lastYield);
    }
}

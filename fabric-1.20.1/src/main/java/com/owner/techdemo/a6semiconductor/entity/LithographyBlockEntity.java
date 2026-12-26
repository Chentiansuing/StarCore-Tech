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
 * 1.3 Alpha 6 — EUV 光刻机（13.5 nm / NA 0.33）。
 *
 * <p>按瑞利判据 R = k₁λ/NA 校验目标节点，先进节点必须多重曝光（5 nm 2×、3 nm SAQP 4×），
 * 逐 tick 消耗真实市电与超纯水（UPW），必须存在 EUV 反射掩模与足够等级的洁净室。
 * 输出带工艺 NBT（节点 / 工序 / 曝光剂量）的晶圆，供后续刻蚀、沉积、热处理、CMP 依次接力。
 */
public final class LithographyBlockEntity extends A6MachineBlockEntity {

    /** EUV 光源 + 真空晶圆台整机功率 (kW)。 */
    public static final double RATED_KW = 1.8;
    /** 每片 300 mm 晶圆冲洗耗超纯水 (mB)。 */
    public static final int UPW_PER_WAFER = 64;
    public static final int TECH_IDX = 16; // a6s_litho

    public int nodeIdx = 2; // 默认 7 nm EUV

    public LithographyBlockEntity(BlockPos pos, BlockState state) {
        super(A6BlockEntities.LITHOGRAPHY, pos, state, 4);
    }

    public int nodeNm() { return A6Semiconductor.NODES[(int) Units.clamp(nodeIdx, 0, A6Semiconductor.NODES.length - 1)]; }

    public void cycleNode() {
        nodeIdx = (nodeIdx + 1) % A6Semiconductor.NODES.length;
        progress = 0;
        markDirty();
    }

    /** 单片晶圆所需曝光 tick：全场数 × 多重曝光次数 × 场曝光时间 / 每 tick 秒数。 */
    public int ticksPerWafer() {
        double fields = Math.ceil(A6Semiconductor.WAFER_AREA_CM2 / A6Semiconductor.FIELD_AREA_CM2);
        double seconds = fields * A6Semiconductor.multiPattern(nodeNm()) * A6Semiconductor.EXPOSURE_TIME_S;
        return Math.max(1, (int) Math.ceil(seconds / 3.6));
    }

    /** 当前节点所需的最低洁净室 ISO 等级。 */
    public static int minIso(int nodeNm) {
        return nodeNm <= 5 ? 2 : nodeNm <= 14 ? 3 : 5;
    }

    @Override protected double ratedKw() { return enabled ? RATED_KW : 0.0; }

    public static void tick(World world, BlockPos pos, BlockState state, LithographyBlockEntity be) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return;
        if (!A3Tech.get(sw).has(TECH_IDX) || !be.gridReady()) { be.lastPowerKw = 0.0; return; }
        int node = be.nodeNm();
        int iso = cleanroomIso(sw, pos);
        if (iso > minIso(node)) { be.lastPowerKw = 0.0; be.progress = 0; return; }
        if (!be.getStack(2).isOf(A6Items.EUV_MASK)
                || !be.getStack(0).isOf(A6Items.SILICON_WAFER)
                || !be.getStack(1).isOf(A6Items.PHOTORESIST)) {
            be.lastPowerKw = 0.0;
            be.progress = 0;
            return;
        }
        ItemStack out = be.getStack(3);
        if (!out.isEmpty() && (!out.isOf(A6Items.PROCESSED_WAFER) || out.getCount() >= out.getMaxCount())) {
            be.lastPowerKw = 0.0;
            return;
        }
        int ticks = be.ticksPerWafer();
        int upwNeed = Math.max(1, (int) Math.ceil((double) UPW_PER_WAFER / ticks));
        if (consumeFluid(sw, pos, A6Semiconductor.FLUID_UPW, upwNeed) < upwNeed) {
            be.lastPowerKw = 0.0;
            return;
        }
        be.lastPowerKw = RATED_KW;
        be.progress++;
        be.workTicks++;
        if (be.progress >= ticks) {
            be.progress = 0;
            be.getStack(0).decrement(1);
            be.getStack(1).decrement(1);
            double dose = SemiconductorMechanics.doseMjCm2(A6Semiconductor.EUV_WAFER_POWER_W,
                    A6Semiconductor.EXPOSURE_TIME_S, A6Semiconductor.FIELD_AREA_CM2);
            ItemStack wafer = A6Semiconductor.stamp(new ItemStack(A6Items.PROCESSED_WAFER, 1),
                    node, A6Semiconductor.STAGE_EXPOSED, dose);
            if (!be.pushOutput(wafer)) {
                if (out.isEmpty()) be.setStack(3, wafer);
                else out.increment(1);
            }
            be.markDirty();
        } else if (be.workTicks % 40 == 0) {
            be.markDirty();
        }
    }

    public String statusLine() {
        int iso = world != null ? cleanroomIso(world, pos) : 7;
        double dose = SemiconductorMechanics.doseMjCm2(A6Semiconductor.EUV_WAFER_POWER_W,
                A6Semiconductor.EXPOSURE_TIME_S, A6Semiconductor.FIELD_AREA_CM2);
        return "§b[EUV 光刻机] §7节点 §f" + A6Semiconductor.NODE_NAMES[nodeIdx]
                + " §7| 分辨率 §f" + Units.fmt(SemiconductorMechanics.euvResolutionNm(), 1) + " nm"
                + " §7| 多重曝光 §f" + A6Semiconductor.multiPattern(nodeNm()) + "×"
                + " §7| 剂量 §f" + Units.fmt(dose, 1) + " mJ/cm²"
                + " §7| 洁净室 §fISO " + iso + (iso <= minIso(nodeNm()) ? " §a✔" : " §c✖")
                + " §7| 进度 §f" + progress + "/" + ticksPerWafer()
                + " §7| 功率 §f" + Units.power(lastPowerKw)
                + " §7| 科技 §f" + A3Tech.NAMES[TECH_IDX]
                + (world instanceof ServerWorld sw && A3Tech.get(sw).has(TECH_IDX) ? " §a✔" : " §c✖")
                + " §7| 右键切换节点";
    }

    @Override public int signal() {
        return (int) Units.clamp(Math.round(15.0 * progress / Math.max(1, ticksPerWafer())), 0, 15);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        nodeIdx = (int) Units.clamp(nbt.getInt("nodeIdx"), 0, A6Semiconductor.NODES.length - 1);
    }

    @Override public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("nodeIdx", nodeIdx);
    }
}
